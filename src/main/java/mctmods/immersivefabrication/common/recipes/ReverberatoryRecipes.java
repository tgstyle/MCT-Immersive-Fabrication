package mctmods.immersivefabrication.common.recipes;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.multiblocks.stone.types.ReverberatoryFurnaceType;
import mctmods.immersivefabrication.common.util.StoneMultiblocks;

import com.immersiveconvergence.api.ICIntegration;
import com.immersiveconvergence.api.ICMods;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.CompoundIngredient;

public final class ReverberatoryRecipes {
    public static final String IE_MOD_ID = "immersiveengineering";
    public static final TagKey<Item> FUEL = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "reverberatory_fuel"));
    static final String ORES = "ores/";
    static final String RAW = "raw_materials/";
    private static final String DUSTS = "dusts/";
    private static final String INGOTS = "ingots/";
    private static final String BLOCKS = "storage_blocks/";
    private static final int ALLOY_OUTPUT = 2;
    private static RecipeManager builtFor;
    private static List<ReverberatoryRecipe> rows;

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

    public static boolean isFuel(ItemStack stack) { return stack.is(FUEL) && StoneMultiblocks.burnTime(stack) > 0; }

    public static Match find(Level level, ReverberatoryFurnaceType mode, ItemStack a, ItemStack b) {
        List<ReverberatoryRecipe> list = rows(level);
        Match match = null;
        if (mode != ReverberatoryFurnaceType.FURNACE) { match = findAlloy(list, a, b); }
        if (match == null && mode != ReverberatoryFurnaceType.ALLOY) { match = findSingle(list, mode, a, b); }
        return match;
    }

    public static boolean isInput(Level level, ItemStack stack) {
        for (ReverberatoryRecipe recipe : rows(level)) {
            if (recipe.matchesInput(stack)) { return true; }
        }
        return false;
    }

    public static boolean accepts(Level level, ReverberatoryFurnaceType mode, ItemStack stack, ItemStack a, ItemStack b) {
        for (ReverberatoryRecipe recipe : rows(level)) {
            if (!recipe.matchesInput(stack)) { continue; }
            if (recipe.isAlloy() ? mode != ReverberatoryFurnaceType.FURNACE && pairs(recipe, stack, a, b) : recipe.furnaceOnly() ? mode == ReverberatoryFurnaceType.FURNACE : mode != ReverberatoryFurnaceType.ALLOY) { return true; }
        }
        return false;
    }

    private static boolean pairs(ReverberatoryRecipe recipe, ItemStack stack, ItemStack a, ItemStack b) { return a.isEmpty() && b.isEmpty() || fits(recipe, stack, a) || fits(recipe, stack, b); }

    private static boolean fits(ReverberatoryRecipe recipe, ItemStack stack, ItemStack held) { return !held.isEmpty() && (ItemStack.isSameItemSameComponents(stack, held) || recipe.matchesA(stack) && recipe.matchesB(held) || recipe.matchesB(stack) && recipe.matchesA(held)); }

    public static List<ReverberatoryRecipe> all(Level level) { return Collections.unmodifiableList(rows(level)); }

    public static ItemStack blockOf(Level level, ItemStack ingot) {
        for (TagKey<Item> tag : ingot.getTags().toList()) {
            String metal = metalOf(tag, INGOTS);
            if (metal != null) { return preferred(level, common(BLOCKS + metal)); }
        }
        return ItemStack.EMPTY;
    }

    public static TagKey<Item> common(String path) { return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", path)); }

    private static Match findAlloy(List<ReverberatoryRecipe> list, ItemStack a, ItemStack b) {
        for (ReverberatoryRecipe recipe : list) {
            if (!recipe.isAlloy()) { continue; }
            if (recipe.matchesA(a) && recipe.matchesB(b)) { return new Match(recipe, 0, 1); }
            if (recipe.matchesA(b) && recipe.matchesB(a)) { return new Match(recipe, 1, 0); }
        }
        return null;
    }

    private static Match findSingle(List<ReverberatoryRecipe> list, ReverberatoryFurnaceType mode, ItemStack a, ItemStack b) {
        for (ReverberatoryRecipe recipe : list) {
            if (recipe.isAlloy() || recipe.furnaceOnly() && mode != ReverberatoryFurnaceType.FURNACE) { continue; }
            if (recipe.matchesA(a)) { return new Match(recipe, 0, -1); }
            if (recipe.matchesA(b)) { return new Match(recipe, 1, -1); }
        }
        return null;
    }

    private static synchronized List<ReverberatoryRecipe> rows(Level level) {
        RecipeManager manager = level.getRecipeManager();
        if (rows == null || builtFor != manager) {
            List<ReverberatoryRecipe> list = ICMods.immersiveEngineering() ? ReverberatoryIERecipes.build(level) : buildOwn(level);
            list.addAll(ReverberatorySmelting.build(level, list));
            rows = list;
            builtFor = manager;
        }
        return rows;
    }

    private static List<ReverberatoryRecipe> buildOwn(Level level) {
        List<ReverberatoryRecipe> list = new ArrayList<>();
        ItemStack slag = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "slag")));
        for (TagKey<Item> tag : BuiltInRegistries.ITEM.getTagNames().toList()) {
            addSingle(level, list, tag, ORES, slag);
            addSingle(level, list, tag, RAW, slag);
            addSingle(level, list, tag, DUSTS, ItemStack.EMPTY);
        }
        addAlloy(level, list, "constantan", "copper", "nickel");
        addAlloy(level, list, "electrum", "gold", "silver");
        addSteel(level, list);
        return list;
    }

    private static void addSingle(Level level, List<ReverberatoryRecipe> list, TagKey<Item> tag, String prefix, ItemStack slag) {
        String metal = metalOf(tag, prefix);
        if (metal == null) { return; }
        ItemStack ingot = preferred(level, common(INGOTS + metal));
        if (!ingot.isEmpty()) { list.add(ReverberatoryRecipe.single(matcher(tag), ingot, slag, blockOf(level, ingot))); }
    }

    private static void addAlloy(Level level, List<ReverberatoryRecipe> list, String result, String metalA, String metalB) {
        ItemStack ingot = preferred(level, common(INGOTS + result));
        if (ingot.isEmpty()) { return; }
        ItemStack block = blockOf(level, ingot);
        ingot.setCount(ALLOY_OUTPUT);
        list.add(ReverberatoryRecipe.alloy(metalMatcher(metalA), metalMatcher(metalB), ingot, block));
    }

    private static void addSteel(Level level, List<ReverberatoryRecipe> list) {
        ItemStack ingot = preferred(level, common(INGOTS + "steel"));
        if (!ingot.isEmpty()) { list.add(ReverberatoryRecipe.alloy(metalMatcher("iron"), matcher(common(DUSTS + "coal_coke")), ingot, blockOf(level, ingot))); }
    }

    private static String metalOf(TagKey<Item> tag, String prefix) {
        String path = tag.location().getPath();
        if (!tag.location().getNamespace().equals("c") || !path.startsWith(prefix) || path.length() == prefix.length()) { return null; }
        String metal = path.substring(prefix.length());
        return metal.indexOf('/') < 0 ? metal : null;
    }

    private static Ingredient matcher(TagKey<Item> tag) { return Ingredient.of(tag); }

    private static Ingredient metalMatcher(String metal) { return CompoundIngredient.of(matcher(common(INGOTS + metal)), matcher(common(DUSTS + metal))); }

    static ItemStack preferred(Level level, TagKey<Item> tag) {
        ItemStack stack = ICIntegration.preferredOre(level, tag);
        return stack.isEmpty() ? ownPreferred(tag) : stack;
    }

    private static ItemStack ownPreferred(TagKey<Item> tag) {
        Item chosen = null;
        for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(tag)) {
            Item item = holder.value();
            if (chosen == null) { chosen = item; }
            if (ImmersiveFabrication.MODID.equals(BuiltInRegistries.ITEM.getKey(item).getNamespace())) {
                chosen = item;
                break;
            }
        }
        return chosen == null ? ItemStack.EMPTY : new ItemStack(chosen);
    }
}
