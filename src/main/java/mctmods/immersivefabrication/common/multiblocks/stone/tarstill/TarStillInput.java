package mctmods.immersivefabrication.common.multiblocks.stone.tarstill;

import mctmods.immersivefabrication.common.multiblocks.stone.StoneItemInput;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblocks;
import mctmods.immersivefabrication.common.multiblocks.stone.tarstill.logic.TileEntityTarStillMaster;

import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;

import javax.annotation.Nonnull;

public class TarStillInput extends StoneItemInput {
    private final TileEntityTarStillMaster still;

    public TarStillInput(TileEntityTarStillMaster still) {
        super(still);
        this.still = still;
    }

    @Override public int getSlots() { return 1; }

    @Override @Nonnull public ItemStack getStackInSlot(int slot) { return slot == 0 ? still.getInventory().get(TarStillRules.FUEL_SLOT) : ItemStack.EMPTY; }

    @Override @Nonnull public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
        if (slot != 0 || stack.isEmpty() || !StoneMultiblocks.isFuel(stack)) { return stack; }
        NonNullList<ItemStack> fuel = NonNullList.withSize(1, ItemStack.EMPTY);
        fuel.set(0, still.getInventory().get(TarStillRules.FUEL_SLOT));
        ItemStack remaining = insertStacked(fuel, 0, stack, simulate);
        if (remaining.getCount() < stack.getCount() && !simulate) {
            still.getInventory().set(TarStillRules.FUEL_SLOT, fuel.get(0));
            sync(TarStillRules.FUEL_SLOT);
        }
        return remaining;
    }
}
