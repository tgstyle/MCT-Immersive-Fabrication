package mctmods.immersivefabrication.data.generators.recipes;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.recipes.ColloidalMixerRecipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.immersiveconvergence.api.crafting.ICFluidTagInput;
import com.immersiveconvergence.api.crafting.ICIngredientWithSize;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeSerializer;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

public final class ColloidalMixerRecipes extends RecipeBase {
    private static final String FOLDER = "colloidal_mixer";

    public ColloidalMixerRecipes(Consumer<FinishedRecipe> out) { super(out); }

    public void build() {
        sink().accept(new Mix(id(FOLDER, "concrete"), List.of(new ICIngredientWithSize(tag("sand"), 4), new ICIngredientWithSize(tag("gravel"), 2), new ICIngredientWithSize(vanilla(Items.CLAY_BALL), 2)), new ICFluidTagInput(FluidTags.WATER, 1000), ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "concrete"), 6400));
    }

    private record Mix(ResourceLocation recipeId, List<ICIngredientWithSize> items, ICFluidTagInput fluid, ResourceLocation output, int energy) implements FinishedRecipe {
        @Override public void serializeRecipeData(@Nonnull JsonObject json) {
            json.add("key", vanilla(Items.CLAY_BALL).toJson());
            JsonArray itemArray = new JsonArray();
            for (ICIngredientWithSize item : items) { itemArray.add(item.serialize()); }
            json.add("items", itemArray);
            JsonArray fluidArray = new JsonArray();
            fluidArray.add(fluid.serialize());
            json.add("fluids", fluidArray);
            json.addProperty("output", output.toString());
            json.addProperty("energy", energy);
        }

        @Override @Nonnull public ResourceLocation getId() { return recipeId; }

        @Override @Nonnull public RecipeSerializer<?> getType() { return ColloidalMixerRecipe.SERIALIZER.get(); }

        @Override @Nullable public JsonObject serializeAdvancement() { return null; }

        @Override @Nullable public ResourceLocation getAdvancementId() { return null; }
    }
}
