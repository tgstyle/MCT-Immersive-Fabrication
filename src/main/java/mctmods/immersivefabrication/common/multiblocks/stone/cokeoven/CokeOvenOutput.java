package mctmods.immersivefabrication.common.multiblocks.stone.cokeoven;

import mctmods.immersivefabrication.common.multiblocks.stone.cokeoven.logic.CokeOvenLogic;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

public final class CokeOvenOutput {
    private CokeOvenOutput() {}

    public static boolean pushCoke(CokeOvenLogic.State state) {
        if (!CokeOvenStacks.isCokeBlock(state.getChamber())) { return false; }
        IItemHandler handler = state.getCokeTarget().getNullable();
        if (handler == null || !ItemHandlerHelper.insertItemStacked(handler, ItemHandlerHelper.copyStackWithSize(state.getChamber(), 1), false).isEmpty()) { return false; }
        state.setChamber(ItemStack.EMPTY);
        return true;
    }
}
