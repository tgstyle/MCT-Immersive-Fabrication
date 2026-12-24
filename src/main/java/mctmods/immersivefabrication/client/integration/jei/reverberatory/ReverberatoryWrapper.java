package mctmods.immersivefabrication.client.integration.jei.reverberatory;

import mctmods.immersivefabrication.client.integration.jei.IFabRecipeCategory;
import mctmods.immersivefabrication.common.recipes.ReverberatoryRecipe;
import mctmods.immersivefabrication.common.tileentities.TileEntityReverberatoryFurnaceMaster;

import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;

public class ReverberatoryWrapper implements IRecipeWrapper {
    private static final int TIME_X = 80;
    private static final int TIME_Y = 56;
    private final ReverberatoryRecipe recipe;

    public ReverberatoryWrapper(ReverberatoryRecipe recipe) { this.recipe = recipe; }

    public boolean hasSecondInput() { return !recipe.getInputsB().isEmpty(); }

    public boolean hasSlag() { return !recipe.getSlag().isEmpty(); }

    @Override public void getIngredients(@Nonnull IIngredients ingredients) {
        List<List<ItemStack>> inputs = new ArrayList<>();
        inputs.add(recipe.getInputsA());
        if (hasSecondInput()) { inputs.add(recipe.getInputsB()); }
        ingredients.setInputLists(VanillaTypes.ITEM, inputs);
        List<ItemStack> outputs = new ArrayList<>();
        outputs.add(recipe.getIngot());
        if (hasSlag()) { outputs.add(recipe.getSlag()); }
        ingredients.setOutputs(VanillaTypes.ITEM, outputs);
    }

    @Override public void drawInfo(@Nonnull Minecraft minecraft, int recipeWidth, int recipeHeight, int mouseX, int mouseY) { IFabRecipeCategory.timeText(minecraft, TileEntityReverberatoryFurnaceMaster.CYCLE_TICKS, TIME_X, TIME_Y); }
}
