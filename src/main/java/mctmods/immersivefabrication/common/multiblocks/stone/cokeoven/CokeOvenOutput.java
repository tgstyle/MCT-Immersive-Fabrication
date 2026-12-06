package mctmods.immersivefabrication.common.multiblocks.stone.cokeoven;

import mctmods.immersivefabrication.common.multiblocks.IFabShapes;
import mctmods.immersivefabrication.common.multiblocks.stone.cokeoven.logic.CokeOvenLogic;

import com.immersiveconvergence.api.multiblock.blocks.env.IMultiblockLevel;
import com.immersiveconvergence.api.multiblock.blocks.util.CapabilityPosition;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public final class CokeOvenOutput {
    private CokeOvenOutput() {}

    public static boolean pushCoke(IMultiblockLevel level, CokeOvenLogic.State state, CapabilityPosition port) {
        if (!CokeOvenStacks.isCokeBlock(state.getChamber())) { return false; }
        Direction facing = level.toAbsolute(port.side());
        if (facing == null) { return false; }
        if (tryInsert(level, state, level.toAbsolute(port.posInMultiblock()).relative(facing))) { return true; }
        var shape = IFabShapes.get("coke_oven");
        for (int z = 0; z < shape.length; z++) {
            for (int x = 0; x < shape.width; x++) {
                BlockPos cell = new BlockPos(x, 0, z);
                if (!cell.equals(port.posInMultiblock()) && tryInsert(level, state, level.toAbsolute(cell).below())) { return true; }
            }
        }
        return false;
    }

    private static boolean tryInsert(IMultiblockLevel level, CokeOvenLogic.State state, BlockPos target) {
        IItemHandler handler = level.getRawLevel().getCapability(Capabilities.ItemHandler.BLOCK, target, Direction.UP);
        if (handler == null || !ItemHandlerHelper.insertItemStacked(handler, state.getChamber().copyWithCount(1), false).isEmpty()) { return false; }
        state.setChamber(ItemStack.EMPTY);
        return true;
    }
}
