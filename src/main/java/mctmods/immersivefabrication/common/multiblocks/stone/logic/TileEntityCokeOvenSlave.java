package mctmods.immersivefabrication.common.multiblocks.stone.logic;

import mctmods.immersivefabrication.common.gui.IFabGuiIds;
import mctmods.immersivefabrication.common.multiblocks.stone.CokeOvenMultiblock;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.List;

public class TileEntityCokeOvenSlave extends StoneSlaveBase<TileEntityCokeOvenSlave, TileEntityCokeOvenMaster> {
    private static final BlockPos DOOR_CELL = new BlockPos(1, 1, 0);

    public TileEntityCokeOvenSlave() { super(CokeOvenMultiblock.instance); }

    @Override protected Class<TileEntityCokeOvenMaster> masterType() { return TileEntityCokeOvenMaster.class; }

    @Override protected String shapeName() { return "coke_oven"; }

    @Override protected int guiId() { return IFabGuiIds.COKE_OVEN; }

    @Override protected boolean guiCell() { return true; }

    private boolean swungDoorCell() {
        if (!formed || !DOOR_CELL.equals(posInMultiblock())) { return false; }
        TileEntityCokeOvenMaster m = master();
        return m != null && m.isDoorOpen();
    }

    @Override protected int shapeKey() { return swungDoorCell() ? 1 : 0; }

    @Override protected List<AxisAlignedBB> processShape(BlockPos posInMultiblock, List<AxisAlignedBB> local) {
        if (!swungDoorCell()) { return local; }
        List<AxisAlignedBB> swung = new ArrayList<>(local.size());
        for (int i = 0; i < local.size(); i++) { swung.add(i == 0 ? local.get(i) : swingOpen(local.get(i))); }
        return swung;
    }

    @Override protected boolean useDoor(EntityPlayer player, EnumHand hand, ItemStack heldItem, EnumFacing side) {
        TileEntityCokeOvenMaster m = master();
        return m != null && handleDoor(m, player, hand, heldItem, side, posInMultiblock(), getPos());
    }

    private static AxisAlignedBB swingOpen(AxisAlignedBB box) {
        return new AxisAlignedBB(1.0D - box.maxZ, box.minY, 1.0D + box.minX, 1.0D - box.minZ, box.maxY, 1.0D + box.maxX);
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
