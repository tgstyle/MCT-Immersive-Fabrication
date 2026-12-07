package mctmods.immersivefabrication.common.items;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import javax.annotation.Nonnull;

public abstract class CraftingToolItem extends Item {
    protected CraftingToolItem(Properties properties) { super(properties.setNoRepair()); }

    @Override public boolean hasCraftingRemainingItem(@Nonnull ItemStack stack) { return true; }

    @Override @Nonnull public ItemStack getCraftingRemainingItem(@Nonnull ItemStack stack) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        int wear = server == null ? 1 : EnchantmentHelper.processDurabilityChange(server.overworld(), stack, 1);
        int damage = stack.getDamageValue() + wear;
        if (damage >= stack.getMaxDamage()) { return ItemStack.EMPTY; }
        ItemStack worn = stack.copyWithCount(1);
        worn.setDamageValue(damage);
        return worn;
    }
}
