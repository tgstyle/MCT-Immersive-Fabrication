package mctmods.immersivefabrication.client.integration.jei.colloidalmixer;

import mctmods.immersivefabrication.common.recipes.ColloidalMixerRecipe;
import mctmods.immersivefabrication.common.tileentities.TileEntityColloidalMixerMaster;

import com.immersiveconvergence.api.crafting.ICIngredient;
import com.immersiveconvergence.client.integration.jei.ICTimeText;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class ColloidalMixerWrapper implements IRecipeWrapper {
    private static final int TEXT_CENTER_X = 29;
    private static final int TIME_Y = 12;
    private static final int ENERGY_Y = 48;
    private static final int TEXT_COLOR = 0x8B8B8B;
    private static final int LOCK_X = 139;
    private static final int LOCK_Y = 62;
    private final ColloidalMixerRecipe recipe;
    private final IDrawable lock;

    public ColloidalMixerWrapper(ColloidalMixerRecipe recipe, @Nullable IDrawable lock) {
        this.recipe = recipe;
        this.lock = lock;
    }

    @Override public void getIngredients(@Nonnull IIngredients ingredients) {
        List<List<ItemStack>> items = new ArrayList<>();
        items.add(recipe.getKey().getStackList());
        for (ICIngredient item : recipe.getItems()) { items.add(sized(item)); }
        ingredients.setInputLists(VanillaTypes.ITEM, items);
        ingredients.setInputs(VanillaTypes.FLUID, recipe.getFluids());
        ingredients.setOutput(VanillaTypes.FLUID, new FluidStack(recipe.getOutput(), TileEntityColloidalMixerMaster.BUCKET));
    }

    private static List<ItemStack> sized(ICIngredient item) {
        List<ItemStack> stacks = new ArrayList<>();
        for (ItemStack stack : item.getStackList()) {
            ItemStack copy = stack.copy();
            copy.setCount(item.inputSize);
            stacks.add(copy);
        }
        return stacks;
    }

    @Override public void drawInfo(@Nonnull Minecraft minecraft, int recipeWidth, int recipeHeight, int mouseX, int mouseY) {
        if (lock != null) {
            GlStateManager.color(1f, 1f, 1f, 1f);
            lock.draw(minecraft, LOCK_X, LOCK_Y);
        }
        ICTimeText.drawTimeText(minecraft, TileEntityColloidalMixerMaster.BATCH_TICKS, centered(minecraft, ICTimeText.getTimeText(TileEntityColloidalMixerMaster.BATCH_TICKS)), TIME_Y);
        String energy = recipe.getEnergy() + " RF";
        minecraft.fontRenderer.drawString(energy, centered(minecraft, energy), ENERGY_Y, TEXT_COLOR, true);
    }

    private static int centered(Minecraft minecraft, String text) { return TEXT_CENTER_X - minecraft.fontRenderer.getStringWidth(text) / 2; }
}
