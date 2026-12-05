package mctmods.immersivefabrication.common.multiblocks.stone.cokeoven.logic;

import mctmods.immersivefabrication.common.gui.IFabGuiIds;
import mctmods.immersivefabrication.common.multiblocks.stone.cokeoven.CokeOvenDoor;
import mctmods.immersivefabrication.common.multiblocks.stone.cokeoven.CokeOvenMultiblock;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.StoneSlaveBase;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;

public class TileEntityCokeOvenSlave extends StoneSlaveBase<TileEntityCokeOvenSlave, TileEntityCokeOvenMaster> {

    public TileEntityCokeOvenSlave() { super(CokeOvenMultiblock.instance); }

    @Override protected Class<TileEntityCokeOvenMaster> masterType() { return TileEntityCokeOvenMaster.class; }

    @Override protected String shapeName() { return "coke_oven"; }

    @Override protected int guiId() { return IFabGuiIds.COKE_OVEN; }

    @Override protected boolean guiCell() { return true; }

    @Override protected boolean useDoor(EntityPlayer player, EnumHand hand, ItemStack heldItem, EnumFacing side) {
        TileEntityCokeOvenMaster m = master();
        return m != null && CokeOvenDoor.use(m, player, hand, heldItem, side, posInMultiblock(), getPos());
    }
}
