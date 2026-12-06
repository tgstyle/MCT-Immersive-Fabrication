package mctmods.immersivefabrication.common.multiblocks.stone.cokeoven.logic;

import mctmods.immersivefabrication.common.gui.IFabGuiIds;
import mctmods.immersivefabrication.common.multiblocks.stone.cokeoven.CokeOvenDoor;
import mctmods.immersivefabrication.common.multiblocks.stone.cokeoven.CokeOvenMultiblock;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.StoneSlaveBase;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

public class TileEntityCokeOvenSlave extends StoneSlaveBase<TileEntityCokeOvenSlave, TileEntityCokeOvenMaster> {

    public TileEntityCokeOvenSlave() { super(CokeOvenMultiblock.instance); }

    @Override protected Class<TileEntityCokeOvenMaster> masterType() { return TileEntityCokeOvenMaster.class; }

    @Override protected String shapeName() { return "coke_oven"; }

    @Override protected int guiId() { return IFabGuiIds.COKE_OVEN; }

    @Override protected boolean guiCell() { return true; }

    private boolean swungDoorCell() {
        if (!formed || !CokeOvenDoor.DOOR_CELL.equals(posInMultiblock())) { return false; }
        TileEntityCokeOvenMaster m = master();
        return m != null && m.isDoorOpen();
    }

    @Override protected int shapeKey() { return swungDoorCell() ? 1 : 0; }

    @Override protected List<AxisAlignedBB> processShape(BlockPos posInMultiblock, List<AxisAlignedBB> local) {
        if (!swungDoorCell()) { return local; }
        List<AxisAlignedBB> swung = new ArrayList<>(local.size());
        for (int i = 0; i < local.size(); i++) { swung.add(i == 0 ? local.get(i) : CokeOvenDoor.swingOpen(local.get(i))); }
        return swung;
    }

    @Override protected boolean useDoor(EntityPlayer player, EnumHand hand, ItemStack heldItem, EnumFacing side) {
        TileEntityCokeOvenMaster m = master();
        return m != null && CokeOvenDoor.use(m, player, hand, heldItem, side, posInMultiblock(), getPos());
    }
}
