package mctmods.immersivefabrication.common.util;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public final class StoneDoorUse {
    private StoneDoorUse() {}

    public static boolean heldRefused(IItemHandler input, Player player, ItemStack held) {
        ItemStack remaining = input.insertItem(0, held, false);
        int accepted = held.getCount() - remaining.getCount();
        if (accepted > 0 && !player.getAbilities().instabuild) { held.shrink(accepted); }
        return accepted <= 0;
    }

    public static void giveBack(Player player, InteractionHand hand, ItemStack stack) { ItemHandlerHelper.giveItemToPlayer(player, stack, hand == InteractionHand.MAIN_HAND ? player.getInventory().selected : -1); }
}
