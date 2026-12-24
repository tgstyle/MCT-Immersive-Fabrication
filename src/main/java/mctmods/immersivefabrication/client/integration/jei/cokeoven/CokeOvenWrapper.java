package mctmods.immersivefabrication.client.integration.jei.cokeoven;

import mctmods.immersivefabrication.client.integration.jei.IFabRecipeCategory;
import mctmods.immersivefabrication.common.recipes.CokeOvenRecipe;

import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CokeOvenWrapper implements IRecipeWrapper {
    private static final int TIME_X = 104;
    private static final int TIME_Y = 62;
    private final CokeOvenRecipe recipe;

    public CokeOvenWrapper(CokeOvenRecipe recipe) { this.recipe = recipe; }

    @Override public void getIngredients(@Nonnull IIngredients ingredients) {
        ingredients.setInputLists(VanillaTypes.ITEM, Collections.singletonList(recipe.getInputs()));
        ingredients.setOutput(VanillaTypes.ITEM, recipe.getOutput());
        List<FluidStack> fluids = new ArrayList<>();
        fluids.add(recipe.getGas());
        if (recipe.getFlue() != null) { fluids.add(recipe.getFlue()); }
        ingredients.setOutputs(VanillaTypes.FLUID, fluids);
    }

    @Override public void drawInfo(@Nonnull Minecraft minecraft, int recipeWidth, int recipeHeight, int mouseX, int mouseY) { IFabRecipeCategory.timeText(minecraft, recipe.getTicks(), TIME_X, TIME_Y); }
}
