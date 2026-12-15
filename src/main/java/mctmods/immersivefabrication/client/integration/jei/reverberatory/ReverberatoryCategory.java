package mctmods.immersivefabrication.client.integration.jei.reverberatory;

import mctmods.immersivefabrication.client.integration.jei.IFabRecipeCategory;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblockType;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.TileEntityReverberatoryFurnaceMaster;
import mctmods.immersivefabrication.common.recipes.ReverberatoryRecipe;
import mctmods.immersivefabrication.core.registration.IFabBlocks;

import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.IDrawableAnimated;
import mezz.jei.api.gui.IGuiItemStackGroup;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nonnull;
import java.util.List;

public class ReverberatoryCategory extends IFabRecipeCategory<ReverberatoryRecipe, ReverberatoryWrapper> {
    public static final String NAME = "reverberatoryFurnace";
    public static final String UID = PREFIX + "." + NAME;
    private static final ResourceLocation TEXTURE = texture("reverberatory_furnace");
    private static final int A_X = 38;
    private static final int B_X = 66;
    private static final int INPUT_Y = 17;
    private static final int PRODUCT_X = 120;
    private static final int PRODUCT_Y = 35;
    private static final int SLAG_X = 120;
    private static final int SLAG_Y = 57;
    private static final int FLAME_X = 56;
    private static final int FLAME_Y = 37;
    private static final int ARROW_X = 84;
    private static final int ARROW_Y = 35;
    private final IDrawableAnimated flame;
    private final IDrawableAnimated arrow;

    public ReverberatoryCategory(IGuiHelper helper) {
        super(NAME, "tile.immersivefabrication.stone_multiblock.reverberatory_furnace.name", background(helper, TEXTURE), ReverberatoryRecipe.class, new ItemStack(IFabBlocks.stoneMultiblock, 1, StoneMultiblockType.REVERBERATORY_FURNACE.getMeta()));
        flame = helper.drawableBuilder(TEXTURE, 179, 1, 9, 12).buildAnimated(100, IDrawableAnimated.StartDirection.TOP, true);
        arrow = helper.drawableBuilder(TEXTURE, 196, 0, 21, 16).buildAnimated(TileEntityReverberatoryFurnaceMaster.CYCLE_TICKS, IDrawableAnimated.StartDirection.LEFT, false);
    }

    @Override public void setRecipe(@Nonnull IRecipeLayout layout, @Nonnull ReverberatoryWrapper wrapper, @Nonnull IIngredients ingredients) {
        IGuiItemStackGroup items = layout.getItemStacks();
        List<List<ItemStack>> inputs = ingredients.getInputs(VanillaTypes.ITEM);
        List<List<ItemStack>> outputs = ingredients.getOutputs(VanillaTypes.ITEM);
        items.init(0, true, A_X, INPUT_Y);
        items.set(0, inputs.get(0));
        if (wrapper.hasSecondInput()) {
            items.init(1, true, B_X, INPUT_Y);
            items.set(1, inputs.get(1));
        }
        items.init(2, false, PRODUCT_X, PRODUCT_Y);
        items.set(2, outputs.get(0));
        if (wrapper.hasSlag()) {
            items.init(3, false, SLAG_X, SLAG_Y);
            items.set(3, outputs.get(1));
        }
    }

    @Override public void drawExtras(@Nonnull Minecraft minecraft) {
        flame.draw(minecraft, FLAME_X, FLAME_Y);
        arrow.draw(minecraft, ARROW_X, ARROW_Y);
    }

    @Override @Nonnull public IRecipeWrapper getRecipeWrapper(@Nonnull ReverberatoryRecipe recipe) { return new ReverberatoryWrapper(recipe); }
}
