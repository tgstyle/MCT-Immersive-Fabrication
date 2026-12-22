package mctmods.immersivefabrication.core.registration;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.recipes.ColloidalMixerRecipe;
import mctmods.immersivefabrication.common.recipes.serializer.ColloidalMixerRecipeSerializer;

import com.immersiveconvergence.api.crafting.ICRecipeType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class IFabRecipeTypes {
    private static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, ImmersiveFabrication.MODID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, ImmersiveFabrication.MODID);
    public static final ICRecipeType<ColloidalMixerRecipe> COLLOIDAL_MIXER = ICRecipeType.register(TYPES, "colloidal_mixer", ColloidalMixerRecipe.class);

    static { ColloidalMixerRecipe.SERIALIZER = SERIALIZERS.register("colloidal_mixer", ColloidalMixerRecipeSerializer::new); }

    private IFabRecipeTypes() {}

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        SERIALIZERS.register(bus);
    }
}
