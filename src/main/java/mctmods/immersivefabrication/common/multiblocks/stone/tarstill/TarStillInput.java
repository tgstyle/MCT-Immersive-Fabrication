package mctmods.immersivefabrication.common.multiblocks.stone.tarstill;

import mctmods.immersivefabrication.common.multiblocks.stone.StoneItemInput;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblocks;
import mctmods.immersivefabrication.common.multiblocks.stone.tarstill.logic.TarStillLogic;

import javax.annotation.Nonnull;
import net.minecraft.world.item.ItemStack;

public class TarStillInput extends StoneItemInput {
    private final TarStillLogic.State state;

    public TarStillInput(TarStillLogic.State state) {
        super(state::markChanged);
        this.state = state;
    }

    @Override public int getSlots() { return 1; }

    @Override @Nonnull public ItemStack getStackInSlot(int slot) { return slot == 0 ? state.getInventory().get(TarStillRules.FUEL_SLOT) : ItemStack.EMPTY; }

    @Override @Nonnull public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
        if (slot != 0 || stack.isEmpty() || !StoneMultiblocks.isFuel(stack)) { return stack; }
        ItemStack remaining = insertStacked(state.getInventory().subList(TarStillRules.FUEL_SLOT, TarStillRules.FUEL_SLOT + 1), 0, stack, simulate);
        if (remaining.getCount() < stack.getCount() && !simulate) { sync(); }
        return remaining;
    }
}
