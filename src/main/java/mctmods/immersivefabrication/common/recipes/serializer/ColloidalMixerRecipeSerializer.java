package mctmods.immersivefabrication.common.recipes.serializer;

import mctmods.immersivefabrication.common.recipes.ColloidalMixerRecipe;
import mctmods.immersivefabrication.core.registration.IFabMultiblocks;

import com.immersiveconvergence.api.crafting.ICIngredientWithSize;
import com.immersiveconvergence.api.crafting.ICRecipeSerializer;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import malte0811.dualcodecs.DualMapCodec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public class ColloidalMixerRecipeSerializer extends ICRecipeSerializer<ColloidalMixerRecipe> {
    private static final Codec<ICIngredientWithSize> ITEM_CODEC = ICIngredientWithSize.CODEC.validate(item -> item.getCount() > 0 && item.getCount() <= ColloidalMixerRecipe.MAX_ITEM_AMOUNT ? DataResult.success(item) : DataResult.error(() -> "Invalid colloidal mixer item amount"));
    private static final Codec<SizedFluidIngredient> FLUID_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            FluidIngredient.MAP_CODEC_NONEMPTY.forGetter(SizedFluidIngredient::ingredient),
            Codec.INT.validate(amount -> amount > 0 && amount <= ColloidalMixerRecipe.MAX_FLUID_AMOUNT ? DataResult.success(amount) : DataResult.error(() -> "Invalid colloidal mixer fluid amount")).fieldOf("amount").forGetter(SizedFluidIngredient::amount)
    ).apply(instance, SizedFluidIngredient::new));
    private static final Codec<Fluid> OUTPUT_CODEC = ResourceLocation.CODEC.comapFlatMap(
            name -> BuiltInRegistries.FLUID.getOptional(name).filter(fluid -> fluid != Fluids.EMPTY).map(DataResult::success).orElseGet(() -> DataResult.error(() -> "Unknown colloidal mixer output fluid " + name)),
            BuiltInRegistries.FLUID::getKey);
    private static final MapCodec<ColloidalMixerRecipe> MAP_CODEC = RecordCodecBuilder.<ColloidalMixerRecipe>mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("key").forGetter(ColloidalMixerRecipe::getKey),
            ITEM_CODEC.listOf().optionalFieldOf("items", List.of()).forGetter(ColloidalMixerRecipe::getItemInputs),
            FLUID_CODEC.listOf().fieldOf("fluids").forGetter(ColloidalMixerRecipe::getFluidInputs),
            OUTPUT_CODEC.fieldOf("output").forGetter(ColloidalMixerRecipe::getOutput),
            Codec.INT.validate(energy -> energy >= 0 && energy <= ColloidalMixerRecipe.MAX_ENERGY ? DataResult.success(energy) : DataResult.error(() -> "Invalid colloidal mixer energy")).fieldOf("energy").forGetter(ColloidalMixerRecipe::getBaseEnergy)
    ).apply(instance, ColloidalMixerRecipe::new)).validate(ColloidalMixerRecipeSerializer::checkInputs);
    private static final StreamCodec<RegistryFriendlyByteBuf, ColloidalMixerRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, ColloidalMixerRecipe::getKey,
            ICIngredientWithSize.STREAM_CODEC.apply(ByteBufCodecs.list()), ColloidalMixerRecipe::getItemInputs,
            SizedFluidIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()), ColloidalMixerRecipe::getFluidInputs,
            ByteBufCodecs.registry(Registries.FLUID), ColloidalMixerRecipe::getOutput,
            ByteBufCodecs.VAR_INT, ColloidalMixerRecipe::getBaseEnergy,
            ColloidalMixerRecipe::new
    );
    private static final DualMapCodec<RegistryFriendlyByteBuf, ColloidalMixerRecipe> CODECS = new DualMapCodec<>(MAP_CODEC, STREAM_CODEC);

    @Override public ItemStack getIcon() { return IFabMultiblocks.COLLOIDAL_MIXER.iconStack(); }

    @Override protected DualMapCodec<RegistryFriendlyByteBuf, ColloidalMixerRecipe> codecs() { return CODECS; }

    private static DataResult<ColloidalMixerRecipe> checkInputs(ColloidalMixerRecipe recipe) {
        List<SizedFluidIngredient> fluids = recipe.getFluidInputs();
        if (recipe.getItemInputs().size() > ColloidalMixerRecipe.MAX_ITEMS || fluids.isEmpty() || fluids.size() > ColloidalMixerRecipe.MAX_FLUIDS) { return DataResult.error(() -> "Invalid colloidal mixer input count"); }
        if (fluids.size() == ColloidalMixerRecipe.MAX_FLUIDS && fluids.get(0).ingredient().equals(fluids.get(1).ingredient())) { return DataResult.error(() -> "Colloidal mixer input fluids must differ"); }
        return DataResult.success(recipe);
    }
}
