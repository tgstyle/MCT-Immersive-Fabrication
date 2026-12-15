package mctmods.immersivefabrication.common.multiblocks.stone;

import mctmods.immersivefabrication.common.multiblocks.stone.logic.ReverberatoryLogic;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;
import javax.annotation.Nonnull;

public final class ReverberatoryBasin extends StoneItemInput {
    private final ReverberatoryLogic.State state;
    private final int slot;

    public ReverberatoryBasin(Runnable changed, ReverberatoryLogic.State state, int slot) {
        super(changed);
        this.state = state;
        this.slot = slot;
    }

    @Override public int getSlots() { return 1; }

    @Override @Nonnull public ItemStack getStackInSlot(int index) { return index == 0 ? state.getInventory().get(slot) : ItemStack.EMPTY; }

    @Override @Nonnull public ItemStack insertItem(int index, @Nonnull ItemStack stack, boolean simulate) { return stack; }

    @Override @Nonnull public ItemStack extractItem(int index, int amount, boolean simulate) {
        ItemStack held = getStackInSlot(index);
        if (index != 0 || amount <= 0 || held.isEmpty()) { return ItemStack.EMPTY; }
        ItemStack taken = ItemHandlerHelper.copyStackWithSize(held, Math.min(amount, held.getCount()));
        if (!simulate) {
            held.shrink(taken.getCount());
            if (held.isEmpty()) { state.getInventory().set(slot, ItemStack.EMPTY); }
            sync();
        }
        return taken;
    }
}
