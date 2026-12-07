package mctmods.immersivefabrication.common.items;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nonnull;

public abstract class CraftingToolItem extends Item {
    protected CraftingToolItem(Properties properties) { super(properties.setNoRepair()); }

    @Override public boolean hasCraftingRemainingItem(@Nonnull ItemStack stack) { return true; }

    @Override @Nonnull public ItemStack getCraftingRemainingItem(@Nonnull ItemStack stack) {
        ItemStack worn = stack.copy();
        worn.setCount(1);
        if (worn.hurt(1, RandomSource.create(), null)) { return ItemStack.EMPTY; }
        return worn;
    }
}
