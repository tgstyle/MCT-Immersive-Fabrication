package mctmods.immersivefabrication.client.integration.jei.cokeoven;

import mctmods.immersivefabrication.client.integration.jei.IFabRecipeCategory;
import mctmods.immersivefabrication.common.blocks.stone.types.StoneMultiblockType;
import mctmods.immersivefabrication.common.recipes.CokeOvenRecipe;
import mctmods.immersivefabrication.core.registration.IFabBlocks;

import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IDrawableAnimated;
import mezz.jei.api.gui.IGuiFluidStackGroup;
import mezz.jei.api.gui.IGuiItemStackGroup;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;

import java.util.List;
import javax.annotation.Nonnull;

public class CokeOvenCategory extends IFabRecipeCategory<CokeOvenRecipe, CokeOvenWrapper> {
    public static final String NAME = "cokeOven";
    public static final String UID = PREFIX + "." + NAME;
    private static final ResourceLocation TEXTURE = texture("coke_oven");
    private static final int COKE_X = 80;
    private static final int COKE_Y = 20;
    private static final int ARROW_X = 80;
    private static final int ARROW_Y = 37;
    private static final int COAL_X = 80;
    private static final int COAL_Y = 58;
    private static final int GAS_FRAME_X = 8;
    private static final int FLUE_FRAME_X = 148;
    private final IDrawable tankOverlay;
    private final IDrawableAnimated arrow;

    public CokeOvenCategory(IGuiHelper helper) {
        super(NAME, "tile.immersivefabrication.stone_multiblock.coke_oven.name", background(helper, TEXTURE), CokeOvenRecipe.class, new ItemStack(IFabBlocks.stoneMultiblock, 1, StoneMultiblockType.COKE_OVEN.getMeta()));
        tankOverlay = tankOverlay(helper, TEXTURE);
        arrow = helper.drawableBuilder(TEXTURE, 196, 0, 16, 22).buildAnimated(200, IDrawableAnimated.StartDirection.BOTTOM, false);
    }

    @Override public void setRecipe(@Nonnull IRecipeLayout layout, @Nonnull CokeOvenWrapper wrapper, @Nonnull IIngredients ingredients) {
        IGuiItemStackGroup items = layout.getItemStacks();
        items.init(0, true, COAL_X, COAL_Y);
        items.set(0, ingredients.getInputs(VanillaTypes.ITEM).get(0));
        items.init(1, false, COKE_X, COKE_Y);
        items.set(1, ingredients.getOutputs(VanillaTypes.ITEM).get(0));
        IGuiFluidStackGroup fluids = layout.getFluidStacks();
        fluidTooltips(fluids);
        List<List<FluidStack>> outputs = ingredients.getOutputs(VanillaTypes.FLUID);
        tank(fluids, 0, false, GAS_FRAME_X, outputs.get(0), tankOverlay);
        if (outputs.size() > 1) { tank(fluids, 1, false, FLUE_FRAME_X, outputs.get(1), tankOverlay); }
    }

    @Override public void drawExtras(@Nonnull Minecraft minecraft) { arrow.draw(minecraft, ARROW_X, ARROW_Y); }

    @Override @Nonnull public IRecipeWrapper getRecipeWrapper(@Nonnull CokeOvenRecipe recipe) { return new CokeOvenWrapper(recipe); }
}
