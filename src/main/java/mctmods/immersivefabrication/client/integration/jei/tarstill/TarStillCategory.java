package mctmods.immersivefabrication.client.integration.jei.tarstill;

import mctmods.immersivefabrication.client.integration.jei.IFabRecipeCategory;
import mctmods.immersivefabrication.common.blocks.stone.types.StoneMultiblockType;
import mctmods.immersivefabrication.common.recipes.TarStillRecipe;
import mctmods.immersivefabrication.core.registration.IFabBlocks;

import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IDrawableAnimated;
import mezz.jei.api.gui.IGuiFluidStackGroup;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nonnull;

public class TarStillCategory extends IFabRecipeCategory<TarStillRecipe, TarStillWrapper> {
    public static final String NAME = "tarStill";
    public static final String UID = PREFIX + "." + NAME;
    private static final ResourceLocation TEXTURE = texture("tar_still");
    private static final int FLAME_X = 43;
    private static final int FLAME_Y = 23;
    private static final int ARROW_X = 80;
    private static final int ARROW_Y = 34;
    private static final int GAS_FRAME_X = 8;
    private static final int CREOSOTE_FRAME_X = 124;
    private final IDrawable tankOverlay;
    private final IDrawableAnimated flame;
    private final IDrawableAnimated arrow;

    public TarStillCategory(IGuiHelper helper) {
        super(NAME, "tile.immersivefabrication.stone_multiblock.tar_still.name", background(helper, TEXTURE), TarStillRecipe.class, new ItemStack(IFabBlocks.stoneMultiblock, 1, StoneMultiblockType.TAR_STILL.getMeta()));
        tankOverlay = tankOverlay(helper, TEXTURE);
        flame = helper.drawableBuilder(TEXTURE, 179, 1, 9, 12).buildAnimated(100, IDrawableAnimated.StartDirection.TOP, true);
        arrow = helper.drawableBuilder(TEXTURE, 196, 0, 21, 16).buildAnimated(120, IDrawableAnimated.StartDirection.LEFT, false);
    }

    @Override public void setRecipe(@Nonnull IRecipeLayout layout, @Nonnull TarStillWrapper wrapper, @Nonnull IIngredients ingredients) {
        IGuiFluidStackGroup fluids = layout.getFluidStacks();
        fluidTooltips(fluids);
        tank(fluids, 0, true, GAS_FRAME_X, ingredients.getInputs(VanillaTypes.FLUID).get(0), tankOverlay);
        tank(fluids, 1, false, CREOSOTE_FRAME_X, ingredients.getOutputs(VanillaTypes.FLUID).get(0), tankOverlay);
    }

    @Override public void drawExtras(@Nonnull Minecraft minecraft) {
        flame.draw(minecraft, FLAME_X, FLAME_Y);
        arrow.draw(minecraft, ARROW_X, ARROW_Y);
    }

    @Override @Nonnull public IRecipeWrapper getRecipeWrapper(@Nonnull TarStillRecipe recipe) { return new TarStillWrapper(recipe); }
}
