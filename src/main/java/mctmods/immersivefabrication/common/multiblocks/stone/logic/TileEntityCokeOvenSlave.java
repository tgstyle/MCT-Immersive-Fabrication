package mctmods.immersivefabrication.common.multiblocks.stone.logic;

import mctmods.immersivefabrication.common.gui.IFabGuiIds;
import mctmods.immersivefabrication.common.multiblocks.stone.CokeOvenMultiblock;
import mctmods.immersivefabrication.common.util.StoneDoorShape;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.List;

public class TileEntityCokeOvenSlave extends StoneSlaveBase<TileEntityCokeOvenSlave, TileEntityCokeOvenMaster> {
    private static final BlockPos DOOR_CELL = new BlockPos(1, 1, 0);
    private static final double DOOR_PIVOT_X = 0.0D;
    private static final double DOOR_PIVOT_Z = 1.0D;

    public TileEntityCokeOvenSlave() { super(CokeOvenMultiblock.instance); }

    @Override protected Class<TileEntityCokeOvenMaster> masterType() { return TileEntityCokeOvenMaster.class; }

    @Override protected String shapeName() { return "coke_oven"; }

    @Override protected int guiId() { return IFabGuiIds.COKE_OVEN; }

    @Override protected boolean guiCell() { return true; }

    private boolean swungDoorCell() { return StoneDoorShape.swungCell(formed, DOOR_CELL, posInMultiblock(), () -> { TileEntityCokeOvenMaster m = master(); return m != null && m.isDoorOpen(); }); }

    @Override protected int shapeKey() { return swungDoorCell() ? 1 : 0; }

    @Override protected List<AxisAlignedBB> processShape(BlockPos posInMultiblock, List<AxisAlignedBB> local) {
        if (!swungDoorCell() || local.isEmpty()) { return local; }
        return StoneDoorShape.swung(local.subList(0, 1), local.subList(1, local.size()), DOOR_PIVOT_X, DOOR_PIVOT_Z);
    }

    @Override protected boolean useDoor(EntityPlayer player, EnumHand hand, ItemStack heldItem, EnumFacing side) {
        TileEntityCokeOvenMaster m = master();
        return m != null && handleDoor(m, player, hand, heldItem, side, posInMultiblock(), getPos());
    }

    private static boolean handleDoor(TileEntityCokeOvenMaster master, EntityPlayer player, EnumHand hand, ItemStack held, EnumFacing side, BlockPos cell, BlockPos pos) {
        EnumFacing front = master.getFacing().getOpposite();
        boolean inside = master.isDoorOpen() && side == front && pos.equals(master.getPos().offset(master.getFacing().rotateYCCW()));
        if (!DOOR_CELL.equals(cell) && !inside) { return false; }
        if (master.getWorld().isRemote) { return true; }
        long now = master.getWorld().getTotalWorldTime();
        ItemStack chamber = master.getChamber();
        if (!master.isDoorOpen()) {
            if (master.getProgress() > 0 && TileEntityCokeOvenMaster.isCoalBlock(chamber)) {
                master.setChamber(ItemStack.EMPTY);
                master.loseCooking();
                master.setFire(TileEntityCokeOvenMaster.FIRE_TICKS);
            }
            master.setDoor(true, now);
        }
        else if (TileEntityCokeOvenMaster.isCokeBlock(chamber)) {
            ItemHandlerHelper.giveItemToPlayer(player, chamber, hand == EnumHand.MAIN_HAND ? player.inventory.currentItem : -1);
            master.setChamber(ItemStack.EMPTY);
        }
        else {
            if (chamber.isEmpty() && TileEntityCokeOvenMaster.isCoalBlock(held)) {
                master.setChamber(ItemHandlerHelper.copyStackWithSize(held, 1));
                if (!player.capabilities.isCreativeMode) { held.shrink(1); }
            }
            master.setDoor(false, now);
        }
        master.sync();
        return true;
    }
}
