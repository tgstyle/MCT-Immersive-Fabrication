package mctmods.immersivefabrication.common.multiblocks.stone.logic;

import mctmods.immersivefabrication.common.gui.IFabGuiIds;
import mctmods.immersivefabrication.common.multiblocks.stone.ReverberatoryBasin;
import mctmods.immersivefabrication.common.multiblocks.stone.ReverberatoryFurnaceMultiblock;
import mctmods.immersivefabrication.common.util.StoneDoorShape;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class TileEntityReverberatoryFurnaceSlave extends StoneSlaveBase<TileEntityReverberatoryFurnaceSlave, TileEntityReverberatoryFurnaceMaster> {
    public static final int SLAG_SLOT = 3;
    public static final int PRODUCT_SLOT = 4;
    private static final AxisAlignedBB DOOR_BOX = new AxisAlignedBB(0.25D, 0.0D, 0.75D, 0.75D, 0.75D, 1.0D);
    private static final double DOOR_PIVOT_X = 0.25D;
    private static final double DOOR_PIVOT_Z = 0.8125D;

    public TileEntityReverberatoryFurnaceSlave() { super(ReverberatoryFurnaceMultiblock.instance); }

    @Override protected Class<TileEntityReverberatoryFurnaceMaster> masterType() { return TileEntityReverberatoryFurnaceMaster.class; }

    @Override protected String shapeName() { return "reverberatory_furnace"; }

    @Override protected int guiId() { return IFabGuiIds.REVERBERATORY_FURNACE; }

    @Override protected boolean guiCell() { return true; }

    private boolean swungDoorCell() {
        TileEntityReverberatoryFurnaceMaster m = formed ? master() : null;
        return m != null && StoneDoorShape.swungCell(true, m.poi("master").position, posInMultiblock(), m::isDoorOpen);
    }

    @Override protected int shapeKey() { return swungDoorCell() ? 1 : 0; }

    @Override protected List<AxisAlignedBB> processShape(BlockPos posInMultiblock, List<AxisAlignedBB> local) {
        if (!swungDoorCell()) { return local; }
        return StoneDoorShape.swung(StoneDoorShape.carve(local, DOOR_BOX), Collections.singletonList(DOOR_BOX), DOOR_PIVOT_X, DOOR_PIVOT_Z);
    }

    @Override protected boolean useDoor(EntityPlayer player, EnumHand hand, ItemStack heldItem, EnumFacing side) {
        TileEntityReverberatoryFurnaceMaster m = master();
        if (m == null || !posInMultiblock().equals(m.poi("master").position)) { return false; }
        if (world.isRemote) { return true; }
        long now = world.getTotalWorldTime();
        if (!m.isDoorOpen()) { m.setDoor(true, now); }
        else if (heldItem.isEmpty() || !insertHeld(m, player, heldItem)) { m.setDoor(false, now); }
        m.sync();
        return true;
    }

    private static boolean insertHeld(TileEntityReverberatoryFurnaceMaster furnace, EntityPlayer player, ItemStack held) {
        ItemStack remaining = furnace.getInput().insertItem(0, held, false);
        int accepted = held.getCount() - remaining.getCount();
        if (accepted > 0 && !player.capabilities.isCreativeMode) { held.shrink(accepted); }
        return accepted > 0;
    }

    private int basinSlot(TileEntityReverberatoryFurnaceMaster m) {
        BlockPos cell = posInMultiblock();
        if (cell.equals(m.poi("item_output0").position)) { return SLAG_SLOT; }
        return cell.equals(m.poi("item_output1").position) ? PRODUCT_SLOT : -1;
    }

    @Nullable private ReverberatoryBasin basin(@Nullable EnumFacing side) {
        TileEntityReverberatoryFurnaceMaster m = master();
        if (!formed || m == null || side == null || side == EnumFacing.UP) { return null; }
        int slot = basinSlot(m);
        if (slot < 0) { return null; }
        TileEntity neighbor = world.getTileEntity(getPos().offset(side));
        if (neighbor instanceof TileEntityReverberatoryFurnaceSlave && ((TileEntityReverberatoryFurnaceSlave)neighbor).master() == m) { return null; }
        return new ReverberatoryBasin(m, slot);
    }

    @Override public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing facing) {
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY && basin(facing) != null) { return true; }
        return super.hasCapability(capability, facing);
    }

    @SuppressWarnings("unchecked") @Override @Nullable public <C> C getCapability(@Nonnull Capability<C> capability, @Nullable EnumFacing facing) {
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) {
            ReverberatoryBasin basin = basin(facing);
            if (basin != null) { return (C)basin; }
        }
        return super.getCapability(capability, facing);
    }
}
