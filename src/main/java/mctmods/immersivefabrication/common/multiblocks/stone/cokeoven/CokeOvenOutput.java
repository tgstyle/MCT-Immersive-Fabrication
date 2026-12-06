package mctmods.immersivefabrication.common.multiblocks.stone.cokeoven;

import mctmods.immersivefabrication.common.multiblocks.stone.cokeoven.logic.TileEntityCokeOvenMaster;

import com.immersiveconvergence.api.multiblock.PoICache;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

public final class CokeOvenOutput {
    private CokeOvenOutput() {}

    public static boolean pushCoke(World world, TileEntityCokeOvenMaster master) {
        if (!CokeOvenStacks.isCokeBlock(master.getChamber())) { return false; }
        PoICache port = master.poi("item_output0");
        int portIndex = master.toFlatIndex(port.position);
        if (tryInsert(world, master, master.poiFrontPos(port))) { return true; }
        CokeOvenMultiblock layout = CokeOvenMultiblock.instance;
        int bottomCells = layout.length * layout.width;
        for (int i = 0; i < bottomCells; i++) {
            if (i != portIndex && tryInsert(world, master, master.getBlockPosForPos(i).down())) { return true; }
        }
        return false;
    }

    private static boolean tryInsert(World world, TileEntityCokeOvenMaster master, BlockPos target) {
        TileEntity tile = world.getTileEntity(target);
        if (tile == null || !tile.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, EnumFacing.UP)) { return false; }
        IItemHandler handler = tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, EnumFacing.UP);
        if (handler == null || !ItemHandlerHelper.insertItemStacked(handler, ItemHandlerHelper.copyStackWithSize(master.getChamber(), 1), false).isEmpty()) { return false; }
        master.setChamber(ItemStack.EMPTY);
        return true;
    }
}
