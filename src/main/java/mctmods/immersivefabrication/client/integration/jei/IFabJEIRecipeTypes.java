package mctmods.immersivefabrication.client.integration.jei;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.recipes.CokeOvenRecipe;
import mctmods.immersivefabrication.common.recipes.ColloidalMixerRecipe;
import mctmods.immersivefabrication.common.recipes.ReverberatoryRecipe;
import mctmods.immersivefabrication.common.recipes.TarStillRecipe;

import mezz.jei.api.recipe.RecipeType;

public final class IFabJEIRecipeTypes {
    public static final RecipeType<CokeOvenRecipe> COKE_OVEN = RecipeType.create(ImmersiveFabrication.MODID, "coke_oven", CokeOvenRecipe.class);
    public static final RecipeType<TarStillRecipe> TAR_STILL = RecipeType.create(ImmersiveFabrication.MODID, "tar_still", TarStillRecipe.class);
    public static final RecipeType<ReverberatoryRecipe> REVERBERATORY = RecipeType.create(ImmersiveFabrication.MODID, "reverberatory_furnace", ReverberatoryRecipe.class);

    public static final RecipeType<ColloidalMixerRecipe> COLLOIDAL_MIXER = RecipeType.create(ImmersiveFabrication.MODID, "colloidal_mixer", ColloidalMixerRecipe.class);

    private IFabJEIRecipeTypes() {}
}
