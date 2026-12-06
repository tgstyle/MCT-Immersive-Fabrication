package mctmods.immersivefabrication.common.blocks.metal.structure.logic;

import com.immersiveconvergence.api.block.BaseBlockEntity;
import com.immersiveconvergence.api.fluid.ICPipes;
import com.immersiveconvergence.api.fluid.IICFluidPipe;
import com.immersiveconvergence.api.multiblock.util.DirectionUtils;
import com.immersiveconvergence.api.multiblock.util.SafeChunkUtils;
import com.immersiveconvergence.api.util.ICFluidUtils;
import com.immersiveconvergence.api.util.ICUtils;

import mctmods.immersivefabrication.core.registration.IFabBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class FluidPipeBlockEntity extends BaseBlockEntity implements IICFluidPipe {
    public static final int DEFAULT_SHAPE = 195;
    public static final ModelProperty<Integer> SHAPE = new ModelProperty<>();
    public static final String COLOR_KEY = "color";
    private final EnumMap<Direction, LazyOptional<IFluidHandler>> caps = new EnumMap<>(Direction.class);
    @Nullable FluidPipeNetwork network;
    private int color = -1;
    private byte connections;
    private byte closed;
    private byte blocked;
    private int shape = DEFAULT_SHAPE;

    public FluidPipeBlockEntity(BlockPos pos, BlockState state) { super(IFabBlockEntities.FLUID_PIPE.get(), pos, state); }

    @Override public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) { ICUtils.addFutureServerTask(level, this::loadRefresh); }
    }

    private void loadRefresh() {
        Level world = level;
        if (world == null || isRemoved() || SafeChunkUtils.getExistingBlockEntity(world, worldPosition) != this) { return; }
        refresh();
        for (Direction f : DirectionUtils.VALUES) { if (SafeChunkUtils.getExistingBlockEntity(world, worldPosition.relative(f)) instanceof FluidPipeBlockEntity other) { other.invalidateNetwork(); } }
    }

    @Override public void onChunkUnloaded() {
        super.onChunkUnloaded();
        invalidateNetwork();
    }

    @Override public void setRemoved() {
        super.setRemoved();
        invalidateNetwork();
    }

    @Override public void invalidateCaps() {
        super.invalidateCaps();
        releaseCaps(63);
    }

    void invalidateNetwork() {
        if (network != null) { network.invalidate(); }
        network = null;
    }

    private void releaseCaps(int mask) {
        for (Direction f : DirectionUtils.VALUES) {
            if ((mask >> f.get3DDataValue() & 1) == 0) { continue; }
            LazyOptional<IFluidHandler> cap = caps.remove(f);
            if (cap != null) { cap.invalidate(); }
        }
    }

    public void refresh() {
        Level world = level;
        if (world == null || world.isClientSide) { return; }
        int conn = 0;
        int block = 0;
        for (Direction f : DirectionUtils.VALUES) {
            int bit = 1 << f.get3DDataValue();
            BlockPos at = worldPosition.relative(f);
            if (!world.isLoaded(at)) {
                conn |= connections & bit;
                block |= blocked & bit;
                continue;
            }
            if ((closed & bit) != 0) { continue; }
            BlockEntity be = SafeChunkUtils.getExistingBlockEntity(world, at);
            Direction back = f.getOpposite();
            if (be instanceof FluidPipeBlockEntity other) {
                if (other.color != color) { block |= bit; }
                else if (!other.isClosed(back)) { conn |= bit; }
            }
            else if (be != null && be.getCapability(ForgeCapabilities.FLUID_HANDLER, back).isPresent()) { conn |= bit; }
        }
        apply(conn, block, shapeOf(conn));
    }

    private void apply(int conn, int block, int newShape) {
        boolean linked = conn != (connections & 63);
        int exposure = block ^ (blocked & 63);
        if (!linked && exposure == 0 && newShape == shape) { return; }
        connections = (byte) conn;
        blocked = (byte) block;
        shape = newShape;
        if (linked) {
            setChanged();
            invalidateNetwork();
            refreshNeighborShapes();
        }
        if (exposure != 0) {
            releaseCaps(exposure);
            notifyNonPipes();
        }
        syncShape();
    }

    private void notifyAround() {
        markContainingBlockForUpdate(null);
        ICUtils.updateObservers(getLevelNonnull(), worldPosition);
    }

    private void refreshNeighborShapes() {
        Level world = getLevelNonnull();
        for (Direction f : DirectionUtils.VALUES) { if (SafeChunkUtils.getExistingBlockEntity(world, worldPosition.relative(f)) instanceof FluidPipeBlockEntity other) { other.refreshShape(); } }
    }

    private void refreshShape() {
        int newShape = shapeOf(connections & 63);
        if (newShape == shape) { return; }
        shape = newShape;
        syncShape();
    }

    private void notifyNonPipes() {
        Level world = getLevelNonnull();
        Block block = getBlockState().getBlock();
        for (Direction f : DirectionUtils.VALUES) {
            BlockPos at = worldPosition.relative(f);
            if (world.isLoaded(at) && !(SafeChunkUtils.getExistingBlockEntity(world, at) instanceof FluidPipeBlockEntity)) { world.neighborChanged(at, block, worldPosition); }
        }
    }

    private void syncShape() {
        BlockState state = getBlockState();
        getLevelNonnull().sendBlockUpdated(worldPosition, state, state, Block.UPDATE_ALL);
    }

    private int shapeOf(int conn) {
        if (conn != 3 && conn != 12 && conn != 48) { return conn; }
        int low = Integer.numberOfTrailingZeros(conn);
        int flanges = sameStraight(Direction.from3DDataValue(low), conn) ? 0 : 64;
        return conn | flanges | (sameStraight(Direction.from3DDataValue(low + 1), conn) ? 0 : 128);
    }

    private boolean sameStraight(Direction f, int conn) { return SafeChunkUtils.getExistingBlockEntity(getLevelNonnull(), worldPosition.relative(f)) instanceof FluidPipeBlockEntity other && (other.connections & 63) == conn; }

    private static int baseShape(int conn) { return conn == 3 || conn == 12 || conn == 48 ? conn | 192 : conn; }

    public static int stackColor(ItemStack stack) { return readColor(stack.getTag()); }

    private static int readColor(@Nullable CompoundTag tag) { return tag != null && tag.contains(COLOR_KEY, Tag.TAG_INT) ? base(tag.getInt(COLOR_KEY)) : -1; }

    private static int base(int color) { return color < 0 || color == DyeColor.LIGHT_GRAY.getId() ? -1 : DyeColor.byId(color).getId(); }

    public void placed(ItemStack stack) {
        int dyed = stackColor(stack);
        if (dyed < 0) { refresh(); }
        else { dye(DyeColor.byId(dyed)); }
    }

    public boolean dye(DyeColor dye) {
        int target = base(dye.getId());
        if (target == color) { return false; }
        color = target;
        setChanged();
        invalidateNetwork();
        refresh();
        notifyAround();
        return true;
    }

    public void toggleSide(Direction side) { setClosed(side, !isClosed(side), true); }

    private void setClosed(Direction side, boolean shut, boolean mirror) {
        if (isClosed(side) != shut) {
            closed = (byte) (closed ^ 1 << side.get3DDataValue());
            releaseCaps(1 << side.get3DDataValue());
            setChanged();
            invalidateNetwork();
            refresh();
            notifyAround();
        }
        if (!mirror) { return; }
        if (SafeChunkUtils.getExistingBlockEntity(getLevelNonnull(), worldPosition.relative(side)) instanceof FluidPipeBlockEntity other) { other.setClosed(side.getOpposite(), shut, false); }
    }

    public void removed() {
        Level world = getLevelNonnull();
        for (Direction f : DirectionUtils.VALUES) { if (SafeChunkUtils.getExistingBlockEntity(world, worldPosition.relative(f)) instanceof FluidPipeBlockEntity other) { other.setClosed(f.getOpposite(), false, false); } }
        invalidateNetwork();
    }

    boolean isClosed(Direction f) { return (closed >> f.get3DDataValue() & 1) != 0; }

    boolean isConnected(Direction f) { return (connections >> f.get3DDataValue() & 1) != 0; }

    private boolean exposed(Direction f) { return ((closed | blocked) >> f.get3DDataValue() & 1) == 0; }

    public byte getShape() { return (byte) shape; }

    public int getColor() { return color; }

    int fillFrom(FluidStack resource, long origin, boolean execute) {
        if (level == null || level.isClientSide) { return 0; }
        FluidPipeNetwork net = network;
        if (net == null || !net.isValid()) { net = FluidPipeNetwork.build(this); }
        return net.fill(resource, origin, execute);
    }

    @Override @Nonnull public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> capability, @Nullable Direction side) {
        if (capability != ForgeCapabilities.FLUID_HANDLER) { return super.getCapability(capability, side); }
        if (side == null || !exposed(side)) { return LazyOptional.empty(); }
        LazyOptional<IFluidHandler> cap = caps.get(side);
        if (cap == null) {
            FluidPipeHandler handler = new FluidPipeHandler(this, side);
            cap = LazyOptional.of(() -> handler);
            caps.put(side, cap);
        }
        return cap.cast();
    }

    @Override public boolean canOutputPressurized() { return true; }

    @Override @Nonnull public ModelData getModelData() { return ModelData.builder().with(SHAPE, getShape() & 0xFF).build(); }

    private int[] sideConfig() {
        int[] config = new int[6];
        for (int i = 0; i < 6; i++) { config[i] = (closed >> i & 1) != 0 ? -1 : 0; }
        return config;
    }

    @Override public void readCustomNBT(CompoundTag nbt, boolean descPacket) {
        int oldShape = shape;
        int oldColor = color;
        connections = nbt.getByte("connections");
        int[] config = nbt.getIntArray("sideConfig");
        int shut = 0;
        for (int i = 0; i < config.length && i < 6; i++) { if (config[i] == -1) { shut |= 1 << i; } }
        closed = (byte) shut;
        color = readColor(nbt);
        shape = nbt.contains("shape", Tag.TAG_BYTE) ? nbt.getByte("shape") & 255 : baseShape(connections & 63);
        if (level != null && level.isClientSide && (oldShape != shape || oldColor != color)) {
            requestModelDataUpdate();
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_IMMEDIATE);
        }
    }

    @Override public void writeCustomNBT(CompoundTag nbt, boolean descPacket) {
        nbt.putByte("connections", connections);
        nbt.putIntArray("sideConfig", sideConfig());
        if (color >= 0) { nbt.putInt(COLOR_KEY, color); }
        if (descPacket) { nbt.putByte("shape", (byte) shape); }
    }

    private static final class FluidPipeHandler implements IFluidHandler {
        private final FluidPipeBlockEntity pipe;
        private final long origin;

        FluidPipeHandler(FluidPipeBlockEntity pipe, Direction side) {
            this.pipe = pipe;
            this.origin = pipe.getBlockPos().relative(side).asLong();
        }

        @Override public int getTanks() { return 1; }

        @Override @Nonnull public FluidStack getFluidInTank(int tank) { return FluidStack.EMPTY; }

        @Override public int getTankCapacity(int tank) { return FluidType.BUCKET_VOLUME; }

        @Override public boolean isFluidValid(int tank, @Nonnull FluidStack stack) { return true; }

        @Override public int fill(FluidStack resource, FluidAction action) { return pipe.fillFrom(resource, origin, action.execute()); }

        @Override @Nonnull public FluidStack drain(FluidStack resource, FluidAction action) { return FluidStack.EMPTY; }

        @Override @Nonnull public FluidStack drain(int maxDrain, FluidAction action) { return FluidStack.EMPTY; }
    }

    private static final class FluidPipeNetwork {
        private final Level level;
        private final BlockEntity[] tiles;
        private final IFluidHandler[] handlers;
        private final long[] positions;
        private final boolean[] foreign;
        private final int[] accept;
        private final int[] given;
        private final int size;
        private int last;
        private boolean valid = true;
        private boolean busy;
        private FluidStack keep = FluidStack.EMPTY;
        private FluidStack strip = FluidStack.EMPTY;

        private FluidPipeNetwork(Level level, List<BlockEntity> tiles, List<IFluidHandler> handlers) {
            this.level = level;
            this.size = tiles.size();
            this.tiles = tiles.toArray(new BlockEntity[0]);
            this.handlers = handlers.toArray(new IFluidHandler[0]);
            this.positions = new long[size];
            this.foreign = new boolean[size];
            this.accept = new int[size];
            this.given = new int[size];
            for (int i = 0; i < size; i++) {
                positions[i] = this.tiles[i].getBlockPos().asLong();
                foreign[i] = IICFluidPipe.is(this.tiles[i]);
            }
        }

        static FluidPipeNetwork build(FluidPipeBlockEntity start) {
            Level level = start.getLevelNonnull();
            List<FluidPipeBlockEntity> members = new ArrayList<>();
            List<BlockEntity> tiles = new ArrayList<>();
            List<IFluidHandler> handlers = new ArrayList<>();
            Set<BlockPos> seen = new HashSet<>();
            Set<FluidPipeBlockEntity> visited = new HashSet<>();
            ArrayDeque<FluidPipeBlockEntity> queue = new ArrayDeque<>();
            visited.add(start);
            queue.add(start);
            while (!queue.isEmpty()) {
                FluidPipeBlockEntity pipe = queue.removeFirst();
                members.add(pipe);
                for (Direction f : DirectionUtils.VALUES) {
                    if (!pipe.isConnected(f)) { continue; }
                    BlockPos at = pipe.getBlockPos().relative(f);
                    BlockEntity be = SafeChunkUtils.getExistingBlockEntity(level, at);
                    if (be == null || be.isRemoved()) { continue; }
                    if (be instanceof FluidPipeBlockEntity next) {
                        if (next.isConnected(f.getOpposite()) && visited.add(next)) { queue.add(next); }
                        continue;
                    }
                    if (seen.contains(at)) { continue; }
                    IFluidHandler handler = be.getCapability(ForgeCapabilities.FLUID_HANDLER, f.getOpposite()).resolve().orElse(null);
                    if (handler == null) { continue; }
                    seen.add(at);
                    tiles.add(be);
                    handlers.add(handler);
                }
            }
            FluidPipeNetwork net = new FluidPipeNetwork(level, tiles, handlers);
            for (FluidPipeBlockEntity member : members) { member.network = net; }
            return net;
        }

        boolean isValid() { return valid; }

        void invalidate() { valid = false; }

        int fill(FluidStack resource, long origin, boolean execute) {
            if (busy || !valid || resource.isEmpty() || size == 0) { return 0; }
            busy = true;
            try { return transfer(resource, origin, execute); }
            finally { busy = false; }
        }

        private int transfer(FluidStack resource, long origin, boolean execute) {
            boolean pressurized = IICFluidPipe.isPressurized(resource) || ICPipes.isNormallyPressurized(resource.getFluid());
            int limit = Math.min(resource.getAmount(), ICPipes.getTransferableAmount(pressurized));
            if (!keep.isFluidEqual(resource)) {
                keep = resource.copy();
                strip = ICFluidUtils.copyFluidStackWithAmount(resource, limit, true);
            }
            int total = 0;
            int open = 0;
            for (int i = 0; i < size; i++) {
                accept[i] = 0;
                given[i] = 0;
                BlockEntity tile = tiles[i];
                if (positions[i] == origin || !level.isLoaded(tile.getBlockPos())) { continue; }
                if (tile.isRemoved() || SafeChunkUtils.getExistingBlockEntity(level, tile.getBlockPos()) != tile) {
                    valid = false;
                    continue;
                }
                FluidStack probe = foreign[i] ? keep : strip;
                probe.setAmount(limit);
                int taken = Math.min(handlers[i].fill(probe, FluidAction.SIMULATE), limit);
                if (taken <= 0) { continue; }
                accept[i] = taken;
                total += taken;
                open++;
            }
            if (total == 0) { return 0; }
            int amount = Math.min(limit, total);
            if (ICPipes.lastServed()) { serveLast(amount); }
            else { spread(amount, open); }
            if (!execute) { return amount; }
            int filled = 0;
            for (int i = 0; i < size; i++) { if (given[i] > 0) { filled += handlers[i].fill(ICFluidUtils.copyFluidStackWithAmount(resource, given[i], !foreign[i]), FluidAction.EXECUTE); } }
            return filled;
        }

        private void spread(int amount, int open) {
            int left = amount;
            while (left > 0 && open > 0) {
                int share = Math.max(1, left / open);
                for (int i = 0; i < size && left > 0; i++) {
                    int room = accept[i] - given[i];
                    if (room <= 0) { continue; }
                    int part = Math.min(Math.min(room, share), left);
                    given[i] += part;
                    left -= part;
                    if (given[i] == accept[i]) { open--; }
                }
            }
        }

        private void serveLast(int amount) {
            int left = amount;
            for (int k = 0; k < size && left > 0; k++) {
                int i = (last + k) % size;
                int part = Math.min(accept[i], left);
                if (part <= 0) { continue; }
                if (left == amount) { last = i; }
                given[i] = part;
                left -= part;
            }
        }
    }
}
