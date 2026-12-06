package mctmods.immersivefabrication.common.multiblocks.stone.cokeoven;

import mctmods.immersivefabrication.common.multiblocks.stone.cokeoven.logic.TileEntityCokeOvenMaster;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.items.ItemHandlerHelper;

public final class CokeOvenDoor {
    public static final BlockPos DOOR_CELL = new BlockPos(1, 1, 0);

    private CokeOvenDoor() {}

    public static AxisAlignedBB swingOpen(AxisAlignedBB box) {
        return new AxisAlignedBB(1.0D - box.maxZ, box.minY, 1.0D + box.minX, 1.0D - box.minZ, box.maxY, 1.0D + box.maxX);
    }

    public static boolean use(TileEntityCokeOvenMaster master, EntityPlayer player, EnumHand hand, ItemStack held, EnumFacing side, BlockPos cell, BlockPos pos) {
        EnumFacing front = master.getFacing().getOpposite();
        boolean inside = master.isDoorOpen() && side == front && pos.equals(master.getPos().offset(master.getFacing().rotateYCCW()));
        if (!DOOR_CELL.equals(cell) && !inside) { return false; }
        if (master.getWorld().isRemote) { return true; }
        long now = master.getWorld().getTotalWorldTime();
        ItemStack chamber = master.getChamber();
        if (!master.isDoorOpen()) {
            if (master.getCooking().progress() > 0 && CokeOvenStacks.isCoalBlock(chamber)) {
                master.setChamber(ItemStack.EMPTY);
                master.getCooking().lose();
                master.setFire(CokeOvenRules.FIRE_TICKS);
            }
            master.setDoor(true, now);
        }
        else if (CokeOvenStacks.isCokeBlock(chamber)) {
            ItemHandlerHelper.giveItemToPlayer(player, chamber, hand == EnumHand.MAIN_HAND ? player.inventory.currentItem : -1);
            master.setChamber(ItemStack.EMPTY);
        }
        else {
            if (chamber.isEmpty() && CokeOvenStacks.isCoalBlock(held)) {
                master.setChamber(ItemHandlerHelper.copyStackWithSize(held, 1));
                if (!player.capabilities.isCreativeMode) { held.shrink(1); }
            }
            master.setDoor(false, now);
        }
        master.sync();
        return true;
    }
}
