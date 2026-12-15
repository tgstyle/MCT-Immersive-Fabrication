package mctmods.immersivefabrication.common.recipes;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.core.IFabCommonConfig;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class ReverberatoryFurnaceRecipes {
    private static final String TAG_PREFIX = "#";
    private static final String SLAG = "slag";

    private ReverberatoryFurnaceRecipes() {}

    public static List<ReverberatoryRecipe> build(Level level, List<ReverberatoryRecipe> existing) {
        List<String> unknown = new ArrayList<>();
        List<Predicate<ItemStack>> allow = parse(IFabCommonConfig.FURNACE_ALLOW.get(), unknown);
        List<Predicate<ItemStack>> deny = parse(IFabCommonConfig.FURNACE_DENY.get(), unknown);
        if (!unknown.isEmpty()) { ImmersiveFabrication.LOGGER.warn("Reverberatory Furnace: skipped unknown furnace_allow or furnace_deny entries {}", unknown); }
        ItemStack slag = slag(level);
        List<ReverberatoryRecipe> rows = new ArrayList<>();
        for (RecipeHolder<? extends AbstractCookingRecipe> holder : level.getRecipeManager().getAllRecipesFor(RecipeType.BLASTING)) { add(level, holder.value(), null, deny, existing, rows, slag); }
        for (RecipeHolder<? extends AbstractCookingRecipe> holder : level.getRecipeManager().getAllRecipesFor(RecipeType.SMELTING)) { add(level, holder.value(), allow, deny, existing, rows, slag); }
        return rows;
    }

    private static void add(Level level, AbstractCookingRecipe recipe, List<Predicate<ItemStack>> allow, List<Predicate<ItemStack>> deny, List<ReverberatoryRecipe> existing, List<ReverberatoryRecipe> rows, ItemStack slag) {
        if (recipe.getIngredients().isEmpty()) { return; }
        Ingredient input = recipe.getIngredients().getFirst();
        ItemStack output = recipe.getResultItem(level.registryAccess());
        ItemStack[] stacks = input.getItems();
        if (stacks.length == 0 || output.isEmpty()) { return; }
        if (allow != null && !matchesAny(allow, stacks, output) || matchesAny(deny, stacks, output) || covered(existing, rows, stacks)) { return; }
        rows.add(ReverberatoryRecipe.smelting(input, output.copy(), smelts(stacks, output) ? slag : ItemStack.EMPTY, ReverberatoryRecipes.blockOf(level, output)));
    }

    private static boolean matchesAny(List<Predicate<ItemStack>> entries, ItemStack[] stacks, ItemStack output) {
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
            if (missing(existing, stack) && missing(rows, stack)) { return false; }
        }
        return true;
    }

    private static boolean missing(List<ReverberatoryRecipe> list, ItemStack stack) {
        for (ReverberatoryRecipe row : list) {
            if (!row.isAlloy() && row.matchesA(stack)) { return false; }
        }
        return true;
    }

    private static boolean smelts(ItemStack[] stacks, ItemStack output) {
        if (!output.is(ReverberatoryRecipes.common("ingots"))) { return false; }
        for (ItemStack stack : stacks) {
            if (stack.getTags().anyMatch(tag -> inCommon(tag, ReverberatoryRecipes.ORES) || inCommon(tag, ReverberatoryRecipes.RAW))) { return true; }
        }
        return false;
    }

    private static boolean inCommon(TagKey<Item> tag, String prefix) { return tag.location().getNamespace().equals("c") && tag.location().getPath().startsWith(prefix); }

    private static ItemStack slag(Level level) {
        if (ModList.get().isLoaded(ReverberatoryRecipes.IE_MOD_ID)) { return ReverberatoryRecipes.preferred(level, ReverberatoryRecipes.common(SLAG)); }
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, SLAG)));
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
        boolean tag = entry.startsWith(TAG_PREFIX);
        ResourceLocation id = ResourceLocation.tryParse(tag ? entry.substring(TAG_PREFIX.length()) : entry);
        if (id == null) { return null; }
        if (tag) {
            TagKey<Item> key = TagKey.create(Registries.ITEM, id);
            return BuiltInRegistries.ITEM.getTag(key).isPresent() ? stack -> stack.is(key) : null;
        }
        return BuiltInRegistries.ITEM.getOptional(id).<Predicate<ItemStack>>map(item -> stack -> stack.is(item)).orElse(null);
    }
}
