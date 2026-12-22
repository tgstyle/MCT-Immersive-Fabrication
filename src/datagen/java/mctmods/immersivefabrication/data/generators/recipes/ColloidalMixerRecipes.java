package mctmods.immersivefabrication.data.generators.recipes;

import mctmods.immersivefabrication.common.recipes.ColloidalMixerRecipe;
import mctmods.immersivefabrication.core.registration.IFabFluids;

import com.immersiveconvergence.api.crafting.ICIngredientWithSize;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import java.util.List;

public final class ColloidalMixerRecipes extends RecipeBase {
    private static final String FOLDER = "colloidal_mixer";

    public ColloidalMixerRecipes(JsonRecipeOutput json, RecipeOutput out) { super(json, out); }

    public void build() {
        Fluid concrete = IFabFluids.CONCRETE.getStill();
        List<ICIngredientWithSize> items = List.of(new ICIngredientWithSize(tag("sands"), 4), new ICIngredientWithSize(tag("gravels"), 2), new ICIngredientWithSize(vanilla(Items.CLAY_BALL), 2));
        out.accept(id(FOLDER, "concrete"), new ColloidalMixerRecipe(vanilla(Items.CLAY_BALL), items, List.of(SizedFluidIngredient.of(FluidTags.WATER, 1000)), concrete, 6400), null);
    }
}
