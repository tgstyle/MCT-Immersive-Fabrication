package mctmods.immersivefabrication.client.integration.jei;

import mctmods.immersivefabrication.client.gui.GuiCokeOven;
import mctmods.immersivefabrication.client.gui.GuiColloidalMixer;
import mctmods.immersivefabrication.client.gui.GuiReverberatoryFurnace;
import mctmods.immersivefabrication.client.gui.GuiTarStill;
import mctmods.immersivefabrication.client.integration.jei.cokeoven.CokeOvenCategory;
import mctmods.immersivefabrication.client.integration.jei.colloidalmixer.ColloidalMixerCategory;
import mctmods.immersivefabrication.client.integration.jei.reverberatory.ReverberatoryCategory;
import mctmods.immersivefabrication.client.integration.jei.tarstill.TarStillCategory;
import mctmods.immersivefabrication.common.recipes.CokeOvenRecipe;
import mctmods.immersivefabrication.common.recipes.ColloidalMixerRecipes;
import mctmods.immersivefabrication.common.recipes.ReverberatoryRecipe;
import mctmods.immersivefabrication.common.recipes.ReverberatoryRecipes;
import mctmods.immersivefabrication.common.recipes.TarStillRecipe;

import mezz.jei.api.IGuiHelper;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.recipe.IRecipeCategoryRegistration;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;

@JEIPlugin @SuppressWarnings("unused") public class IFabJEIPlugin implements IModPlugin {
    private CokeOvenCategory cokeOven;
    private TarStillCategory tarStill;
    private ReverberatoryCategory reverberatory;
    private ColloidalMixerCategory colloidalMixer;

    @Override public void registerCategories(@Nonnull IRecipeCategoryRegistration registry) {
        IGuiHelper helper = registry.getJeiHelpers().getGuiHelper();
        cokeOven = new CokeOvenCategory(helper);
        tarStill = new TarStillCategory(helper);
        reverberatory = new ReverberatoryCategory(helper);
        colloidalMixer = new ColloidalMixerCategory(helper);
        registry.addRecipeCategories(cokeOven, tarStill, reverberatory, colloidalMixer);
    }

    @Override public void register(@Nonnull IModRegistry registry) {
        cokeOven.register(registry, CokeOvenRecipe.all());
        tarStill.register(registry, TarStillRecipe.all());
        reverberatory.register(registry, furnaceRows());
        colloidalMixer.register(registry, ColloidalMixerRecipes.all());
        registry.addRecipeClickArea(GuiColloidalMixer.class, 9, 117, 158, 9, ColloidalMixerCategory.UID);
        registry.addRecipeClickArea(GuiCokeOven.class, 80, 42, 16, 22, CokeOvenCategory.UID);
        registry.addRecipeClickArea(GuiTarStill.class, 80, 34, 21, 16, TarStillCategory.UID);
        registry.addRecipeClickArea(GuiReverberatoryFurnace.class, 76, 35, 21, 16, ReverberatoryCategory.UID);
    }

    private static List<ReverberatoryRecipe> furnaceRows() {
        List<ReverberatoryRecipe> rows = new ArrayList<>();
        for (ReverberatoryRecipe recipe : ReverberatoryRecipes.all()) {
            if (!recipe.getInputsA().isEmpty() && (!recipe.isAlloy() || !recipe.getInputsB().isEmpty())) { rows.add(recipe); }
        }
        return rows;
    }
}
