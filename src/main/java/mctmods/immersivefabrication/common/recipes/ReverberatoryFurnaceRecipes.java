package mctmods.immersivefabrication.common.recipes;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.core.IFabCommonConfig;
import mctmods.immersivefabrication.core.registration.IFabItems;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class ReverberatoryFurnaceRecipes {
    private static final String ORES = "ores/";
    private static final String RAW = "raw_materials/";
    private static final String SLAG = "slag";
    private static final String INGOTS = "ingots";

    private ReverberatoryFurnaceRecipes() {}

    public static List<ReverberatoryRecipe> build(Level level, List<ReverberatoryRecipe> existing) {
        List<String> unknown = new ArrayList<>();
        List<Predicate<ItemStack>> allow = parse(IFabCommonConfig.REVERBERATORY_FURNACE_ALLOW.get(), unknown);
        List<Predicate<ItemStack>> deny = parse(IFabCommonConfig.REVERBERATORY_FURNACE_DENY.get(), unknown);
        if (!unknown.isEmpty()) { ImmersiveFabrication.LOGGER.warn("Reverberatory Furnace: skipped unknown furnace_allow or furnace_deny entries {}", unknown); }
        ItemStack slag = slag(level);
        List<ReverberatoryRecipe> rows = new ArrayList<>();
        for (Recipe<?> recipe : level.getRecipeManager().getAllRecipesFor(RecipeType.BLASTING)) { add(level, rows, existing, recipe, allow, deny, slag, false); }
        for (Recipe<?> recipe : level.getRecipeManager().getAllRecipesFor(RecipeType.SMELTING)) { add(level, rows, existing, recipe, allow, deny, slag, true); }
        return rows;
    }

    private static void add(Level level, List<ReverberatoryRecipe> rows, List<ReverberatoryRecipe> existing, Recipe<?> recipe, List<Predicate<ItemStack>> allow, List<Predicate<ItemStack>> deny, ItemStack slag, boolean restricted) {
        if (recipe.getIngredients().isEmpty()) { return; }
        Ingredient input = recipe.getIngredients().get(0);
        ItemStack output = recipe.getResultItem(level.registryAccess());
        ItemStack[] stacks = input.getItems();
        if (stacks.length == 0 || output.isEmpty() || matches(deny, stacks, output)) { return; }
        if (restricted && !matches(allow, stacks, output)) { return; }
        if (covered(existing, rows, stacks)) { return; }
        ItemStack result = output.copy();
        ItemStack row = isOre(stacks) && result.is(ReverberatoryRecipes.forge(INGOTS)) ? slag : ItemStack.EMPTY;
        rows.add(ReverberatoryRecipe.smelting(input, result, row, ReverberatoryRecipes.blockOf(level, result)));
    }

    private static boolean matches(List<Predicate<ItemStack>> entries, ItemStack[] stacks, ItemStack output) {
        for (Predicate<ItemStack> entry : entries) {
            if (entry.test(output)) { return true; }
            for (ItemStack stack : stacks) {
                if (entry.test(stack)) { return true; }
            }
        }
        return false;
    }

    private static boolean covered(List<ReverberatoryRecipe> existing, List<ReverberatoryRecipe> rows, ItemStack[] stacks) {
        for (ItemStack stack : stacks) {
            if (free(existing, stack) && free(rows, stack)) { return false; }
        }
        return true;
    }

    private static boolean free(List<ReverberatoryRecipe> list, ItemStack stack) {
        for (ReverberatoryRecipe row : list) {
            if (!row.isAlloy() && row.matchesA(stack)) { return false; }
        }
        return true;
    }

    private static boolean isOre(ItemStack[] stacks) {
        for (ItemStack stack : stacks) {
            for (TagKey<Item> tag : stack.getTags().toList()) {
                ResourceLocation id = tag.location();
                if (id.getNamespace().equals("forge") && (id.getPath().startsWith(ORES) || id.getPath().startsWith(RAW))) { return true; }
            }
        }
        return false;
    }

    private static ItemStack slag(Level level) {
        if (ModList.get().isLoaded(ReverberatoryRecipes.IE_MOD_ID)) {
            ItemStack preferred = ReverberatoryRecipes.preferred(level, ReverberatoryRecipes.forge(SLAG));
            if (!preferred.isEmpty()) { return preferred; }
        }
        return new ItemStack(IFabItems.ENTRIES.get(SLAG).get());
    }

    private static List<Predicate<ItemStack>> parse(List<? extends String> entries, List<String> unknown) {
        List<Predicate<ItemStack>> list = new ArrayList<>();
        for (String entry : entries) {
            Predicate<ItemStack> matcher = parseEntry(entry.trim());
            if (matcher == null) { unknown.add(entry); }
            else { list.add(matcher); }
        }
        return list;
    }

    private static Predicate<ItemStack> parseEntry(String entry) {
        boolean tag = entry.startsWith("#");
        ResourceLocation id = ResourceLocation.tryParse(tag ? entry.substring(1) : entry);
        if (id == null) { return null; }
        if (tag) {
            TagKey<Item> key = TagKey.create(Registries.ITEM, id);
            return ReverberatoryRecipes.tags().isKnownTagName(key) ? stack -> stack.is(key) : null;
        }
        if (!ForgeRegistries.ITEMS.containsKey(id)) { return null; }
        Item item = ForgeRegistries.ITEMS.getValue(id);
        return stack -> stack.getItem() == item;
    }
}
