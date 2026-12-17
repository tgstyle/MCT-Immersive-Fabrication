package mctmods.immersivefabrication.client.integration.jei.reverberatory;

import mctmods.immersivefabrication.client.integration.jei.IFabJEIRecipeTypes;
import mctmods.immersivefabrication.client.integration.jei.IFabRecipeCategory;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.ReverberatoryLogic;
import mctmods.immersivefabrication.common.recipes.ReverberatoryRecipe;
import mctmods.immersivefabrication.core.registration.IFabMultiblocks;

import com.immersiveconvergence.api.integration.jei.JeiTimeText;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import javax.annotation.Nonnull;

public class ReverberatoryCategory extends IFabRecipeCategory<ReverberatoryRecipe> {
    private static final int A_X = 30;
    private static final int B_X = 58;
    private static final int INPUT_Y = 17;
    private static final int PRODUCT_X = 100;
    private static final int PRODUCT_Y = 17;
    private static final int SLAG_X = 114;
    private static final int SLAG_Y = 53;
    private static final int FLAME_X = 48;
    private static final int FLAME_Y = 37;
    private static final int ARROW_X = 76;
    private static final int ARROW_Y = 35;
    private static final int TIME_X = 80;
    private static final int TIME_Y = 56;
    private final IDrawableAnimated flame;
    private final IDrawableAnimated arrow;

    public ReverberatoryCategory(IGuiHelper helper) {
        super(helper, IFabJEIRecipeTypes.REVERBERATORY, "block.immersivefabrication.reverberatory_furnace", "reverberatory_furnace", IFabMultiblocks.REVERBERATORY);
        flame = flame();
        arrow = arrow(ReverberatoryLogic.CYCLE_TICKS);
    }

    @Override public void setRecipe(@Nonnull IRecipeLayoutBuilder builder, @Nonnull ReverberatoryRecipe recipe, @Nonnull IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, A_X, INPUT_Y).addIngredients(recipe.ingredientA());
        if (recipe.isAlloy()) { builder.addSlot(RecipeIngredientRole.INPUT, B_X, INPUT_Y).addIngredients(recipe.ingredientB()); }
        builder.addSlot(RecipeIngredientRole.OUTPUT, PRODUCT_X, PRODUCT_Y).addItemStack(recipe.ingot());
        ItemStack slag = recipe.slag();
        if (!slag.isEmpty()) { builder.addSlot(RecipeIngredientRole.OUTPUT, SLAG_X, SLAG_Y).addItemStack(slag); }
    }

    @Override protected void drawContent(ReverberatoryRecipe recipe, GuiGraphics graphics) {
        flame.draw(graphics, FLAME_X, FLAME_Y);
        arrow.draw(graphics, ARROW_X, ARROW_Y);
        JeiTimeText.draw(graphics, font, ReverberatoryLogic.CYCLE_TICKS, TIME_X, TIME_Y);
    }
}
