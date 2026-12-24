package mctmods.immersivefabrication.client.integration.jei.category;

import mctmods.immersivefabrication.client.integration.jei.IFabJEIRecipeTypes;
import mctmods.immersivefabrication.common.recipes.CokeOvenRecipe;
import mctmods.immersivefabrication.core.registration.IFabMultiblocks;

import javax.annotation.Nonnull;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.fluids.FluidStack;

public class CokeOvenCategory extends IFabRecipeCategory<CokeOvenRecipe> {
    private static final int COKE_X = 80;
    private static final int COKE_Y = 20;
    private static final int ARROW_X = 80;
    private static final int ARROW_Y = 42;
    private static final int ARROW_U = 196;
    private static final int ARROW_W = 16;
    private static final int ARROW_H = 22;
    private static final int ARROW_TICKS = 200;
    private static final int COAL_X = 80;
    private static final int COAL_Y = 56;
    private static final int TIME_X = 104;
    private static final int TIME_Y = 62;
    private static final int GAS_FRAME_X = 8;
    private static final int FLUE_FRAME_X = 148;
    private final IDrawable coalSlot;
    private final IDrawableAnimated arrow;

    public CokeOvenCategory(IGuiHelper helper) {
        super(helper, IFabJEIRecipeTypes.COKE_OVEN, "block.immersivefabrication.coke_oven", "coke_oven", IFabMultiblocks.COKE_OVEN);
        coalSlot = helper.getSlotDrawable();
        arrow = animated(ARROW_U, 0, ARROW_W, ARROW_H, ARROW_TICKS, IDrawableAnimated.StartDirection.BOTTOM, false);
    }

    @Override public void setRecipe(@Nonnull IRecipeLayoutBuilder builder, @Nonnull CokeOvenRecipe recipe, @Nonnull IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, COAL_X, COAL_Y).addIngredients(recipe.getInput());
        builder.addSlot(RecipeIngredientRole.OUTPUT, COKE_X, COKE_Y).addItemStack(recipe.getOutput());
        tank(builder, RecipeIngredientRole.OUTPUT, GAS_FRAME_X, recipe.getGas());
        FluidStack flue = recipe.getFlue();
        if (flue != null) { tank(builder, RecipeIngredientRole.OUTPUT, FLUE_FRAME_X, flue); }
    }

    @Override protected void drawContent(CokeOvenRecipe recipe, GuiGraphics graphics) {
        arrow.draw(graphics, ARROW_X, ARROW_Y);
        coalSlot.draw(graphics, COAL_X - 1, COAL_Y - 1);
        timeText(graphics, recipe.getTicks(), TIME_X, TIME_Y);
    }
}
