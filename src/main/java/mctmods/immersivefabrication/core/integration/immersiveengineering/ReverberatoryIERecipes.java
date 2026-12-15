package mctmods.immersivefabrication.core.integration.immersiveengineering;

import mctmods.immersivefabrication.common.recipes.ReverberatoryRecipe;
import mctmods.immersivefabrication.common.recipes.ReverberatoryRecipes;

import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.crafting.AlloyRecipe;
import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import blusunrize.immersiveengineering.api.crafting.IngredientWithSize;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import java.util.ArrayList;
import java.util.List;

public final class ReverberatoryIERecipes {
    private static final String ORES = "Ores";
    private static final String ALLOYING = "Alloying";

    private ReverberatoryIERecipes() {}

    public static ItemStack preferred(Level level, TagKey<Item> tag) { return IEApi.getPreferredTagStack(level.registryAccess(), tag); }

    public static List<ReverberatoryRecipe> build(Level level) {
        List<ReverberatoryRecipe> rows = new ArrayList<>();
        for (RecipeHolder<AlloyRecipe> holder : AlloyRecipe.RECIPES.getRecipes(level)) {
            AlloyRecipe recipe = holder.value();
            if (recipe.input0.getCount() == 1 && recipe.input1.getCount() == 1) { addAlloy(level, rows, recipe.input0, recipe.input1, recipe.output.get()); }
        }
        for (RecipeHolder<ArcFurnaceRecipe> holder : ArcFurnaceRecipe.RECIPES.getRecipes(level)) {
            ArcFurnaceRecipe recipe = holder.value();
            if (recipe.input.getCount() != 1 || recipe.getBaseOutputs().isEmpty()) { continue; }
            ItemStack output = recipe.getBaseOutputs().getFirst();
            String type = recipe.specialRecipeType;
            if (recipe.additives.isEmpty() && (type.isEmpty() || ORES.equals(type))) { addSingle(level, rows, recipe, output); }
            else if (recipe.additives.size() == 1 && recipe.additives.getFirst().getCount() == 1 && (type.isEmpty() || ALLOYING.equals(type))) { addAlloy(level, rows, recipe.input, recipe.additives.getFirst(), output); }
        }
        return rows;
    }

    private static void addSingle(Level level, List<ReverberatoryRecipe> rows, ArcFurnaceRecipe recipe, ItemStack output) {
        ItemStack example = recipe.input.getRandomizedExampleStack(0);
        if (example.isEmpty() || output.isEmpty() || contains(rows, example, ItemStack.EMPTY)) { return; }
        ItemStack slag = recipe.slag.get();
        ItemStack ingot = output.copy();
        if (!slag.isEmpty()) { ingot.setCount(Math.max(1, ingot.getCount() / 2)); }
        rows.add(ReverberatoryRecipe.single(recipe.input.getBaseIngredient(), ingot, slag.copy(), ReverberatoryRecipes.blockOf(level, ingot)));
    }

    private static void addAlloy(Level level, List<ReverberatoryRecipe> rows, IngredientWithSize inputA, IngredientWithSize inputB, ItemStack output) {
        ItemStack exampleA = inputA.getRandomizedExampleStack(0);
        ItemStack exampleB = inputB.getRandomizedExampleStack(0);
        if (exampleA.isEmpty() || exampleB.isEmpty() || output.isEmpty() || contains(rows, exampleA, exampleB)) { return; }
        rows.add(ReverberatoryRecipe.alloy(inputA.getBaseIngredient(), inputB.getBaseIngredient(), output, ReverberatoryRecipes.blockOf(level, output)));
    }

    private static boolean contains(List<ReverberatoryRecipe> rows, ItemStack a, ItemStack b) {
        for (ReverberatoryRecipe row : rows) {
            if (b.isEmpty() ? !row.isAlloy() && row.matchesA(a) : row.isAlloy() && (row.matchesA(a) && row.matchesB(b) || row.matchesA(b) && row.matchesB(a))) { return true; }
        }
        return false;
    }
}
