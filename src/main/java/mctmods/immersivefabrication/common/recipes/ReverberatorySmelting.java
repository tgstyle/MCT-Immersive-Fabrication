package mctmods.immersivefabrication.common.recipes;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.util.IFabItemNames;
import mctmods.immersivefabrication.common.util.OreStacks;
import mctmods.immersivefabrication.core.IFabCommonConfig;
import mctmods.immersivefabrication.core.registration.IFabItems;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public final class ReverberatorySmelting {
    private static final String ORE_PREFIX = "ore:";
    private static final String ORE = "ore";
    private static final String INGOT = "ingot";
    private static final String SLAG = "slag";

    private ReverberatorySmelting() {}

    public static List<ReverberatoryRecipe> build(List<ReverberatoryRecipe> existing) {
        List<String> unknown = new ArrayList<>();
        List<Predicate<ItemStack>> allow = parse(IFabCommonConfig.reverberatory.furnace_allow, unknown);
        List<Predicate<ItemStack>> deny = parse(IFabCommonConfig.reverberatory.furnace_deny, unknown);
        if (!unknown.isEmpty()) { ImmersiveFabrication.LOGGER.warn("Reverberatory Furnace: skipped unknown furnace_allow or furnace_deny entries {}", unknown); }
        ItemStack slag = slag();
        List<ReverberatoryRecipe> rows = new ArrayList<>();
        for (Map.Entry<ItemStack, ItemStack> entry : FurnaceRecipes.instance().getSmeltingList().entrySet()) {
            ItemStack key = entry.getKey();
            ItemStack output = entry.getValue();
            if (key.isEmpty() || output.isEmpty()) { continue; }
            List<ItemStack> examples = examples(key);
            if (!passes(examples, output, allow, deny) || covered(existing, examples)) { continue; }
            boolean ingot = hasOreName(output, INGOT) && isOreInput(examples);
            rows.add(ReverberatoryRecipe.smelting(stack -> OreDictionary.itemMatches(key, stack, false), OreStacks.ofAll(examples), output, ingot ? slag : ItemStack.EMPTY));
        }
        return rows;
    }

    private static boolean passes(List<ItemStack> examples, ItemStack output, List<Predicate<ItemStack>> allow, List<Predicate<ItemStack>> deny) {
        return matchesAny(allow, examples, output) && !matchesAny(deny, examples, output);
    }

    private static boolean matchesAny(List<Predicate<ItemStack>> entries, List<ItemStack> examples, ItemStack output) {
        for (Predicate<ItemStack> entry : entries) {
            if (entry.test(output)) { return true; }
            for (ItemStack example : examples) {
                if (entry.test(example)) { return true; }
            }
        }
        return false;
    }

    private static boolean covered(List<ReverberatoryRecipe> existing, List<ItemStack> examples) {
        for (ItemStack example : examples) {
            boolean found = false;
            for (ReverberatoryRecipe row : existing) {
                if (!row.isAlloy() && row.matchesA(example)) {
                    found = true;
                    break;
                }
            }
            if (!found) { return false; }
        }
        return true;
    }

    private static List<ItemStack> examples(ItemStack key) {
        List<ItemStack> list = new ArrayList<>();
        if (key.getMetadata() == OreDictionary.WILDCARD_VALUE) {
            NonNullList<ItemStack> subs = NonNullList.create();
            key.getItem().getSubItems(CreativeTabs.SEARCH, subs);
            for (ItemStack sub : subs) {
                if (!sub.isEmpty()) { list.add(single(sub)); }
            }
            if (list.isEmpty()) { list.add(new ItemStack(key.getItem(), 1, 0)); }
        } else {
            list.add(single(key));
        }
        return list;
    }

    private static ItemStack single(ItemStack stack) {
        ItemStack copy = stack.copy();
        copy.setCount(1);
        return copy;
    }

    private static boolean isOreInput(List<ItemStack> stacks) {
        for (ItemStack stack : stacks) {
            if (hasOreName(stack, ORE)) { return true; }
        }
        return false;
    }

    private static boolean hasOreName(ItemStack stack, String prefix) {
        for (int id : OreDictionary.getOreIDs(stack)) {
            if (OreDictionary.getOreName(id).startsWith(prefix)) { return true; }
        }
        return false;
    }

    private static ItemStack slag() {
        if (Loader.isModLoaded(ReverberatoryRecipes.IE_MOD_ID)) {
            ItemStack preferred = ReverberatoryRecipes.preferredOre(SLAG);
            if (!preferred.isEmpty()) { return preferred; }
        }
        return new ItemStack(IFabItems.material, 1, Arrays.asList(IFabItemNames.MATERIALS).indexOf(SLAG));
    }

    private static List<Predicate<ItemStack>> parse(String[] entries, List<String> unknown) {
        List<Predicate<ItemStack>> list = new ArrayList<>();
        for (String entry : entries) {
            Predicate<ItemStack> matcher = parseEntry(entry == null ? "" : entry.trim());
            if (matcher == null) { unknown.add(entry); }
            else { list.add(matcher); }
        }
        return list;
    }

    private static Predicate<ItemStack> parseEntry(String entry) {
        if (entry.startsWith(ORE_PREFIX)) { return oreEntry(entry.substring(ORE_PREFIX.length())); }
        String[] parts = entry.split(":");
        if (parts.length < 2 || parts.length > 3) { return null; }
        ResourceLocation id = new ResourceLocation(parts[0], parts[1]);
        Item item = Item.REGISTRY.getObject(id);
        if (item == null) { return null; }
        if (parts.length == 2) { return stack -> stack.getItem() == item; }
        try {
            int meta = Integer.parseInt(parts[2]);
            return stack -> stack.getItem() == item && stack.getMetadata() == meta;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Predicate<ItemStack> oreEntry(String name) {
        if (name.isEmpty()) { return null; }
        boolean glob = name.endsWith("*");
        String base = glob ? name.substring(0, name.length() - 1) : name;
        if (base.contains("*")) { return null; }
        if (glob) { return stack -> hasOreName(stack, base); }
        if (!OreDictionary.doesOreNameExist(base)) { return null; }
        return stack -> {
            for (int id : OreDictionary.getOreIDs(stack)) {
                if (OreDictionary.getOreName(id).equals(base)) { return true; }
            }
            return false;
        };
    }
}
