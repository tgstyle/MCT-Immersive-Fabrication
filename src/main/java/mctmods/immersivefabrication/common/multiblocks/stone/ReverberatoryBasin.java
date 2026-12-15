package mctmods.immersivefabrication.common.multiblocks.stone;

import mctmods.immersivefabrication.common.multiblocks.stone.logic.ReverberatoryLogic;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;
import javax.annotation.Nonnull;

public final class ReverberatoryBasin extends StoneItemInput {
    private final ReverberatoryLogic.State state;
    private final int[] slots;

    public ReverberatoryBasin(Runnable changed, ReverberatoryLogic.State state, int... slots) {
        super(changed);
        this.state = state;
        this.slots = slots;
    }

    @Override public int getSlots() { return slots.length; }

    @Override @Nonnull public ItemStack getStackInSlot(int index) { return index >= 0 && index < slots.length ? state.getInventory().get(slots[index]) : ItemStack.EMPTY; }

    @Override @Nonnull public ItemStack insertItem(int index, @Nonnull ItemStack stack, boolean simulate) { return stack; }

    @Override @Nonnull public ItemStack extractItem(int index, int amount, boolean simulate) {
        ItemStack held = getStackInSlot(index);
        if (amount <= 0 || held.isEmpty()) { return ItemStack.EMPTY; }
        ItemStack taken = ItemHandlerHelper.copyStackWithSize(held, Math.min(amount, held.getCount()));
        if (!simulate) {
            held.shrink(taken.getCount());
            if (held.isEmpty()) { state.getInventory().set(slots[index], ItemStack.EMPTY); }
            sync();
        }
        return taken;
    }
}
