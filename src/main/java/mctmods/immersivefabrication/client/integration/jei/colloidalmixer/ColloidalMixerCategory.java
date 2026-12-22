package mctmods.immersivefabrication.client.integration.jei.colloidalmixer;

import mctmods.immersivefabrication.client.integration.jei.IFabRecipeCategory;
import mctmods.immersivefabrication.client.util.IFabGuiPainter;
import mctmods.immersivefabrication.common.recipes.ColloidalMixerRecipe;

import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IGuiFluidStackGroup;
import mezz.jei.api.gui.IGuiItemStackGroup;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;
import javax.annotation.Nonnull;
import java.util.List;

public class ColloidalMixerCategory extends IFabRecipeCategory<ColloidalMixerRecipe, ColloidalMixerWrapper> {
    public static final String NAME = "colloidalMixer";
    public static final String UID = PREFIX + "." + NAME;
    private static final ResourceLocation TEXTURE = texture("colloidal_mixer");
    private static final int PANEL_H = 114;
    private static final int KEY_SLOT = 0;
    private static final int KEY_X = 21;
    private static final int KEY_Y = 27;
    private static final int INGREDIENT_X = 53;
    private static final int INGREDIENT_Y = 15;
    private static final int INGREDIENT_COLUMNS = 4;
    private static final int INGREDIENT_PITCH_X = 18;
    private static final int INGREDIENT_PITCH_Y = 23;
    private static final int TANK1_X = 21;
    private static final int TANK2_X = 139;
    private static final int VESSEL_X = 53;
    private static final int VESSEL_W = 70;
    private static final int FLUID_Y = 62;
    private static final int GAUGE_U = 177;
    private static final int VESSEL_GAUGE_V = 52;
    private static final int VESSEL_GAUGE_W = 74;
    private static final int LOCK_U = 219;
    private final IDrawable tankOverlay;
    private final IDrawable vesselOverlay;
    private final IDrawable lock;

    public ColloidalMixerCategory(IGuiHelper helper) {
        super(NAME, "tile.immersivefabrication.metal_multiblock.colloidal_mixer.name", helper.createDrawable(TEXTURE, 0, 0, BACKGROUND_W, PANEL_H), ColloidalMixerRecipe.class);
        tankOverlay = gauge(helper, 0, IFabGuiPainter.GAUGE_W);
        vesselOverlay = gauge(helper, VESSEL_GAUGE_V, VESSEL_GAUGE_W);
        lock = helper.createDrawable(TEXTURE, LOCK_U, 0, IFabGuiPainter.FLUID_W, IFabGuiPainter.FLUID_H);
    }

    private static IDrawable gauge(IGuiHelper helper, int v, int width) { return helper.drawableBuilder(TEXTURE, GAUGE_U, v, width, IFabGuiPainter.GAUGE_H).addPadding(-IFabGuiPainter.FLUID_OFFSET, IFabGuiPainter.FLUID_OFFSET, -IFabGuiPainter.FLUID_OFFSET, IFabGuiPainter.FLUID_OFFSET).build(); }

    @Override public void setRecipe(@Nonnull IRecipeLayout layout, @Nonnull ColloidalMixerWrapper wrapper, @Nonnull IIngredients ingredients) {
        IGuiItemStackGroup items = layout.getItemStacks();
        List<List<ItemStack>> inputs = ingredients.getInputs(VanillaTypes.ITEM);
        items.init(KEY_SLOT, true, KEY_X - 1, KEY_Y - 1);
        items.set(KEY_SLOT, inputs.get(KEY_SLOT));
        for (int i = 1; i < inputs.size(); i++) {
            int cell = i - 1;
            items.init(i, true, INGREDIENT_X - 1 + cell % INGREDIENT_COLUMNS * INGREDIENT_PITCH_X, INGREDIENT_Y - 1 + cell / INGREDIENT_COLUMNS * INGREDIENT_PITCH_Y);
            items.set(i, inputs.get(i));
        }
        items.addTooltipCallback((slot, input, stack, tooltip) -> {
            if (slot == KEY_SLOT) { tooltip.add(I18n.format("gui.immersivefabrication.colloidal_mixer.jei.key")); }
        });
        IGuiFluidStackGroup fluids = layout.getFluidStacks();
        fluidTooltips(fluids);
        List<List<FluidStack>> fluidInputs = ingredients.getInputs(VanillaTypes.FLUID);
        for (int i = 0; i < fluidInputs.size(); i++) { fluid(fluids, i, true, i == 0 ? TANK1_X : TANK2_X, IFabGuiPainter.FLUID_W, fluidInputs.get(i), tankOverlay); }
        fluid(fluids, ColloidalMixerRecipe.MAX_FLUIDS, false, VESSEL_X, VESSEL_W, ingredients.getOutputs(VanillaTypes.FLUID).get(0), vesselOverlay);
    }

    private static void fluid(IGuiFluidStackGroup fluids, int index, boolean input, int x, int width, List<FluidStack> stacks, IDrawable overlay) {
        fluids.init(index, input, x, FLUID_Y, width, IFabGuiPainter.FLUID_H, stacks.get(0).amount, false, overlay);
        fluids.set(index, stacks);
    }

    @Override @Nonnull public IRecipeWrapper getRecipeWrapper(@Nonnull ColloidalMixerRecipe recipe) { return new ColloidalMixerWrapper(recipe, recipe.getFluids().size() < ColloidalMixerRecipe.MAX_FLUIDS ? lock : null); }
}
