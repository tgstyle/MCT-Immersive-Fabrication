package mctmods.immersivefabrication.common.recipes;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.multiblocks.stone.ReverberatoryMode;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblocks;
import mctmods.immersivefabrication.core.integration.immersiveengineering.ReverberatoryIERecipes;
import mctmods.immersivefabrication.core.registration.IFabItems;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.tags.ITagManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

public final class ReverberatoryRecipes {
    public static final String IE_MOD_ID = "immersiveengineering";
    public static final TagKey<Item> FUEL = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "reverberatory_fuel"));
    private static final String ORES = "ores/";
    private static final String RAW = "raw_materials/";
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

    public static Match find(Level level, ReverberatoryMode mode, ItemStack a, ItemStack b) {
        List<ReverberatoryRecipe> list = rows(level);
        Match match = null;
        if (mode != ReverberatoryMode.FURNACE) { match = findAlloy(list, a, b); }
        if (match == null && mode != ReverberatoryMode.ALLOY) { match = findSingle(list, mode, a, b); }
        return match;
    }

    public static boolean isInput(Level level, ItemStack stack) {
        for (ReverberatoryRecipe recipe : rows(level)) {
            if (recipe.matchesInput(stack)) { return true; }
        }
        return false;
    }

    public static boolean accepts(Level level, ReverberatoryMode mode, ItemStack stack, ItemStack a, ItemStack b) {
        for (ReverberatoryRecipe recipe : rows(level)) {
            if (!recipe.matchesInput(stack)) { continue; }
            if (recipe.isAlloy() ? mode != ReverberatoryMode.FURNACE && pairs(recipe, stack, a, b) : recipe.isFurnaceOnly() ? mode == ReverberatoryMode.FURNACE : mode != ReverberatoryMode.ALLOY) { return true; }
        }
        return false;
    }

    private static boolean pairs(ReverberatoryRecipe recipe, ItemStack stack, ItemStack a, ItemStack b) { return a.isEmpty() && b.isEmpty() || fits(recipe, stack, a) || fits(recipe, stack, b); }

    private static boolean fits(ReverberatoryRecipe recipe, ItemStack stack, ItemStack held) { return !held.isEmpty() && (ItemHandlerHelper.canItemStacksStack(stack, held) || recipe.matchesA(stack) && recipe.matchesB(held) || recipe.matchesB(stack) && recipe.matchesA(held)); }

    public static List<ReverberatoryRecipe> all(Level level) { return Collections.unmodifiableList(rows(level)); }

    public static ItemStack blockOf(Level level, ItemStack ingot) {
        for (TagKey<Item> tag : ingot.getTags().toList()) {
            String metal = metalOf(tag, INGOTS);
            if (metal != null) { return preferred(level, forge(BLOCKS + metal)); }
        }
        return ItemStack.EMPTY;
    }

    public static TagKey<Item> forge(String path) { return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", path)); }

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

    private static synchronized List<ReverberatoryRecipe> rows(Level level) {
        RecipeManager manager = level.getRecipeManager();
        if (rows == null || builtFor != manager) {
            List<ReverberatoryRecipe> list = ModList.get().isLoaded(IE_MOD_ID) ? ReverberatoryIERecipes.build(level) : buildOwn(level);
            list.addAll(ReverberatoryFurnaceRecipes.build(level, list));
            rows = list;
            builtFor = manager;
        }
        return rows;
    }

    private static List<ReverberatoryRecipe> buildOwn(Level level) {
        List<ReverberatoryRecipe> list = new ArrayList<>();
        ItemStack slag = new ItemStack(IFabItems.ENTRIES.get("slag").get());
        for (TagKey<Item> tag : tags().getTagNames().toList()) {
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
        ItemStack ingot = preferred(level, forge(INGOTS + metal));
        if (!ingot.isEmpty()) { list.add(ReverberatoryRecipe.single(matcher(tag), ingot, slag, blockOf(level, ingot))); }
    }

    private static void addAlloy(Level level, List<ReverberatoryRecipe> list, String result, String metalA, String metalB) {
        ItemStack ingot = preferred(level, forge(INGOTS + result));
        if (ingot.isEmpty()) { return; }
        ItemStack block = blockOf(level, ingot);
        ingot.setCount(ALLOY_OUTPUT);
        list.add(ReverberatoryRecipe.alloy(metalMatcher(metalA), metalMatcher(metalB), ingot, block));
    }

    private static void addSteel(Level level, List<ReverberatoryRecipe> list) {
        ItemStack ingot = preferred(level, forge(INGOTS + "steel"));
        if (!ingot.isEmpty()) { list.add(ReverberatoryRecipe.alloy(metalMatcher("iron"), matcher(forge(DUSTS + "coal_coke")), ingot, blockOf(level, ingot))); }
    }

    private static String metalOf(TagKey<Item> tag, String prefix) {
        String path = tag.location().getPath();
        if (!tag.location().getNamespace().equals("forge") || !path.startsWith(prefix) || path.length() == prefix.length()) { return null; }
        String metal = path.substring(prefix.length());
        return metal.indexOf('/') < 0 ? metal : null;
    }

    static ITagManager<Item> tags() { return Objects.requireNonNull(ForgeRegistries.ITEMS.tags()); }

    private static Predicate<ItemStack> matcher(TagKey<Item> tag) { return stack -> stack.is(tag); }

    private static Predicate<ItemStack> metalMatcher(String metal) { return matcher(forge(INGOTS + metal)).or(matcher(forge(DUSTS + metal))); }

    static ItemStack preferred(Level level, TagKey<Item> tag) { return ModList.get().isLoaded(IE_MOD_ID) ? ReverberatoryIERecipes.preferred(level, tag) : ownPreferred(tag); }

    private static ItemStack ownPreferred(TagKey<Item> tag) {
        Item chosen = null;
        for (Item item : tags().getTag(tag)) {
            if (chosen == null) { chosen = item; }
            if (ImmersiveFabrication.MODID.equals(ForgeRegistries.ITEMS.getResourceKey(item).map(key -> key.location().getNamespace()).orElse(""))) {
                chosen = item;
                break;
            }
        }
        return chosen == null ? ItemStack.EMPTY : new ItemStack(chosen);
    }
}
