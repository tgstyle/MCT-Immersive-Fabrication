package mctmods.immersivefabrication.common.multiblocks.stone.logic;

import mctmods.immersivefabrication.common.gui.IFabGuiIds;
import mctmods.immersivefabrication.common.multiblocks.stone.TarStillMultiblock;
import mctmods.immersivefabrication.common.util.StoneDoorShape;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TileEntityTarStillSlave extends StoneSlaveBase<TileEntityTarStillSlave, TileEntityTarStillMaster> {
    private static final BlockPos DOOR_CELL = new BlockPos(1, 0, 0);
    private static final AxisAlignedBB DOOR_BOX = new AxisAlignedBB(0.0D, 0.0D, 0.75D, 1.0D, 1.0D, 0.84375D);
    private static final double DOOR_PIVOT_X = 0.0D;
    private static final double DOOR_PIVOT_Z = 0.78125D;

    public TileEntityTarStillSlave() { super(TarStillMultiblock.instance); }

    @Override protected Class<TileEntityTarStillMaster> masterType() { return TileEntityTarStillMaster.class; }

    @Override protected String shapeName() { return "tar_still"; }

    @Override protected int guiId() { return IFabGuiIds.TAR_STILL; }

    @Override protected boolean guiCell() { return true; }

    private boolean swungDoorCell() {
        TileEntityTarStillMaster m = formed ? master() : null;
        return m != null && StoneDoorShape.swungCell(true, DOOR_CELL, posInMultiblock(), m::isDoorOpen);
    }

    @Override protected int shapeKey() { return swungDoorCell() ? 1 : 0; }

    @Override protected List<AxisAlignedBB> processShape(BlockPos posInMultiblock, List<AxisAlignedBB> local) {
        if (!DOOR_CELL.equals(posInMultiblock)) { return local; }
        if (swungDoorCell()) { return StoneDoorShape.swung(Collections.emptyList(), Collections.singletonList(DOOR_BOX), DOOR_PIVOT_X, DOOR_PIVOT_Z); }
        List<AxisAlignedBB> closed = new ArrayList<>(local);
        closed.add(DOOR_BOX);
        return closed;
    }

    @Override protected boolean useDoor(EntityPlayer player, EnumHand hand, ItemStack heldItem, EnumFacing side) {
        TileEntityTarStillMaster m = master();
        if (m == null || !DOOR_CELL.equals(posInMultiblock())) { return false; }
        if (world.isRemote) { return true; }
        long now = world.getTotalWorldTime();
        ItemStack fuel = m.getInventory().get(TileEntityTarStillMaster.FUEL_SLOT);
        if (!m.isDoorOpen()) { m.setDoor(true, now); }
        else if (heldItem.isEmpty() && !fuel.isEmpty()) {
            giveBack(player, hand, fuel);
            m.getInventory().set(TileEntityTarStillMaster.FUEL_SLOT, ItemStack.EMPTY);
        }
        else if (heldItem.isEmpty() || heldRefused(m.getInput(), player, heldItem)) { m.setDoor(false, now); }
        world.getChunk(getPos()).markDirty();
        m.sync();
        return true;
    }
}
