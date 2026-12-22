package mctmods.immersivefabrication.client.integration.jei;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.client.gui.CokeOvenScreen;
import mctmods.immersivefabrication.client.gui.ColloidalMixerScreen;
import mctmods.immersivefabrication.client.gui.ReverberatoryFurnaceScreen;
import mctmods.immersivefabrication.client.gui.TarStillScreen;
import mctmods.immersivefabrication.client.integration.jei.category.CokeOvenCategory;
import mctmods.immersivefabrication.client.integration.jei.category.ColloidalMixerCategory;
import mctmods.immersivefabrication.client.integration.jei.category.ReverberatoryCategory;
import mctmods.immersivefabrication.client.integration.jei.category.TarStillCategory;
import mctmods.immersivefabrication.common.recipes.CokeOvenRecipe;
import mctmods.immersivefabrication.common.recipes.ColloidalMixerRecipe;
import mctmods.immersivefabrication.common.recipes.ReverberatoryRecipes;
import mctmods.immersivefabrication.common.recipes.TarStillRecipe;
import mctmods.immersivefabrication.core.registration.IFabMultiblocks;

import com.immersiveconvergence.api.integration.jei.JeiGuiHandlers;
import java.util.List;
import javax.annotation.Nonnull;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

@SuppressWarnings("unused") @JeiPlugin public class IFabJEIPlugin implements IModPlugin {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "main");

    @Override @Nonnull public ResourceLocation getPluginUid() { return ID; }

    @Override public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper helper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new CokeOvenCategory(helper), new TarStillCategory(helper), new ReverberatoryCategory(helper), new ColloidalMixerCategory(helper));
    }

    @Override public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(IFabJEIRecipeTypes.COKE_OVEN, CokeOvenRecipe.all());
        registration.addRecipes(IFabJEIRecipeTypes.TAR_STILL, TarStillRecipe.all());
        Level level = Minecraft.getInstance().level;
        if (level != null) {
            registration.addRecipes(IFabJEIRecipeTypes.REVERBERATORY, ReverberatoryRecipes.all(level));
            registration.addRecipes(IFabJEIRecipeTypes.COLLOIDAL_MIXER, ColloidalMixerRecipe.all(level));
        }
    }

    @Override public void registerRecipeCatalysts(@Nonnull IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(IFabMultiblocks.COKE_OVEN.iconStack(), IFabJEIRecipeTypes.COKE_OVEN);
        registration.addRecipeCatalyst(IFabMultiblocks.TAR_STILL.iconStack(), IFabJEIRecipeTypes.TAR_STILL);
        registration.addRecipeCatalyst(IFabMultiblocks.REVERBERATORY.iconStack(), IFabJEIRecipeTypes.REVERBERATORY);
        registration.addRecipeCatalyst(IFabMultiblocks.COLLOIDAL_MIXER.iconStack(), IFabJEIRecipeTypes.COLLOIDAL_MIXER);
    }

    @Override public void registerGuiHandlers(@Nonnull IGuiHandlerRegistration registration) {
        JeiGuiHandlers.register(registration, CokeOvenScreen.class, gui -> List.of(JeiGuiHandlers.clickableArea(new Rect2i(80, 42, 16, 22), IFabJEIRecipeTypes.COKE_OVEN)));
        JeiGuiHandlers.register(registration, TarStillScreen.class, gui -> List.of(JeiGuiHandlers.clickableArea(new Rect2i(80, 34, 21, 16), IFabJEIRecipeTypes.TAR_STILL)));
        JeiGuiHandlers.register(registration, ReverberatoryFurnaceScreen.class, gui -> List.of(JeiGuiHandlers.clickableArea(new Rect2i(76, 35, 21, 16), IFabJEIRecipeTypes.REVERBERATORY)));
        JeiGuiHandlers.register(registration, ColloidalMixerScreen.class, gui -> List.of(JeiGuiHandlers.clickableArea(new Rect2i(9, 117, 158, 9), IFabJEIRecipeTypes.COLLOIDAL_MIXER)));
    }
}
