package mctmods.immersivefabrication.client.integration.jei.tarstill;

import mctmods.immersivefabrication.client.integration.jei.IFabRecipeCategory;
import mctmods.immersivefabrication.common.recipes.TarStillRecipe;

import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.client.Minecraft;

import javax.annotation.Nonnull;

public class TarStillWrapper implements IRecipeWrapper {
    private static final int TIME_X = 78;
    private static final int TIME_Y = 54;
    private final TarStillRecipe recipe;

    public TarStillWrapper(TarStillRecipe recipe) { this.recipe = recipe; }

    @Override public void getIngredients(@Nonnull IIngredients ingredients) {
        ingredients.setInput(VanillaTypes.FLUID, recipe.getGas());
        ingredients.setOutput(VanillaTypes.FLUID, recipe.getCreosote());
    }

    @Override public void drawInfo(@Nonnull Minecraft minecraft, int recipeWidth, int recipeHeight, int mouseX, int mouseY) { IFabRecipeCategory.timeText(minecraft, recipe.getTicks(), TIME_X, TIME_Y); }
}
