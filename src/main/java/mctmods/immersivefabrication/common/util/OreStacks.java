package mctmods.immersivefabrication.common.util;

import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.List;

public final class OreStacks {
    private OreStacks() {}

    public static List<ItemStack> of(String... names) {
        List<ItemStack> list = new ArrayList<>();
        for (String name : names) {
            if (!OreDictionary.doesOreNameExist(name)) { continue; }
            for (ItemStack stack : OreDictionary.getOres(name)) { list.add(one(stack)); }
        }
        return list;
    }

    public static List<ItemStack> ofAll(List<ItemStack> stacks) {
        List<ItemStack> list = new ArrayList<>();
        for (ItemStack stack : stacks) {
            if (!stack.isEmpty()) { list.add(one(stack)); }
        }
        return list;
    }

    private static ItemStack one(ItemStack stack) {
        ItemStack copy = stack.copy();
        copy.setCount(1);
        return copy;
    }
}
