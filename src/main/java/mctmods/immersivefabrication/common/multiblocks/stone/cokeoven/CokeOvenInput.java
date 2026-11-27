package mctmods.immersivefabrication.common.multiblocks.stone.cokeoven;

import mctmods.immersivefabrication.common.multiblocks.stone.StoneItemInput;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblocks;
import mctmods.immersivefabrication.common.multiblocks.stone.cokeoven.logic.TileEntityCokeOvenMaster;

import net.minecraft.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;

import javax.annotation.Nonnull;

public class CokeOvenInput extends StoneItemInput {
    private final TileEntityCokeOvenMaster oven;

    public CokeOvenInput(TileEntityCokeOvenMaster oven) {
        super(oven);
        this.oven = oven;
    }

    @Override public int getSlots() { return 3; }

    @Override @Nonnull public ItemStack getStackInSlot(int slot) {
        if (slot >= 0 && slot < 3) { return oven.getInventory().get(slot); }
        return ItemStack.EMPTY;
    }

    @Override @Nonnull public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) { return stack; }
        if (CokeOvenStacks.isCoalBlock(stack)) { return insertChamber(stack, simulate); }
        if (!StoneMultiblocks.isFuel(stack)) { return stack; }
        return insertFuel(stack, simulate);
    }

    private ItemStack insertChamber(ItemStack stack, boolean simulate) {
        if (!oven.getChamber().isEmpty()) { return stack; }
        if (!simulate) {
            oven.setChamber(ItemHandlerHelper.copyStackWithSize(stack, 1));
            sync(0);
        }
        return stack.getCount() > 1 ? ItemHandlerHelper.copyStackWithSize(stack, stack.getCount() - 1) : ItemStack.EMPTY;
    }

    private ItemStack insertFuel(ItemStack stack, boolean simulate) {
        int first = oven.getFuelNext() == 0 ? 0 : 1;
        ItemStack remaining = insertStacked(oven.getInventory().subList(1, 3), first, stack, simulate);
        if (remaining.getCount() < stack.getCount() && !simulate) {
            oven.setFuelNext(1 - first);
            sync(1);
        }
        return remaining;
    }
}
