package mctmods.immersivefabrication.core.registration;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.recipes.ColloidalMixerRecipe;
import mctmods.immersivefabrication.common.recipes.serializer.ColloidalMixerRecipeSerializer;

import com.immersiveconvergence.api.crafting.ICRecipeType;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class IFabRecipeTypes {
    private static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, ImmersiveFabrication.MODID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, ImmersiveFabrication.MODID);
    public static final ICRecipeType<ColloidalMixerRecipe> COLLOIDAL_MIXER = ICRecipeType.register(TYPES, "colloidal_mixer", ColloidalMixerRecipe.class);

    static { ColloidalMixerRecipe.SERIALIZER = SERIALIZERS.register("colloidal_mixer", ColloidalMixerRecipeSerializer::new); }

    private IFabRecipeTypes() {}

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        SERIALIZERS.register(bus);
    }
}
