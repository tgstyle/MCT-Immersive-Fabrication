package mctmods.immersivefabrication.common.recipes;

import mctmods.immersivefabrication.common.multiblocks.stone.ReverberatoryMode;
import mctmods.immersivefabrication.common.util.IFabItemNames;
import mctmods.immersivefabrication.common.util.OreStacks;
import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.core.integration.immersiveengineering.ReverberatoryIERecipes;
import mctmods.immersivefabrication.core.registration.IFabItems;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.LoaderState;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

public final class ReverberatoryRecipes {
    public static final String IE_MOD_ID = "immersiveengineering";
    private static final String ORE = "ore";
    private static final String DUST = "dust";
    private static final String INGOT = "ingot";
    private static final String BLOCK = "block";
    private static final int ALLOY_OUTPUT = 2;
    private static List<ReverberatoryRecipe> rows;
    private static Function<String, ItemStack> preferred = ReverberatoryRecipes::ownPreferred;

    private ReverberatoryRecipes() {}

    public static final class Match {
        public final ReverberatoryRecipe recipe;
        public final int first;
        public final int second;

        private Match(ReverberatoryRecipe recipe, int first, int second) {
            this.recipe = recipe;
            this.first = first;
            this.second = second;
        }
    }

    public static Match find(ReverberatoryMode mode, ItemStack a, ItemStack b) {
        List<ReverberatoryRecipe> list = rows();
        Match match = null;
        if (mode != ReverberatoryMode.FURNACE) { match = findAlloy(list, a, b); }
        if (match == null && mode != ReverberatoryMode.ALLOY) { match = findSingle(list, mode, a, b); }
        return match;
    }

    public static boolean isInput(ItemStack stack) {
        for (ReverberatoryRecipe recipe : rows()) {
            if (recipe.matchesInput(stack)) { return true; }
        }
        return false;
    }

    public static boolean accepts(ReverberatoryMode mode, ItemStack stack, ItemStack a, ItemStack b) {
        for (ReverberatoryRecipe recipe : rows()) {
            if (!recipe.matchesInput(stack)) { continue; }
            if (recipe.isAlloy() ? mode != ReverberatoryMode.FURNACE && pairs(recipe, stack, a, b) : recipe.isFurnaceOnly() ? mode == ReverberatoryMode.FURNACE : mode != ReverberatoryMode.ALLOY) { return true; }
        }
        return false;
    }

    private static boolean pairs(ReverberatoryRecipe recipe, ItemStack stack, ItemStack a, ItemStack b) { return a.isEmpty() && b.isEmpty() || fits(recipe, stack, a) || fits(recipe, stack, b); }

    private static boolean fits(ReverberatoryRecipe recipe, ItemStack stack, ItemStack held) { return !held.isEmpty() && (ItemHandlerHelper.canItemStacksStack(stack, held) || recipe.matchesA(stack) && recipe.matchesB(held) || recipe.matchesB(stack) && recipe.matchesA(held)); }

    public static ItemStack blockOf(ItemStack ingot) {
        rows();
        for (int id : OreDictionary.getOreIDs(ingot)) {
            String name = OreDictionary.getOreName(id);
            if (name.startsWith(INGOT)) { return preferred.apply(BLOCK + name.substring(INGOT.length())); }
        }
        return ItemStack.EMPTY;
    }

    public static List<ReverberatoryRecipe> all() { return Collections.unmodifiableList(rows()); }

    private static Match findAlloy(List<ReverberatoryRecipe> list, ItemStack a, ItemStack b) {
        for (ReverberatoryRecipe recipe : list) {
            if (!recipe.isAlloy()) { continue; }
            if (recipe.matchesA(a) && recipe.matchesB(b)) { return new Match(recipe, 0, 1); }
            if (recipe.matchesA(b) && recipe.matchesB(a)) { return new Match(recipe, 1, 0); }
        }
        return null;
    }

    private static Match findSingle(List<ReverberatoryRecipe> list, ReverberatoryMode mode, ItemStack a, ItemStack b) {
        for (ReverberatoryRecipe recipe : list) {
            if (recipe.isAlloy() || recipe.isFurnaceOnly() && mode != ReverberatoryMode.FURNACE) { continue; }
            if (recipe.matchesA(a)) { return new Match(recipe, 0, -1); }
            if (recipe.matchesA(b)) { return new Match(recipe, 1, -1); }
        }
        return null;
    }

    private static synchronized List<ReverberatoryRecipe> rows() {
        if (rows != null) { return rows; }
        List<ReverberatoryRecipe> list;
        if (Loader.isModLoaded(IE_MOD_ID)) {
            preferred = ReverberatoryIERecipes::preferred;
            list = ReverberatoryIERecipes.build();
        } else {
            list = buildOwn();
        }
        list.addAll(ReverberatorySmelting.build(list));
        if (Loader.instance().hasReachedState(LoaderState.AVAILABLE)) { rows = list; }
        return list;
    }

    static ItemStack preferredOre(String oreName) { return preferred.apply(oreName); }

    private static List<ReverberatoryRecipe> buildOwn() {
        List<ReverberatoryRecipe> list = new ArrayList<>();
        ItemStack slag = new ItemStack(IFabItems.material, 1, Arrays.asList(IFabItemNames.MATERIALS).indexOf("slag"));
        for (String name : OreDictionary.getOreNames()) {
            addSingle(list, name, ORE, slag);
            addSingle(list, name, DUST, ItemStack.EMPTY);
        }
        addAlloy(list, "Constantan", "Copper", "Nickel");
        addAlloy(list, "Electrum", "Gold", "Silver");
        addSteel(list);
        return list;
    }

    private static void addSingle(List<ReverberatoryRecipe> list, String name, String form, ItemStack slag) {
        if (!isForm(name, form)) { return; }
        ItemStack ingot = ownPreferred(INGOT + name.substring(form.length()));
        if (!ingot.isEmpty()) { list.add(ReverberatoryRecipe.single(oreMatcher(name), OreStacks.of(name), ingot, slag)); }
    }

    private static void addAlloy(List<ReverberatoryRecipe> list, String result, String metalA, String metalB) {
        ItemStack ingot = ownPreferred(INGOT + result);
        if (ingot.isEmpty()) { return; }
        ingot.setCount(ALLOY_OUTPUT);
        list.add(ReverberatoryRecipe.alloy(metalMatcher(metalA), OreStacks.of(INGOT + metalA, DUST + metalA), metalMatcher(metalB), OreStacks.of(INGOT + metalB, DUST + metalB), ingot));
    }

    private static void addSteel(List<ReverberatoryRecipe> list) {
        ItemStack ingot = ownPreferred(INGOT + "Steel");
        if (!ingot.isEmpty()) { list.add(ReverberatoryRecipe.alloy(metalMatcher("Iron"), OreStacks.of(INGOT + "Iron", DUST + "Iron"), oreMatcher(DUST + "Coke"), OreStacks.of(DUST + "Coke"), ingot)); }
    }

    private static boolean isForm(String name, String prefix) { return name.length() > prefix.length() && name.startsWith(prefix) && Character.isUpperCase(name.charAt(prefix.length())); }

    private static Predicate<ItemStack> metalMatcher(String metal) { return oreMatcher(INGOT + metal).or(oreMatcher(DUST + metal)); }

    private static Predicate<ItemStack> oreMatcher(String name) { return stack -> OreDictionary.doesOreNameExist(name) && OreDictionary.containsMatch(false, OreDictionary.getOres(name), stack); }

    private static ItemStack ownPreferred(String oreName) {
        if (!OreDictionary.doesOreNameExist(oreName)) { return ItemStack.EMPTY; }
        List<ItemStack> ores = OreDictionary.getOres(oreName);
        ItemStack chosen = ores.isEmpty() ? ItemStack.EMPTY : ores.get(0);
        for (ItemStack ore : ores) {
            if (ore.getItem().getRegistryName() != null && ImmersiveFabrication.MODID.equals(ore.getItem().getRegistryName().getNamespace())) {
                chosen = ore;
                break;
            }
        }
        if (chosen.isEmpty()) { return ItemStack.EMPTY; }
        ItemStack result = chosen.copy();
        result.setCount(1);
        if (result.getMetadata() == OreDictionary.WILDCARD_VALUE) { result.setItemDamage(0); }
        return result;
    }
}
