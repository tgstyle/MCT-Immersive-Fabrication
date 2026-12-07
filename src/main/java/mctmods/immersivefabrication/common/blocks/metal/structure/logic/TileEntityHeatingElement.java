package mctmods.immersivefabrication.common.blocks.metal.structure.logic;

import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.api.block.ICSideConfig;
import com.immersiveconvergence.api.block.ICTileEntityBase;
import com.immersiveconvergence.api.bridge.ICBridges;
import com.immersiveconvergence.api.energy.ICFluxWrapper;
import com.immersiveconvergence.api.energy.IICInternalFluxHandler;
import com.immersiveconvergence.api.multiblock.ICBlockInterfaces.IActiveState;
import com.immersiveconvergence.api.multiblock.ICBlockInterfaces.IDirectionalTile;
import com.immersiveconvergence.api.util.ICFluxStorage;
import com.immersiveconvergence.api.util.ICFurnaceHeater;
import com.immersiveconvergence.api.util.ICUtils;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class TileEntityHeatingElement extends ICTileEntityBase implements ITickable, IICInternalFluxHandler, IActiveState, IDirectionalTile {
    private static final int CAPACITY = 32000;
    private static final int TRANSFER = 256;
    private static final int WORK_THRESHOLD = 3200;
    private static final int HEAT_COST = 8;
    private static final int SPEEDUP_COST = 24;
    private final ICFluxStorage energy = new ICFluxStorage(CAPACITY, TRANSFER);
    private EnumFacing facing = EnumFacing.NORTH;
    private boolean active;
    @Nullable private ICFluxWrapper wrapper;

    @Override public void update() {
        if (world.isRemote) { return; }
        boolean wasActive = active;
        boolean redstone = world.getRedstonePowerFromNeighbors(pos) > 0;
        if (active && !redstone) { active = false; }
        if (energy.getEnergyStored() > WORK_THRESHOLD || wasActive) {
            for (EnumFacing side : EnumFacing.VALUES) { heat(ICUtils.getExistingTileEntity(world, pos.offset(side)), redstone); }
        }
        if (active == wasActive) { return; }
        markDirty();
        markContainingBlockForUpdate(null);
    }

    private void heat(@Nullable TileEntity target, boolean redstone) {
        if (target == null) { return; }
        int available = energy.getEnergyStored();
        int consumed;
        if (ICMods.immersiveEngineering()) { consumed = ICBridges.tile().heatExternal(target, available, redstone); }
        else { consumed = target instanceof TileEntityFurnace ? ICFurnaceHeater.heat((TileEntityFurnace)target, available, redstone, HEAT_COST, SPEEDUP_COST) : 0; }
        if (consumed <= 0) { return; }
        energy.extractEnergy(consumed, false);
        active = true;
        markDirty();
    }

    @Override public boolean getIsActive() { return active || world.getRedstonePowerFromNeighbors(pos) > 0; }

    @Override @Nonnull public ICFluxStorage getStorage() { return energy; }

    @Override @Nonnull public ICSideConfig getSideConfig(@Nullable EnumFacing side) { return side == facing ? ICSideConfig.INPUT : ICSideConfig.NONE; }

    @Override @Nullable public ICFluxWrapper getCapabilityWrapper(EnumFacing side) {
        if (side != facing) { return null; }
        if (wrapper == null || wrapper.side != facing) { wrapper = new ICFluxWrapper(this, facing); }
        return wrapper;
    }

    @Override public void postEnergyTransferUpdate(int moved, boolean simulate) { if (!simulate && moved != 0) { markDirty(); } }

    @Override public EnumFacing getFacing() { return facing; }

    @Override public void setFacing(EnumFacing facing) { this.facing = facing; }

    @Override public int getFacingLimitation() { return 1; }

    @Override public boolean mirrorFacingOnPlacement(EntityLivingBase placer) { return placer.isSneaking(); }

    @Override public boolean canHammerRotate(EnumFacing side, float hitX, float hitY, float hitZ, EntityLivingBase entity) { return false; }

    @Override public boolean cannotRotate(EnumFacing axis) { return facing.getAxis() == EnumFacing.Axis.Y; }

    public void placed(EntityLivingBase placer, EnumFacing side, float hitX, float hitY, float hitZ) {
        facing = getFacingForPlacement(placer, pos, side, hitX, hitY, hitZ);
        markDirty();
    }

    public void turn(EnumFacing side, boolean sneaking) {
        EnumFacing turned = facing.rotateAround(side.getAxis());
        facing = sneaking ? turned.getOpposite() : turned;
        markDirty();
        markContainingBlockForUpdate(null);
    }

    @Override public void readCustomNBT(NBTTagCompound nbt, boolean descPacket) {
        facing = EnumFacing.byIndex(nbt.getInteger("facing"));
        energy.readFromNBT(nbt);
        active = nbt.getBoolean("active");
        if (descPacket && world != null) { world.markBlockRangeForRenderUpdate(pos, pos); }
    }

    @Override public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket) {
        nbt.setInteger("facing", facing.getIndex());
        energy.writeToNBT(nbt);
        nbt.setBoolean("active", active);
    }
}
