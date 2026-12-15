package mctmods.immersivefabrication.core.integration.immersiveengineering;

import mctmods.immersivefabrication.common.recipes.ReverberatoryRecipe;
import mctmods.immersivefabrication.common.util.OreStacks;

import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.crafting.AlloyRecipe;
import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import blusunrize.immersiveengineering.api.crafting.IngredientStack;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class ReverberatoryIERecipes {
    private static final String ORES = "Ores";
    private static final String ALLOYING = "Alloying";

    private ReverberatoryIERecipes() {}

    public static ItemStack preferred(String oreName) { return IEApi.getPreferredOreStack(oreName); }

    public static List<ReverberatoryRecipe> build() {
        List<ReverberatoryRecipe> rows = new ArrayList<>();
        for (AlloyRecipe recipe : AlloyRecipe.recipeList) {
            if (recipe.input0.inputSize == 1 && recipe.input1.inputSize == 1) { addAlloy(rows, recipe.input0, recipe.input1, recipe.output); }
        }
        for (ArcFurnaceRecipe recipe : ArcFurnaceRecipe.recipeList) {
            if (recipe == null || recipe.input == null || recipe.input.inputSize != 1) { continue; }
            if (recipe.additives.length == 0 && (recipe.specialRecipeType == null || ORES.equals(recipe.specialRecipeType))) { addSingle(rows, recipe); }
            else if (recipe.additives.length == 1 && recipe.additives[0] != null && recipe.additives[0].inputSize == 1 && (recipe.specialRecipeType == null || ALLOYING.equals(recipe.specialRecipeType))) { addAlloy(rows, recipe.input, recipe.additives[0], recipe.output); }
        }
        return rows;
    }

    private static void addSingle(List<ReverberatoryRecipe> rows, ArcFurnaceRecipe recipe) {
        ItemStack example = recipe.input.getExampleStack();
        if (example.isEmpty() || recipe.output.isEmpty() || contains(rows, example, ItemStack.EMPTY)) { return; }
        boolean ore = ORES.equals(recipe.specialRecipeType);
        ItemStack ingot = recipe.output.copy();
        if (ore) { ingot.setCount(Math.max(1, ingot.getCount() / 2)); }
        rows.add(ReverberatoryRecipe.single(recipe.input::matchesItemStack, OreStacks.ofAll(recipe.input.getSizedStackList()), ingot, ore ? recipe.slag : ItemStack.EMPTY));
    }

    private static void addAlloy(List<ReverberatoryRecipe> rows, IngredientStack inputA, IngredientStack inputB, ItemStack output) {
        ItemStack exampleA = inputA.getExampleStack();
        ItemStack exampleB = inputB.getExampleStack();
        if (exampleA.isEmpty() || exampleB.isEmpty() || output.isEmpty() || contains(rows, exampleA, exampleB)) { return; }
        rows.add(ReverberatoryRecipe.alloy(inputA::matchesItemStack, OreStacks.ofAll(inputA.getSizedStackList()), inputB::matchesItemStack, OreStacks.ofAll(inputB.getSizedStackList()), output));
    }

    private static boolean contains(List<ReverberatoryRecipe> rows, ItemStack a, ItemStack b) {
        for (ReverberatoryRecipe row : rows) {
            if (b.isEmpty() ? !row.isAlloy() && row.matchesA(a) : row.isAlloy() && (row.matchesA(a) && row.matchesB(b) || row.matchesA(b) && row.matchesB(a))) { return true; }
        }
        return false;
    }
}
