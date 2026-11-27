package mctmods.immersivefabrication.common.multiblocks.stone;

import com.immersiveconvergence.api.multiblock.TileEntityTemplateMultiblock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.List;
import javax.annotation.Nonnull;

public abstract class StoneItemInput implements IItemHandler {
    protected final TileEntityTemplateMultiblock<?, ?, ?> master;

    protected StoneItemInput(TileEntityTemplateMultiblock<?, ?, ?> master) { this.master = master; }

    protected ItemStack insertStacked(List<ItemStack> slots, int first, ItemStack stack, boolean simulate) {
        ItemStack remaining = stack.copy();
        int limit = stack.getMaxStackSize();
        for (int i = 0; i < slots.size(); i++) {
            int index = i == 0 ? first : i <= first ? i - 1 : i;
            ItemStack current = slots.get(index);
            int room;
            if (current.isEmpty()) { room = limit; }
            else if (ItemHandlerHelper.canItemStacksStack(current, remaining)) { room = limit - current.getCount(); }
            else { continue; }
            int amount = Math.min(remaining.getCount(), room);
            if (amount <= 0) { continue; }
            if (!simulate) {
                if (current.isEmpty()) { slots.set(index, ItemHandlerHelper.copyStackWithSize(stack, amount)); }
                else { current.grow(amount); }
            }
            remaining.shrink(amount);
            if (remaining.isEmpty()) { break; }
        }
        return remaining.isEmpty() ? ItemStack.EMPTY : remaining;
    }

    protected void sync(int slot) {
        master.doGraphicalUpdates(slot);
        master.requestClientSync();
    }

    @Override @Nonnull public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }

    @Override public int getSlotLimit(int slot) { return 64; }

    @Override public boolean isItemValid(int slot, @Nonnull ItemStack stack) { return insertItem(slot, stack, true).getCount() < stack.getCount(); }
}
