package mctmods.immersivefabrication.common.tileentities;

import mctmods.immersivefabrication.common.gui.IFabGuiIds;
import mctmods.immersivefabrication.common.multiblocks.stone.ReverberatoryFurnace;
import mctmods.immersivefabrication.common.util.StoneDoorShape;

import com.immersiveconvergence.api.shapes.Shapes;
import com.immersiveconvergence.api.util.ICInventoryHandler;
import com.immersiveconvergence.api.util.ICUtils;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class TileEntityReverberatoryFurnaceSlave extends StoneSlaveBase<TileEntityReverberatoryFurnaceSlave, TileEntityReverberatoryFurnaceMaster> {
    public static final int SLAG_SLOT = 3;
    public static final int PRODUCT_SLOT = 4;
    public static final int LEFTOVER_SLOT = 5;
    private static final AxisAlignedBB DOOR_BOX = new AxisAlignedBB(0.25D, 0.0D, 0.75D, 0.75D, 0.75D, 1.0D);
    private static final double DOOR_PIVOT_X = 0.25D;
    private static final double DOOR_PIVOT_Z = 0.8125D;

    public TileEntityReverberatoryFurnaceSlave() { super(ReverberatoryFurnace.instance); }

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
        return StoneDoorShape.swung(Shapes.carve(local, DOOR_BOX), Collections.singletonList(DOOR_BOX), DOOR_PIVOT_X, DOOR_PIVOT_Z);
    }

    @Override protected boolean useDoor(EntityPlayer player, EnumHand hand, ItemStack heldItem, EnumFacing side) {
        TileEntityReverberatoryFurnaceMaster m = master();
        if (m == null) { return false; }
        if (!posInMultiblock().equals(m.poi("master").position)) { return takeBasin(m, player, hand, heldItem); }
        if (world.isRemote) { return true; }
        long now = world.getTotalWorldTime();
        if (!m.isDoorOpen()) { m.setDoor(true, now); }
        else if (heldItem.isEmpty() || ICUtils.heldRefused(m.getInput(), player, heldItem)) { m.setDoor(false, now); }
        m.sync();
        return true;
    }

    private boolean takeBasin(TileEntityReverberatoryFurnaceMaster m, EntityPlayer player, EnumHand hand, ItemStack heldItem) {
        int slot = hand == EnumHand.MAIN_HAND && heldItem.isEmpty() ? takeSlot(m) : -1;
        if (slot < 0) { return false; }
        if (!world.isRemote) {
            ItemStack taken = m.getInventory().get(slot);
            m.getInventory().set(slot, ItemStack.EMPTY);
            ICUtils.giveBack(player, hand, taken);
            world.getChunk(getPos()).markDirty();
            m.sync();
        }
        return true;
    }

    private int takeSlot(TileEntityReverberatoryFurnaceMaster m) {
        int basin = basinSlot(m);
        if (basin == SLAG_SLOT) { return m.getInventory().get(SLAG_SLOT).isEmpty() ? -1 : SLAG_SLOT; }
        if (basin < 0) { return -1; }
        for (int slot : new int[]{PRODUCT_SLOT, LEFTOVER_SLOT}) {
            if (m.getInventory().get(slot).getItem() instanceof ItemBlock) { return slot; }
        }
        for (int slot : new int[]{PRODUCT_SLOT, LEFTOVER_SLOT}) {
            if (!m.getInventory().get(slot).isEmpty()) { return slot; }
        }
        return -1;
    }

    private int basinSlot(TileEntityReverberatoryFurnaceMaster m) {
        BlockPos cell = posInMultiblock();
        if (cell.equals(m.poi("item_output0").position)) { return SLAG_SLOT; }
        return cell.equals(m.poi("item_output1").position) ? PRODUCT_SLOT : -1;
    }

    @Nullable private ICInventoryHandler basin(@Nullable EnumFacing side) {
        TileEntityReverberatoryFurnaceMaster m = master();
        if (!formed || m == null || side == null || side == EnumFacing.UP) { return null; }
        int slot = basinSlot(m);
        if (slot < 0) { return null; }
        TileEntity neighbor = world.getTileEntity(getPos().offset(side));
        if (neighbor instanceof TileEntityReverberatoryFurnaceSlave && ((TileEntityReverberatoryFurnaceSlave)neighbor).master() == m) { return null; }
        return slot == PRODUCT_SLOT ? new ICInventoryHandler(2, m, PRODUCT_SLOT, false, true) : new ICInventoryHandler(1, m, slot, false, true);
    }

    @Override public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing facing) {
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY && basin(facing) != null) { return true; }
        return super.hasCapability(capability, facing);
    }

    @SuppressWarnings("unchecked") @Override @Nullable public <C> C getCapability(@Nonnull Capability<C> capability, @Nullable EnumFacing facing) {
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) {
            ICInventoryHandler basin = basin(facing);
            if (basin != null) { return (C)basin; }
        }
        return super.getCapability(capability, facing);
    }
}
