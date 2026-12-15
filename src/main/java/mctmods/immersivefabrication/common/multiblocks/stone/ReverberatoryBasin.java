package mctmods.immersivefabrication.common.multiblocks.stone;

import mctmods.immersivefabrication.common.multiblocks.stone.logic.TileEntityReverberatoryFurnaceMaster;

import net.minecraft.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;

import javax.annotation.Nonnull;

public final class ReverberatoryBasin extends StoneItemInput {
    private final TileEntityReverberatoryFurnaceMaster furnace;
    private final int[] slots;

    public ReverberatoryBasin(TileEntityReverberatoryFurnaceMaster furnace, int... slots) {
        super(furnace);
        this.furnace = furnace;
        this.slots = slots;
    }

    @Override public int getSlots() { return slots.length; }

    @Override @Nonnull public ItemStack getStackInSlot(int index) { return index >= 0 && index < slots.length ? furnace.getInventory().get(slots[index]) : ItemStack.EMPTY; }

    @Override @Nonnull public ItemStack insertItem(int index, @Nonnull ItemStack stack, boolean simulate) { return stack; }

    @Override @Nonnull public ItemStack extractItem(int index, int amount, boolean simulate) {
        ItemStack held = getStackInSlot(index);
        if (amount <= 0 || held.isEmpty()) { return ItemStack.EMPTY; }
        ItemStack taken = ItemHandlerHelper.copyStackWithSize(held, Math.min(amount, held.getCount()));
        if (!simulate) {
            held.shrink(taken.getCount());
            if (held.isEmpty()) { furnace.getInventory().set(slots[index], ItemStack.EMPTY); }
            sync(slots[index]);
            furnace.markDirty();
        }
        return taken;
    }
}
