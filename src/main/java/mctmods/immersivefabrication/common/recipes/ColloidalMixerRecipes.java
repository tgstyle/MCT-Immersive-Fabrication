package mctmods.immersivefabrication.common.recipes;

import mctmods.immersivefabrication.ImmersiveFabrication;

import com.immersiveconvergence.api.crafting.ICIngredient;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;

public final class ColloidalMixerRecipes {
    private static final List<ColloidalMixerRecipe> RECIPES = new ArrayList<>();

    private ColloidalMixerRecipes() {}

    public static boolean register(ColloidalMixerRecipe recipe) {
        for (ItemStack key : recipe.getKey().getStackList()) {
            if (byKey(key) != null) {
                ImmersiveFabrication.LOGGER.warn("Colloidal mixer recipe rejected, its key is already used: {}", key);
                return false;
            }
        }
        RECIPES.add(recipe);
        return true;
    }

    @Nullable public static ColloidalMixerRecipe byKey(ItemStack stack) {
        if (stack.isEmpty()) { return null; }
        for (ColloidalMixerRecipe recipe : RECIPES) {
            if (recipe.matchesKey(stack)) { return recipe; }
        }
        return null;
    }

    public static List<ColloidalMixerRecipe> all() { return Collections.unmodifiableList(RECIPES); }

    public static void registerDefaults() {
        Fluid concrete = FluidRegistry.getFluid("concrete");
        if (concrete == null) {
            ImmersiveFabrication.LOGGER.warn("No concrete fluid, the colloidal mixer concrete recipe is not registered");
            return;
        }
        register(new ColloidalMixerRecipe(new ICIngredient(new ItemStack(Items.CLAY_BALL)), Arrays.asList(new ICIngredient("sand", 4), new ICIngredient("gravel", 2), new ICIngredient(new ItemStack(Items.CLAY_BALL, 2))), Collections.singletonList(new FluidStack(FluidRegistry.WATER, 1000)), concrete, 6400));
    }
}
