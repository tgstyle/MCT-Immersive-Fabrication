package mctmods.immersivefabrication.common.blocks.metal.structure.logic;

import com.immersiveconvergence.api.block.ICTileEntityBase;
import com.immersiveconvergence.api.fluid.ICPipes;
import com.immersiveconvergence.api.fluid.IICFluidPipe;
import com.immersiveconvergence.api.fluid.IICPipe;
import com.immersiveconvergence.api.util.ICUtils;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.FluidTankProperties;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidTankProperties;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TileEntityFluidPipe extends ICTileEntityBase implements IICPipe, IICFluidPipe {
    public static final int DEFAULT_SHAPE = 195;
    private static final EnumSet<EnumFacing> ALL = EnumSet.allOf(EnumFacing.class);
    private static final IFluidTankProperties[] PIPE_PROPERTIES = {new FluidTankProperties(null, Fluid.BUCKET_VOLUME, true, false)};
    private final FluidPipeHandler[] handlers = new FluidPipeHandler[6];
    @Nullable FluidPipeNetwork network;
    @Nullable private EnumDyeColor color;
    private byte connections;
    private byte closed;
    private byte blocked;
    private int shape = DEFAULT_SHAPE;

    @Override public void onLoad() { if (!world.isRemote) { ICUtils.addFutureServerTask(world, this::loadRefresh); } }

    private void loadRefresh() {
        if (isInvalid() || ICUtils.getExistingTileEntity(world, pos) != this) { return; }
        refresh();
        for (EnumFacing f : EnumFacing.VALUES) {
            TileEntity te = ICUtils.getExistingTileEntity(world, pos.offset(f));
            if (te instanceof TileEntityFluidPipe) { ((TileEntityFluidPipe)te).invalidateNetwork(); }
        }
    }

    @Override public void onChunkUnload() { invalidateNetwork(); }

    @Override public void invalidate() {
        super.invalidate();
        invalidateNetwork();
    }

    void invalidateNetwork() {
        if (network != null) { network.invalidate(); }
        network = null;
    }

    public void refresh() {
        if (world == null || world.isRemote) { return; }
        int conn = 0;
        int block = 0;
        for (EnumFacing f : EnumFacing.VALUES) {
            int bit = 1 << f.getIndex();
            BlockPos at = pos.offset(f);
            if (!world.isBlockLoaded(at)) {
                conn |= connections & bit;
                block |= blocked & bit;
                continue;
            }
            if ((closed & bit) != 0) { continue; }
            TileEntity te = ICUtils.getExistingTileEntity(world, at);
            EnumFacing back = f.getOpposite();
            if (te instanceof TileEntityFluidPipe) {
                TileEntityFluidPipe other = (TileEntityFluidPipe)te;
                if (other.color != color) { block |= bit; }
                else if (!other.isClosed(back)) { conn |= bit; }
            }
            else if (te != null && te.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, back)) { conn |= bit; }
        }
        apply(conn, block, shapeOf(conn));
    }

    private void apply(int conn, int block, int newShape) {
        boolean linked = conn != (connections & 63);
        boolean exposure = block != (blocked & 63);
        if (!linked && !exposure && newShape == shape) { return; }
        connections = (byte)conn;
        blocked = (byte)block;
        shape = newShape;
        if (linked) {
            markDirty();
            invalidateNetwork();
            refreshNeighborShapes();
        }
        if (exposure) { notifyNonPipes(); }
        syncShape();
    }

    private void notifyAround() { ICUtils.improvedMarkBlockForUpdate(world, pos, null, ALL); }

    private void refreshNeighborShapes() {
        for (EnumFacing f : EnumFacing.VALUES) {
            TileEntity te = ICUtils.getExistingTileEntity(world, pos.offset(f));
            if (te instanceof TileEntityFluidPipe) { ((TileEntityFluidPipe)te).refreshShape(); }
        }
    }

    private void refreshShape() {
        int newShape = shapeOf(connections & 63);
        if (newShape == shape) { return; }
        shape = newShape;
        syncShape();
    }

    private void notifyNonPipes() {
        Block block = world.getBlockState(pos).getBlock();
        for (EnumFacing f : EnumFacing.VALUES) {
            BlockPos at = pos.offset(f);
            if (world.isBlockLoaded(at) && !(ICUtils.getExistingTileEntity(world, at) instanceof TileEntityFluidPipe)) { world.neighborChanged(at, block, pos); }
        }
    }

    private void syncShape() {
        IBlockState state = world.getBlockState(pos);
        world.notifyBlockUpdate(pos, state, state, 3);
    }

    private int shapeOf(int conn) {
        if (conn != 3 && conn != 12 && conn != 48) { return conn; }
        int low = Integer.numberOfTrailingZeros(conn);
        int flanges = sameStraight(EnumFacing.byIndex(low), conn) ? 0 : 64;
        return conn | flanges | (sameStraight(EnumFacing.byIndex(low + 1), conn) ? 0 : 128);
    }

    private boolean sameStraight(EnumFacing f, int conn) {
        TileEntity te = ICUtils.getExistingTileEntity(world, pos.offset(f));
        return te instanceof TileEntityFluidPipe && (((TileEntityFluidPipe)te).connections & 63) == conn;
    }

    private static int baseShape(int conn) { return conn == 3 || conn == 12 || conn == 48 ? conn | 192 : conn; }

    @Nullable public static EnumDyeColor stackColor(ItemStack stack) { return readColor(stack.getTagCompound()); }

    @Nullable private static EnumDyeColor readColor(@Nullable NBTTagCompound tag) { return tag != null && tag.hasKey("color", Constants.NBT.TAG_INT) ? base(EnumDyeColor.byMetadata(tag.getInteger("color"))) : null; }

    @Nullable private static EnumDyeColor base(@Nullable EnumDyeColor dye) { return dye == EnumDyeColor.SILVER ? null : dye; }

    public void placed(ItemStack stack) {
        EnumDyeColor dyed = stackColor(stack);
        if (dyed == null) { refresh(); }
        else { dye(dyed); }
    }

    public boolean dye(EnumDyeColor dye) {
        EnumDyeColor target = base(dye);
        if (target == color) { return false; }
        color = target;
        markDirty();
        invalidateNetwork();
        refresh();
        syncShape();
        notifyAround();
        return true;
    }

    public void toggleSide(EnumFacing side) { setClosed(side, !isClosed(side), true); }

    private void setClosed(EnumFacing side, boolean shut, boolean mirror) {
        if (isClosed(side) != shut) {
            closed = (byte)(closed ^ 1 << side.getIndex());
            markDirty();
            invalidateNetwork();
            refresh();
            notifyAround();
        }
        if (!mirror) { return; }
        TileEntity te = ICUtils.getExistingTileEntity(world, pos.offset(side));
        if (te instanceof TileEntityFluidPipe) { ((TileEntityFluidPipe)te).setClosed(side.getOpposite(), shut, false); }
    }

    public void removed() {
        for (EnumFacing f : EnumFacing.VALUES) {
            TileEntity te = ICUtils.getExistingTileEntity(world, pos.offset(f));
            if (te instanceof TileEntityFluidPipe) { ((TileEntityFluidPipe)te).setClosed(f.getOpposite(), false, false); }
        }
        invalidateNetwork();
    }

    boolean isClosed(EnumFacing f) { return (closed >> f.getIndex() & 1) != 0; }

    boolean isConnected(EnumFacing f) { return (connections >> f.getIndex() & 1) != 0; }

    private boolean exposed(EnumFacing f) { return ((closed | blocked) >> f.getIndex() & 1) == 0; }

    public int getShape() { return shape; }

    @Nullable public EnumDyeColor getColor() { return color; }

    int fillFrom(FluidStack resource, long origin, boolean doFill) {
        if (world == null || world.isRemote) { return 0; }
        FluidPipeNetwork net = network;
        if (net == null || !net.isValid()) { net = FluidPipeNetwork.build(this); }
        return net.fill(resource, origin, doFill);
    }

    @Override public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing facing) {
        if (capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) { return facing != null && exposed(facing); }
        return super.hasCapability(capability, facing);
    }

    @Override @Nullable public <T> T getCapability(@Nonnull Capability<T> capability, @Nullable EnumFacing facing) {
        if (capability != CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) { return super.getCapability(capability, facing); }
        if (facing == null || !exposed(facing)) { return null; }
        FluidPipeHandler handler = handlers[facing.getIndex()];
        if (handler == null) {
            handler = new FluidPipeHandler(facing);
            handlers[facing.getIndex()] = handler;
        }
        return CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY.cast(handler);
    }

    @Override public boolean hasCover() { return false; }

    @Override public void toggleSide(int side) { setClosed(EnumFacing.byIndex(side), false, false); }

    @Override public int[] getSideConfig() {
        int[] config = new int[6];
        for (int i = 0; i < 6; i++) { config[i] = (closed >> i & 1) != 0 ? -1 : 0; }
        return config;
    }

    @Override public boolean canOutputPressurized(boolean consumePower) { return true; }

    @Override public boolean hasOutputConnection(EnumFacing side) { return exposed(side); }

    @Override public void readCustomNBT(NBTTagCompound nbt, boolean descPacket) {
        int oldShape = shape;
        EnumDyeColor oldColor = color;
        connections = nbt.getByte("connections");
        int[] config = nbt.getIntArray("sideConfig");
        int shut = 0;
        for (int i = 0; i < config.length && i < 6; i++) { if (config[i] == -1) { shut |= 1 << i; } }
        closed = (byte)shut;
        color = readColor(nbt);
        shape = nbt.hasKey("shape", Constants.NBT.TAG_BYTE) ? nbt.getByte("shape") & 255 : baseShape(connections & 63);
        if (world != null && world.isRemote && (oldShape != shape || oldColor != color)) { world.markBlockRangeForRenderUpdate(pos, pos); }
    }

    @Override public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket) {
        nbt.setByte("connections", connections);
        nbt.setIntArray("sideConfig", getSideConfig());
        if (color != null) { nbt.setInteger("color", color.getMetadata()); }
        if (descPacket) { nbt.setByte("shape", (byte)shape); }
    }

    private final class FluidPipeHandler implements IFluidHandler {
        private final EnumFacing side;
        private long origin;
        private boolean located;

        private FluidPipeHandler(EnumFacing side) { this.side = side; }

        @Override public IFluidTankProperties[] getTankProperties() { return PIPE_PROPERTIES; }

        @Override public int fill(FluidStack resource, boolean doFill) {
            if (!located) {
                origin = getPos().offset(side).toLong();
                located = true;
            }
            return fillFrom(resource, origin, doFill);
        }

        @Override @Nullable public FluidStack drain(FluidStack resource, boolean doDrain) { return null; }

        @Override @Nullable public FluidStack drain(int maxDrain, boolean doDrain) { return null; }
    }

    private static final class FluidPipeNetwork {
        private final World world;
        private final TileEntity[] tiles;
        private final IFluidHandler[] handlers;
        private final long[] positions;
        private final boolean[] foreign;
        private final int[] accept;
        private final int[] given;
        private final int size;
        private int last;
        private boolean valid = true;
        private boolean busy;
        private FluidStack keep;
        private FluidStack strip;

        private FluidPipeNetwork(World world, List<TileEntity> tiles, List<IFluidHandler> handlers) {
            this.world = world;
            this.size = tiles.size();
            this.tiles = tiles.toArray(new TileEntity[0]);
            this.handlers = handlers.toArray(new IFluidHandler[0]);
            this.positions = new long[size];
            this.foreign = new boolean[size];
            this.accept = new int[size];
            this.given = new int[size];
            for (int i = 0; i < size; i++) {
                positions[i] = this.tiles[i].getPos().toLong();
                foreign[i] = IICFluidPipe.is(this.tiles[i]);
            }
        }

        static FluidPipeNetwork build(TileEntityFluidPipe start) {
            World world = start.getWorld();
            List<TileEntityFluidPipe> members = new ArrayList<>();
            List<TileEntity> tiles = new ArrayList<>();
            List<IFluidHandler> handlers = new ArrayList<>();
            Set<BlockPos> seen = new HashSet<>();
            Set<TileEntityFluidPipe> visited = new HashSet<>();
            ArrayDeque<TileEntityFluidPipe> queue = new ArrayDeque<>();
            visited.add(start);
            queue.add(start);
            while (!queue.isEmpty()) {
                TileEntityFluidPipe pipe = queue.poll();
                members.add(pipe);
                for (EnumFacing f : EnumFacing.VALUES) {
                    if (!pipe.isConnected(f)) { continue; }
                    BlockPos at = pipe.getPos().offset(f);
                    TileEntity te = ICUtils.getExistingTileEntity(world, at);
                    if (te == null || te.isInvalid()) { continue; }
                    if (te instanceof TileEntityFluidPipe) {
                        TileEntityFluidPipe next = (TileEntityFluidPipe)te;
                        if (next.isConnected(f.getOpposite()) && visited.add(next)) { queue.add(next); }
                        continue;
                    }
                    if (seen.contains(at)) { continue; }
                    IFluidHandler handler = te.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f.getOpposite());
                    if (handler == null) { continue; }
                    seen.add(at);
                    tiles.add(te);
                    handlers.add(handler);
                }
            }
            FluidPipeNetwork net = new FluidPipeNetwork(world, tiles, handlers);
            for (TileEntityFluidPipe member : members) { member.network = net; }
            return net;
        }

        boolean isValid() { return valid; }

        void invalidate() { valid = false; }

        int fill(FluidStack resource, long origin, boolean doFill) {
            if (busy || !valid || resource == null || resource.amount <= 0 || size == 0) { return 0; }
            busy = true;
            try { return transfer(resource, origin, doFill); }
            finally { busy = false; }
        }

        private int transfer(FluidStack resource, long origin, boolean doFill) {
            boolean pressurized = IICFluidPipe.isPressurized(resource) || ICPipes.isNormallyPressurized(resource.getFluid());
            int limit = Math.min(resource.amount, ICPipes.getTransferableAmount(pressurized));
            if (keep == null || !keep.isFluidEqual(resource)) {
                keep = resource.copy();
                strip = ICUtils.copyFluidStackWithAmount(resource, limit, true);
            }
            int total = 0;
            int open = 0;
            for (int i = 0; i < size; i++) {
                accept[i] = 0;
                given[i] = 0;
                TileEntity tile = tiles[i];
                if (positions[i] == origin || !world.isBlockLoaded(tile.getPos())) { continue; }
                if (tile.isInvalid() || ICUtils.getExistingTileEntity(world, tile.getPos()) != tile) {
                    valid = false;
                    continue;
                }
                FluidStack probe = foreign[i] ? keep : strip;
                probe.amount = limit;
                int taken = Math.min(handlers[i].fill(probe, false), limit);
                if (taken <= 0) { continue; }
                accept[i] = taken;
                total += taken;
                open++;
            }
            if (total == 0) { return 0; }
            int amount = Math.min(limit, total);
            if (ICPipes.lastServed()) { serveLast(amount); }
            else { spread(amount, open); }
            if (!doFill) { return amount; }
            int filled = 0;
            for (int i = 0; i < size; i++) { if (given[i] > 0) { filled += handlers[i].fill(ICUtils.copyFluidStackWithAmount(resource, given[i], !foreign[i]), true); } }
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
