package mctmods.immersivefabrication.client.integration.jei.category;

import mctmods.immersivefabrication.client.integration.jei.IFabJEIRecipeTypes;
import mctmods.immersivefabrication.client.util.IFabGuiPainter;
import mctmods.immersivefabrication.common.multiblocks.metal.logic.ColloidalMixerLogic;
import mctmods.immersivefabrication.common.recipes.ColloidalMixerRecipe;
import mctmods.immersivefabrication.core.registration.IFabMultiblocks;

import com.immersiveconvergence.api.integration.jei.JeiFluidSlots;
import com.immersiveconvergence.api.integration.jei.JeiTimeText;
import java.util.Arrays;
import java.util.List;
import javax.annotation.Nonnull;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public class ColloidalMixerCategory extends IFabRecipeCategory<ColloidalMixerRecipe> {
    private static final int PANEL_H = 114;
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
    private static final int TEXT_CENTER_X = 29;
    private static final int TIME_Y = 12;
    private static final int ENERGY_Y = 48;
    private static final int TEXT_COLOR = 0x8B8B8B;
    private final IDrawableStatic gaugeOverlay;
    private final IDrawableStatic vesselOverlay;
    private final IDrawableStatic lock;

    public ColloidalMixerCategory(IGuiHelper helper) {
        super(helper, IFabJEIRecipeTypes.COLLOIDAL_MIXER, "block.immersivefabrication.colloidal_mixer", "colloidal_mixer", IFabMultiblocks.COLLOIDAL_MIXER);
        setRecipeBackground(helper.createDrawable(texture, 0, 0, BACKGROUND_W, PANEL_H));
        gaugeOverlay = helper.createDrawable(texture, GAUGE_U, 0, IFabGuiPainter.GAUGE_W, IFabGuiPainter.GAUGE_H);
        vesselOverlay = helper.createDrawable(texture, GAUGE_U, VESSEL_GAUGE_V, VESSEL_GAUGE_W, IFabGuiPainter.GAUGE_H);
        lock = helper.createDrawable(texture, LOCK_U, 0, IFabGuiPainter.FLUID_W, IFabGuiPainter.FLUID_H);
    }

    @Override public void setRecipe(@Nonnull IRecipeLayoutBuilder builder, @Nonnull ColloidalMixerRecipe recipe, @Nonnull IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, KEY_X, KEY_Y).addIngredients(recipe.getKey()).addRichTooltipCallback((slot, tooltip) -> tooltip.add(Component.translatable("gui.immersivefabrication.colloidal_mixer.jei.key")));
        for (int i = 0; i < recipe.getItemInputs().size(); i++) { builder.addSlot(RecipeIngredientRole.INPUT, INGREDIENT_X + i % INGREDIENT_COLUMNS * INGREDIENT_PITCH_X, INGREDIENT_Y + i / INGREDIENT_COLUMNS * INGREDIENT_PITCH_Y).addItemStacks(Arrays.asList(recipe.getItemInputs().get(i).getMatchingStacks())); }
        List<SizedFluidIngredient> fluids = recipe.getFluidInputs();
        for (int i = 0; i < fluids.size(); i++) { fluid(builder, RecipeIngredientRole.INPUT, i == 0 ? TANK1_X : TANK2_X, IFabGuiPainter.FLUID_W, Arrays.asList(fluids.get(i).getFluids()), fluids.get(i).amount(), gaugeOverlay); }
        fluid(builder, RecipeIngredientRole.OUTPUT, VESSEL_X, VESSEL_W, recipe.getFluidOutputs(), ColloidalMixerRecipe.OUTPUT_AMOUNT, vesselOverlay);
    }

    private static void fluid(IRecipeLayoutBuilder builder, RecipeIngredientRole role, int x, int width, List<FluidStack> stacks, int amount, IDrawableStatic overlay) {
        JeiFluidSlots.fluidSlot(builder, role, x, FLUID_Y, stacks, amount, amount, width, IFabGuiPainter.FLUID_H).setOverlay(overlay, -IFabGuiPainter.FLUID_OFFSET, -IFabGuiPainter.FLUID_OFFSET);
    }

    @Override protected void drawContent(ColloidalMixerRecipe recipe, GuiGraphics graphics) {
        if (recipe.getFluidInputs().size() < ColloidalMixerRecipe.MAX_FLUIDS) { lock.draw(graphics, TANK2_X, FLUID_Y); }
        JeiTimeText.draw(graphics, font, ColloidalMixerLogic.BATCH_TICKS, centered(JeiTimeText.text(ColloidalMixerLogic.BATCH_TICKS)), TIME_Y);
        Component energy = Component.literal(recipe.getTotalProcessEnergy() + " RF");
        graphics.drawString(font, energy, centered(energy), ENERGY_Y, TEXT_COLOR, true);
    }

    private int centered(Component text) { return TEXT_CENTER_X - font.width(text) / 2; }
}
