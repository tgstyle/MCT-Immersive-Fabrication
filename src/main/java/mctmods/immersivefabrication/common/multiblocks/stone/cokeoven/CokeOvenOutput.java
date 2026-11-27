package mctmods.immersivefabrication.common.multiblocks.stone.cokeoven;

import mctmods.immersivefabrication.common.multiblocks.stone.cokeoven.logic.CokeOvenLogic;

import com.immersiveconvergence.api.multiblock.blocks.env.IMultiblockLevel;
import com.immersiveconvergence.api.multiblock.blocks.util.CapabilityPosition;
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
        IItemHandler handler = level.getRawLevel().getCapability(Capabilities.ItemHandler.BLOCK, level.toAbsolute(port.posInMultiblock()).relative(facing), facing.getOpposite());
        if (handler == null || !ItemHandlerHelper.insertItemStacked(handler, state.getChamber().copyWithCount(1), false).isEmpty()) { return false; }
        state.setChamber(ItemStack.EMPTY);
        return true;
    }
}
