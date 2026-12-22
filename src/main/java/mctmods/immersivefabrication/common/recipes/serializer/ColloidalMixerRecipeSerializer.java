package mctmods.immersivefabrication.common.recipes.serializer;

import mctmods.immersivefabrication.common.recipes.ColloidalMixerRecipe;
import mctmods.immersivefabrication.core.registration.IFabMultiblocks;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.immersiveconvergence.api.crafting.ICFluidTagInput;
import com.immersiveconvergence.api.crafting.ICIngredientWithSize;
import com.immersiveconvergence.api.crafting.ICRecipeSerializer;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nonnull;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.registries.ForgeRegistries;

public class ColloidalMixerRecipeSerializer extends ICRecipeSerializer<ColloidalMixerRecipe> {
    @Override public ItemStack getIcon() { return IFabMultiblocks.COLLOIDAL_MIXER.iconStack(); }

    @Override public ColloidalMixerRecipe readFromJson(ResourceLocation id, JsonObject json, ICondition.IContext context) {
        Ingredient key = Ingredient.fromJson(json.get("key"));
        List<ICIngredientWithSize> items = new ArrayList<>();
        JsonArray itemArray = GsonHelper.getAsJsonArray(json, "items", new JsonArray());
        for (JsonElement element : itemArray) {
            ICIngredientWithSize item = ICIngredientWithSize.deserialize(element);
            if (item.getCount() <= 0 || item.getCount() > ColloidalMixerRecipe.MAX_ITEM_AMOUNT) { throw new JsonParseException("Invalid colloidal mixer item amount"); }
            items.add(item);
        }
        List<ICFluidTagInput> fluids = new ArrayList<>();
        JsonArray fluidArray = GsonHelper.getAsJsonArray(json, "fluids");
        for (JsonElement element : fluidArray) {
            ICFluidTagInput fluid = ICFluidTagInput.deserialize(element);
            if (fluid.getAmount() <= 0 || fluid.getAmount() > ColloidalMixerRecipe.MAX_FLUID_AMOUNT) { throw new JsonParseException("Invalid colloidal mixer fluid amount"); }
            fluids.add(fluid);
        }
        if (items.size() > ColloidalMixerRecipe.MAX_ITEMS || fluids.isEmpty() || fluids.size() > ColloidalMixerRecipe.MAX_FLUIDS) { throw new JsonParseException("Invalid colloidal mixer input count"); }
        if (fluids.size() == ColloidalMixerRecipe.MAX_FLUIDS && GsonHelper.getAsString(fluidArray.get(0).getAsJsonObject(), "tag").equals(GsonHelper.getAsString(fluidArray.get(1).getAsJsonObject(), "tag"))) { throw new JsonParseException("Colloidal mixer input fluids must differ"); }
        ResourceLocation outputName = ResourceLocation.parse(GsonHelper.getAsString(json, "output"));
        Fluid output = ForgeRegistries.FLUIDS.getValue(outputName);
        if (output == null || output == Fluids.EMPTY) { throw new JsonParseException("Unknown colloidal mixer output fluid " + outputName); }
        int energy = GsonHelper.getAsInt(json, "energy");
        if (energy < 0 || energy > ColloidalMixerRecipe.MAX_ENERGY) { throw new JsonParseException("Invalid colloidal mixer energy"); }
        return new ColloidalMixerRecipe(id, key, items, fluids, output, energy);
    }

    @Override public ColloidalMixerRecipe fromNetwork(@Nonnull ResourceLocation id, @Nonnull FriendlyByteBuf buffer) {
        Ingredient key = Ingredient.fromNetwork(buffer);
        int itemCount = buffer.readVarInt();
        List<ICIngredientWithSize> items = new ArrayList<>(itemCount);
        for (int i = 0; i < itemCount; i++) { items.add(ICIngredientWithSize.read(buffer)); }
        int fluidCount = buffer.readVarInt();
        List<ICFluidTagInput> fluids = new ArrayList<>(fluidCount);
        for (int i = 0; i < fluidCount; i++) { fluids.add(ICFluidTagInput.read(buffer)); }
        Fluid output = ForgeRegistries.FLUIDS.getValue(buffer.readResourceLocation());
        return new ColloidalMixerRecipe(id, key, items, fluids, output, buffer.readVarInt());
    }

    @Override public void toNetwork(@Nonnull FriendlyByteBuf buffer, ColloidalMixerRecipe recipe) {
        CraftingHelper.write(buffer, recipe.getKey());
        buffer.writeVarInt(recipe.getItemInputs().size());
        for (ICIngredientWithSize item : recipe.getItemInputs()) { item.write(buffer); }
        buffer.writeVarInt(recipe.getFluidInputs().size());
        for (ICFluidTagInput fluid : recipe.getFluidInputs()) { fluid.write(buffer); }
        buffer.writeResourceLocation(Objects.requireNonNull(ForgeRegistries.FLUIDS.getKey(recipe.getOutput())));
        buffer.writeVarInt(recipe.getBaseEnergy());
    }
}
