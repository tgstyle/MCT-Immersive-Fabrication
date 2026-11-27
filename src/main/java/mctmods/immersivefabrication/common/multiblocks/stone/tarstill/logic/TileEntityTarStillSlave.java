package mctmods.immersivefabrication.common.multiblocks.stone.tarstill.logic;

import mctmods.immersivefabrication.common.gui.IFabGuiIds;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.StoneSlaveBase;
import mctmods.immersivefabrication.common.multiblocks.stone.tarstill.TarStillMultiblock;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;

public class TileEntityTarStillSlave extends StoneSlaveBase<TileEntityTarStillSlave, TileEntityTarStillMaster> {

    public TileEntityTarStillSlave() { super(TarStillMultiblock.instance); }

    @Override protected Class<TileEntityTarStillMaster> masterType() { return TileEntityTarStillMaster.class; }

    @Override protected String shapeName() { return "tar_still"; }

    @Override protected int guiId() { return IFabGuiIds.TAR_STILL; }

    @Override protected boolean guiCell() { return !isDummy(); }

    @Override protected boolean useDoor(EntityPlayer player, EnumHand hand, ItemStack heldItem, EnumFacing side) { return false; }
}
