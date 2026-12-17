package mctmods.immersivefabrication.common.blocks.metal.structure.logic;

import mctmods.immersivefabrication.common.blocks.metal.structure.IndustrialPumpBlock;
import mctmods.immersivefabrication.common.util.FluidTanks;
import mctmods.immersivefabrication.common.util.PumpFaces;
import mctmods.immersivefabrication.common.util.PumpSources;
import mctmods.immersivefabrication.core.config.IFabCommonConfig;
import mctmods.immersivefabrication.core.registration.IFabBlockEntities;

import com.immersiveconvergence.api.block.BaseBlockEntity;
import com.immersiveconvergence.api.block.IServerTickableBE;
import com.immersiveconvergence.api.energy.ICEnergyStorage;
import com.immersiveconvergence.api.fluid.ICFluidAreaScan;
import com.immersiveconvergence.api.fluid.ICFluidBlocks;
import com.immersiveconvergence.api.fluid.ICFluidSplit;
import com.immersiveconvergence.api.fluid.ICPipes;
import com.immersiveconvergence.api.fluid.IICFluidPipe;
import com.immersiveconvergence.api.multiblock.process.ProcessContext;
import com.immersiveconvergence.api.multiblock.util.DirectionUtils;
import com.immersiveconvergence.api.multiblock.util.SafeChunkUtils;
import com.immersiveconvergence.api.util.MarkableFluidTank;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.IFluidTank;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

public final class IndustrialPumpBlockEntity extends BaseBlockEntity implements IServerTickableBE {
    private static final int CAPACITY = 8000;
    private static final int TANK = 4000;
    private static final int CONSUMPTION = 250;
    private static final int ACCELERATE = 5;
    private static final int PERIOD = 40;
    private static final int KEEP_PERIOD = 20;
    private static final int ACTIVE_HOLD = PERIOD + 1;
    private static final double DEGREES_PER_TICK = 72.0D;
    public static final ModelProperty<Integer> FACES = new ModelProperty<>();
    final MarkableFluidTank tank = new MarkableFluidTank(TANK, v -> setChanged());
    private final ICEnergyStorage energy = new ICEnergyStorage(CAPACITY) {
        @Override public int receiveEnergy(int maxReceive, boolean simulate) {
            int received = super.receiveEnergy(maxReceive, simulate);
            if (!simulate && received != 0) { setChanged(); }
            return received;
        }
    };
    private final PumpFluidHandler[] handlers = new PumpFluidHandler[6];
    private final ICFluidAreaScan scan = new ICFluidAreaScan();
    private int[] sideConfig = PumpFaces.defaults();
    private boolean dummy;
    private boolean active;
    private Direction facing = Direction.NORTH;
    private long lastMoved = -ACTIVE_HOLD - 1;
    private float angle;
    private double spinStamp = Double.NaN;

    public IndustrialPumpBlockEntity(BlockPos pos, BlockState state) {
        super(IFabBlockEntities.INDUSTRIAL_PUMP.get(), pos, state);
        dummy = state.getValue(IndustrialPumpBlock.HALF) == DoubleBlockHalf.UPPER;
    }

    public int config(Direction side) { return sideConfig[side.get3DDataValue()]; }

    public int faceCode() { return PumpFaces.encode(sideConfig); }

    public boolean configurable(Direction side) { return !dummy && side != Direction.UP; }

    public void cycle(Direction side) {
        sideConfig[side.get3DDataValue()] = PumpFaces.next(side, config(side));
        invalidateCapabilities();
        scan.reset();
        setChanged();
        markContainingBlockForUpdate(null);
    }

    public boolean isDummy() { return dummy; }

    public boolean isActive() { return active; }

    public void placed(Direction placerFacing) {
        facing = placerFacing;
        setChanged();
        markContainingBlockForUpdate(null);
    }

    private void syncUpperState(Level world) {
        BlockPos above = worldPosition.above();
        BlockState upper = world.getBlockState(above);
        if (!(upper.getBlock() instanceof IndustrialPumpBlock)) { return; }
        BlockState synced = upper.setValue(IndustrialPumpBlock.ACTIVE, active).setValue(IndustrialPumpBlock.FACING, facing);
        if (synced != upper) { world.setBlock(above, synced, Block.UPDATE_CLIENTS); }
    }

    public float spinAngle(double time) {
        if (!Double.isNaN(spinStamp) && active) { angle = (float)((angle + Math.max(0.0D, time - spinStamp) * DEGREES_PER_TICK) % 360.0D); }
        spinStamp = time;
        return angle;
    }

    @Override @Nonnull public ModelData getModelData() { return ModelData.builder().with(FACES, faceCode()).build(); }

    @Override public void tickServer() {
        Level world = getLevelNonnull();
        boolean moved = false;
        FluidStack held = tank.getFluid();
        if (!held.isEmpty()) {
            int sent = output(held);
            tank.drain(sent, FluidAction.EXECUTE);
            moved = sent > 0;
        }
        boolean powered = world.getBestNeighborSignal(worldPosition) > 0 || world.getBestNeighborSignal(worldPosition.above()) > 0;
        if (powered) {
            for (Direction side : DirectionUtils.VALUES) { if (config(side) == PumpFaces.INPUT && pull(side)) { moved = true; } }
            if (pumpArea(world)) { moved = true; }
        }
        scan.step(world, PumpSources::pumps);
        long time = world.getGameTime();
        if (moved && powered) { lastMoved = time; }
        boolean running = powered && time - lastMoved <= ACTIVE_HOLD;
        if (running != active) {
            active = running;
            BlockState state = getBlockState();
            world.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
        syncUpperState(world);
    }

    private boolean pull(Direction side) {
        IFluidHandler handler = handler(neighbor(side), side);
        if (handler == null) { return false; }
        FluidStack offered = handler.drain(ICPipes.getTransferableAmount(false), FluidAction.SIMULATE);
        if (offered.isEmpty()) { return false; }
        IICFluidPipe.stripPressure(offered);
        int sent = output(offered);
        handler.drain(sent, FluidAction.EXECUTE);
        return sent > 0;
    }

    private boolean pumpArea(Level world) {
        int phase = Math.floorMod(world.getGameTime() - (worldPosition.getX() ^ worldPosition.getZ()), PERIOD);
        if (phase % KEEP_PERIOD != 0) { return false; }
        BlockPos target = scan.target();
        if (target == null) {
            if (phase == 0 && !scan.scanning()) { restart(worldPosition, sideConfig); }
            return false;
        }
        FluidStack stack = ICFluidBlocks.source(world, target);
        if (stack.isEmpty() || !PumpSources.pumps(stack.getFluid())) {
            scan.dropTarget();
            return false;
        }
        BlockState replacement = PumpSources.replacement(stack.getFluid());
        if (replacement == null && ICFluidBlocks.adjacentSources(world, target, stack.getFluid()) < IFabCommonConfig.PUMP_KEEP_MIN_SOURCES.get()) {
            scan.dropTarget();
            return false;
        }
        if (replacement != null && phase != 0) { return false; }
        if (tank.fill(stack, FluidAction.SIMULATE) != stack.getAmount() || energy.extractEnergy(CONSUMPTION, true) < CONSUMPTION) { return false; }
        energy.extractEnergy(CONSUMPTION, false);
        if (replacement != null) {
            ICFluidBlocks.take(world, target, replacement);
            scan.dropTarget();
        }
        tank.fill(stack, FluidAction.EXECUTE);
        setChanged();
        return true;
    }

    private void restart(BlockPos origin, int[] sideConfig) {
        scan.reset();
        for (Direction side : DirectionUtils.VALUES) {
            if (sideConfig[side.get3DDataValue()] == PumpFaces.INPUT) { scan.seed(origin.relative(side)); }
        }
    }

    private int output(FluidStack fs) {
        if (fs.getAmount() <= 0) { return 0; }
        IFluidHandler[] targets = new IFluidHandler[6];
        int[] room = new int[6];
        boolean[] accelerated = new boolean[6];
        for (Direction side : DirectionUtils.VALUES) {
            if (config(side) != PumpFaces.OUTPUT) { continue; }
            BlockEntity neighbor = neighbor(side);
            IFluidHandler handler = handler(neighbor, side);
            if (handler == null) { continue; }
            int i = side.get3DDataValue();
            targets[i] = handler;
            accelerated[i] = IICFluidPipe.is(neighbor) && energy.extractEnergy(ACCELERATE, true) >= ACCELERATE;
            room[i] = handler.fill(ICFluidSplit.shipment(fs, fs.getAmount(), accelerated[i]), FluidAction.SIMULATE);
        }
        return ICFluidSplit.byRoom(fs.getAmount(), room, 6, (i, share) -> {
            boolean push = accelerated[i] && energy.extractEnergy(ACCELERATE, true) >= ACCELERATE;
            if (push) { energy.extractEnergy(ACCELERATE, false); }
            return targets[i].fill(ICFluidSplit.shipment(fs, share, push), FluidAction.EXECUTE);
        });
    }

    @Nullable private BlockEntity neighbor(Direction side) { return SafeChunkUtils.getExistingBlockEntity(getLevelNonnull(), worldPosition.relative(side)); }

    @Nullable private IFluidHandler handler(@Nullable BlockEntity neighbor, Direction side) { return neighbor == null ? null : getLevelNonnull().getCapability(Capabilities.FluidHandler.BLOCK, neighbor.getBlockPos(), null, neighbor, side.getOpposite()); }

    @Nullable private IndustrialPumpBlockEntity master() {
        if (!dummy) { return this; }
        return getLevelNonnull().getBlockEntity(worldPosition.below()) instanceof IndustrialPumpBlockEntity below ? below : null;
    }

    @Override @Nullable public IEnergyStorage getEnergyStorage() {
        IndustrialPumpBlockEntity master = master();
        return master == null ? null : master.energy;
    }

    @Override public IFluidTank[] getInternalTanks() {
        IndustrialPumpBlockEntity master = master();
        return master == null ? ProcessContext.EMPTY_TANKS : new IFluidTank[]{master.tank};
    }

    @Nullable public IFluidHandler fluidHandler(@Nullable Direction side) {
        if (side == null || dummy || config(side) == PumpFaces.NONE) { return null; }
        int i = side.get3DDataValue();
        if (handlers[i] == null) { handlers[i] = new PumpFluidHandler(this, side); }
        return handlers[i];
    }

    @Nullable public IEnergyStorage energyHandler(@Nullable Direction side) {
        if (!dummy || side != Direction.UP) { return null; }
        IndustrialPumpBlockEntity master = master();
        return master == null ? null : master.energy;
    }

    @Override public void readCustomNBT(CompoundTag nbt, boolean descPacket) {
        int[] saved = nbt.getIntArray("sideConfig");
        sideConfig = saved.length == 6 ? saved : PumpFaces.defaults();
        invalidateCapabilities();
        if (nbt.contains("dummy", Tag.TAG_BYTE)) { dummy = nbt.getBoolean("dummy"); }
        active = nbt.getBoolean("active");
        facing = nbt.contains("facing", Tag.TAG_INT) ? Direction.from2DDataValue(nbt.getInt("facing")) : Direction.NORTH;
        energy.setStoredEnergy(nbt.getInt("ifluxEnergy"));
        if (descPacket && level != null) {
            requestModelDataUpdate();
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_IMMEDIATE);
        }
    }

    @Override public void writeCustomNBT(CompoundTag nbt, boolean descPacket) {
        nbt.putIntArray("sideConfig", sideConfig);
        nbt.putBoolean("dummy", dummy);
        nbt.putInt("facing", facing.get2DDataValue());
        if (descPacket) { nbt.putBoolean("active", active); }
        nbt.putInt("ifluxEnergy", energy.getEnergyStored());
    }

    @Override protected void loadAdditional(@Nonnull CompoundTag tag, @Nonnull HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        FluidTanks.read(tank, registries, tag.getCompound("tank"));
    }

    @Override protected void saveAdditional(@Nonnull CompoundTag tag, @Nonnull HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("tank", tank.writeToNBT(registries, new CompoundTag()));
    }

    private record PumpFluidHandler(IndustrialPumpBlockEntity pump, Direction side) implements IFluidHandler {
        @Override public int getTanks() { return 1; }

        @Override @Nonnull public FluidStack getFluidInTank(int tank) { return pump.tank.getFluid(); }

        @Override public int getTankCapacity(int tank) { return pump.tank.getCapacity(); }

        @Override public boolean isFluidValid(int tank, @Nonnull FluidStack stack) { return pump.tank.isFluidValid(tank, stack); }

        @Override public int fill(@Nonnull FluidStack resource, @Nonnull FluidAction action) { return pump.config(side) != PumpFaces.INPUT ? 0 : pump.tank.fill(resource, action); }

        @Override @Nonnull public FluidStack drain(@Nonnull FluidStack resource, @Nonnull FluidAction action) { return pump.config(side) != PumpFaces.OUTPUT ? FluidStack.EMPTY : pump.tank.drain(resource, action); }

        @Override @Nonnull public FluidStack drain(int maxDrain, @Nonnull FluidAction action) { return pump.config(side) != PumpFaces.OUTPUT ? FluidStack.EMPTY : pump.tank.drain(maxDrain, action); }
    }
}
