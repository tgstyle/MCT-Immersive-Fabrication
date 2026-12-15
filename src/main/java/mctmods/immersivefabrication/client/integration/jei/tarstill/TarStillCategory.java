package mctmods.immersivefabrication.client.integration.jei.tarstill;

import mctmods.immersivefabrication.client.integration.jei.IFabJEIRecipeTypes;
import mctmods.immersivefabrication.client.integration.jei.IFabRecipeCategory;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.TarStillLogic;
import mctmods.immersivefabrication.common.recipes.TarStillRecipe;
import mctmods.immersivefabrication.core.registration.IFabMultiblocks;

import com.immersiveconvergence.api.integration.jei.JeiTimeText;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;
import javax.annotation.Nonnull;

public class TarStillCategory extends IFabRecipeCategory<TarStillRecipe> {
    private static final int FLAME_X = 43;
    private static final int FLAME_Y = 23;
    private static final int ARROW_X = 80;
    private static final int ARROW_Y = 34;
    private static final int TIME_X = 78;
    private static final int TIME_Y = 54;
    private static final int GAS_FRAME_X = 8;
    private static final int CREOSOTE_FRAME_X = 124;
    private final IDrawableAnimated flame;
    private final IDrawableAnimated arrow;

    public TarStillCategory(IGuiHelper helper) {
        super(helper, IFabJEIRecipeTypes.TAR_STILL, "block.immersivefabrication.tar_still", "tar_still", IFabMultiblocks.TAR_STILL);
        flame = flame();
        arrow = arrow(TarStillLogic.CYCLE_TICKS);
    }

    @Override public void setRecipe(@Nonnull IRecipeLayoutBuilder builder, @Nonnull TarStillRecipe recipe, @Nonnull IFocusGroup focuses) {
        tank(builder, RecipeIngredientRole.INPUT, GAS_FRAME_X, recipe.getGas());
        tank(builder, RecipeIngredientRole.OUTPUT, CREOSOTE_FRAME_X, recipe.getCreosote());
    }

    @Override protected void drawContent(TarStillRecipe recipe, GuiGraphics graphics) {
        flame.draw(graphics, FLAME_X, FLAME_Y);
        arrow.draw(graphics, ARROW_X, ARROW_Y);
        JeiTimeText.draw(graphics, font, recipe.getTicks(), TIME_X, TIME_Y);
    }
}
