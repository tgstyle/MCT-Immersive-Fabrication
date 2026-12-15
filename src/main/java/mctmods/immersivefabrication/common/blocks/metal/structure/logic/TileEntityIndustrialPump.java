package mctmods.immersivefabrication.common.blocks.metal.structure.logic;

import mctmods.immersivefabrication.common.blocks.metal.structure.StructureBlock;
import mctmods.immersivefabrication.common.util.PumpFaces;
import mctmods.immersivefabrication.common.util.PumpSources;
import mctmods.immersivefabrication.core.IFabCommonConfig;

import com.immersiveconvergence.api.block.ICSideConfig;
import com.immersiveconvergence.api.block.ICTileEntityBase;
import com.immersiveconvergence.api.energy.ICFluxWrapper;
import com.immersiveconvergence.api.energy.IICInternalFluxHandler;
import com.immersiveconvergence.api.fluid.ICFluidAreaScan;
import com.immersiveconvergence.api.fluid.ICFluidBlocks;
import com.immersiveconvergence.api.fluid.ICFluidSplit;
import com.immersiveconvergence.api.fluid.ICPipes;
import com.immersiveconvergence.api.fluid.IICFluidPipe;
import com.immersiveconvergence.api.fluid.IICPipe;
import com.immersiveconvergence.api.multiblock.ICBlockInterfaces.IHasDummyBlocks;
import com.immersiveconvergence.api.util.ICFluidTank;
import com.immersiveconvergence.api.util.ICFluxStorage;
import com.immersiveconvergence.api.util.ICUtils;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidTankProperties;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class TileEntityIndustrialPump extends ICTileEntityBase implements ITickable, IICInternalFluxHandler, IHasDummyBlocks {
    private static final int CAPACITY = 8000;
    private static final int TANK = 4000;
    private static final int CONSUMPTION = 250;
    private static final int ACCELERATE = 5;
    private static final int PERIOD = 40;
    private static final int KEEP_PERIOD = 20;
    private static final int ACTIVE_HOLD = PERIOD + 1;
    private static final double DEGREES_PER_TICK = 72.0D;
    final ICFluidTank tank = new ICFluidTank(TANK, this::markDirty);
    private final ICFluxStorage energy = new ICFluxStorage(CAPACITY);
    private final ICFluidAreaScan scan = new ICFluidAreaScan();
    private boolean areaScanning;
    private final PumpFluidHandler[] handlers = new PumpFluidHandler[6];
    private int[] sideConfig = PumpFaces.defaults();
    private boolean dummy;
    private boolean active;
    private EnumFacing facing = EnumFacing.NORTH;
    private long lastMoved = -ACTIVE_HOLD - 1;
    private float angle;
    private double spinStamp = Double.NaN;
    @Nullable private ICFluxWrapper wrapper;

    public TileEntityIndustrialPump asDummy() {
        dummy = true;
        return this;
    }

    public ICSideConfig config(EnumFacing side) { return ICSideConfig.values()[sideConfig[side.getIndex()] + 1]; }

    public EnumFacing getFacing() { return facing; }

    public boolean isActive() { return active; }

    public void placed(EntityLivingBase placer) {
        facing = placer.getHorizontalFacing();
        markDirty();
        markContainingBlockForUpdate(null);
    }

    public int faceCode() { return PumpFaces.encode(sideConfig); }

    public boolean configurable(EnumFacing side) { return !dummy && side != EnumFacing.UP; }

    public void cycle(EnumFacing side) {
        sideConfig[side.getIndex()] = ICSideConfig.next(config(side)).ordinal() - 1;
        clearArea();
        markDirty();
        markContainingBlockForUpdate(null);
    }

    @Override public boolean isDummy() { return dummy; }

    @Override public boolean isLogicDummy() { return dummy; }

    @Override public void placeDummies(BlockPos pos, IBlockState state, EnumFacing side, float hitX, float hitY, float hitZ) {
        if (!dummy) { world.setBlockState(pos.up(), ((StructureBlock)state.getBlock()).topState()); }
    }

    @Override public void breakDummies(BlockPos pos, IBlockState state) {
        StructureBlock block = (StructureBlock)state.getBlock();
        if (dummy) {
            if (block.isPump(world.getBlockState(pos.down()))) { world.destroyBlock(pos.down(), true); }
        }
        else if (block.isPumpTop(world.getBlockState(pos.up()))) { world.setBlockToAir(pos.up()); }
    }

    public float spinAngle(double time) {
        if (!Double.isNaN(spinStamp) && active) { angle = (float)((angle + Math.max(0.0D, time - spinStamp) * DEGREES_PER_TICK) % 360.0D); }
        spinStamp = time;
        return angle;
    }

    @SideOnly(Side.CLIENT) @Override @Nonnull public AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(pos, pos.add(1, 2, 1)); }

    @Override public void update() {
        if (dummy || world.isRemote) { return; }
        boolean moved = false;
        FluidStack held = tank.getFluid();
        if (held != null) {
            int sent = output(held);
            tank.drain(sent, true);
            moved = sent > 0;
        }
        boolean powered = world.getRedstonePowerFromNeighbors(pos) > 0 || world.getRedstonePowerFromNeighbors(pos.up()) > 0;
        if (powered) {
            for (EnumFacing side : EnumFacing.VALUES) { if (config(side) == ICSideConfig.INPUT && pull(side)) { moved = true; } }
            if (pumpArea()) { moved = true; }
        }
        scanArea();
        long time = world.getTotalWorldTime();
        if (moved && powered) { lastMoved = time; }
        boolean running = powered && time - lastMoved <= ACTIVE_HOLD;
        if (running == active) { return; }
        active = running;
        syncToTrackingClients();
    }

    private boolean pull(EnumFacing side) {
        TileEntity source = ICUtils.getExistingTileEntity(world, pos.offset(side));
        IFluidHandler handler = source == null ? null : source.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, side.getOpposite());
        if (handler == null) { return false; }
        FluidStack offered = handler.drain(ICPipes.getTransferableAmount(false), false);
        if (offered == null || offered.amount <= 0) { return false; }
        IICFluidPipe.stripPressure(offered);
        int sent = output(offered);
        handler.drain(sent, true);
        return sent > 0;
    }

    private boolean pumpArea() {
        int phase = (int)Math.floorMod(world.getTotalWorldTime() - (pos.getX() ^ pos.getZ()), PERIOD);
        if (phase % KEEP_PERIOD != 0) { return false; }
        BlockPos target = scan.target();
        if (target == null) {
            if (phase == 0 && !areaScanning) { restartArea(pos); }
            return false;
        }
        FluidStack stack = ICFluidBlocks.drain(world, target, false);
        if (stack == null || !PumpSources.pumps(stack.getFluid())) {
            scan.dropTarget();
            return false;
        }
        IBlockState replacement = PumpSources.replacement(stack.getFluid());
        if (replacement == null && ICFluidBlocks.adjacentSources(world, target, stack.getFluid()) < IFabCommonConfig.pump.pump_keep_min_sources) {
            scan.dropTarget();
            return false;
        }
        if (replacement != null && phase != 0) { return false; }
        if (tank.fill(stack, false) != stack.amount || energy.extractEnergy(CONSUMPTION, true) < CONSUMPTION) { return false; }
        energy.extractEnergy(CONSUMPTION, false);
        if (replacement != null) {
            ICFluidBlocks.take(world, target, replacement);
            scan.dropTarget();
        }
        tank.fill(stack, true);
        markDirty();
        return true;
    }

    private void clearArea() {
        scan.reset();
        areaScanning = false;
    }

    private void restartArea(BlockPos origin) {
        clearArea();
        for (EnumFacing side : EnumFacing.VALUES) { if (config(side) == ICSideConfig.INPUT) { scan.seed(origin.offset(side)); } }
        areaScanning = scan.scanning();
    }

    private void scanArea() {
        if (!areaScanning) { return; }
        areaScanning = scan.step(world, PumpSources::pumps);
    }

    private int output(FluidStack fs) {
        if (fs.amount <= 0) { return 0; }
        IFluidHandler[] targets = new IFluidHandler[6];
        boolean[] pipes = new boolean[6];
        int[] room = new int[6];
        for (EnumFacing side : EnumFacing.VALUES) {
            if (config(side) != ICSideConfig.OUTPUT) { continue; }
            TileEntity tile = ICUtils.getExistingTileEntity(world, pos.offset(side));
            IFluidHandler handler = tile == null ? null : tile.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, side.getOpposite());
            if (handler == null) { continue; }
            int i = side.getIndex();
            targets[i] = handler;
            pipes[i] = tile instanceof IICPipe;
            room[i] = handler.fill(ICFluidSplit.shipment(fs, fs.amount, pipes[i] && energy.extractEnergy(ACCELERATE, true) >= ACCELERATE), false);
        }
        return ICFluidSplit.byRoom(fs.amount, room, 6, (i, share) -> {
            boolean push = pipes[i] && energy.extractEnergy(ACCELERATE, true) >= ACCELERATE;
            if (push) { energy.extractEnergy(ACCELERATE, false); }
            return targets[i].fill(ICFluidSplit.shipment(fs, share, push), true);
        });
    }

    @Nullable private TileEntityIndustrialPump master() {
        if (!dummy) { return this; }
        TileEntity below = ICUtils.getExistingTileEntity(world, pos.down());
        return below instanceof TileEntityIndustrialPump ? (TileEntityIndustrialPump)below : null;
    }

    @Override @Nonnull public ICFluxStorage getStorage() {
        TileEntityIndustrialPump master = master();
        return master == null ? energy : master.energy;
    }

    @Override @Nonnull public ICSideConfig getSideConfig(@Nullable EnumFacing side) { return dummy && side == EnumFacing.UP ? ICSideConfig.INPUT : ICSideConfig.NONE; }

    @Override @Nullable public ICFluxWrapper getCapabilityWrapper(@Nullable EnumFacing side) {
        if (!dummy || side != EnumFacing.UP) { return null; }
        if (wrapper == null) { wrapper = new ICFluxWrapper(this, EnumFacing.UP); }
        return wrapper;
    }

    @Override public void postEnergyTransferUpdate(int moved, boolean simulate) { if (!simulate && moved != 0) { markDirty(); } }

    @Override public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing facing) { return capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY && facing != null && !dummy && config(facing) != ICSideConfig.NONE || super.hasCapability(capability, facing); }

    @SuppressWarnings("unchecked") @Override public <T> T getCapability(@Nonnull Capability<T> capability, @Nullable EnumFacing facing) {
        if (capability != CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY || facing == null || dummy || config(facing) == ICSideConfig.NONE) { return super.getCapability(capability, facing); }
        int i = facing.getIndex();
        if (handlers[i] == null) { handlers[i] = new PumpFluidHandler(facing); }
        return (T)handlers[i];
    }

    @Override public void readCustomNBT(NBTTagCompound nbt, boolean descPacket) {
        int[] saved = nbt.getIntArray("sideConfig");
        sideConfig = saved.length == 6 ? saved : PumpFaces.defaults();
        dummy = nbt.getBoolean("dummy");
        active = nbt.getBoolean("active");
        facing = nbt.hasKey("facing") ? EnumFacing.byHorizontalIndex(nbt.getInteger("facing")) : EnumFacing.NORTH;
        tank.readFromNBT(nbt.getCompoundTag("tank"));
        energy.readFromNBT(nbt);
        if (descPacket && world != null) { world.markBlockRangeForRenderUpdate(pos, pos.up()); }
    }

    @Override public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket) {
        nbt.setIntArray("sideConfig", sideConfig);
        nbt.setBoolean("dummy", dummy);
        nbt.setInteger("facing", facing.getHorizontalIndex());
        if (descPacket) { nbt.setBoolean("active", active); }
        nbt.setTag("tank", tank.writeToNBT(new NBTTagCompound()));
        energy.writeToNBT(nbt);
    }

    private final class PumpFluidHandler implements IFluidHandler {
        private final EnumFacing side;

        private PumpFluidHandler(EnumFacing side) { this.side = side; }

        @Override public IFluidTankProperties[] getTankProperties() { return tank.getTankProperties(); }

        @Override public int fill(FluidStack resource, boolean doFill) { return resource == null || config(side) != ICSideConfig.INPUT ? 0 : tank.fill(resource, doFill); }

        @Override @Nullable public FluidStack drain(FluidStack resource, boolean doDrain) { return resource == null || config(side) != ICSideConfig.OUTPUT ? null : tank.drain(resource, doDrain); }

        @Override @Nullable public FluidStack drain(int maxDrain, boolean doDrain) { return config(side) != ICSideConfig.OUTPUT ? null : tank.drain(maxDrain, doDrain); }
    }
}
