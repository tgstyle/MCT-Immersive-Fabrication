package mctmods.immersivefabrication.common.recipes;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.recipes.serializer.ColloidalMixerRecipeSerializer;
import mctmods.immersivefabrication.core.registration.IFabRecipeTypes;

import com.immersiveconvergence.api.crafting.ICCachedRecipeList;
import com.immersiveconvergence.api.crafting.ICIngredientWithSize;
import com.immersiveconvergence.api.crafting.ICMultiblockRecipe;
import com.immersiveconvergence.api.crafting.ICRecipeSerializer;
import com.immersiveconvergence.api.crafting.ICTagOutput;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ColloidalMixerRecipe extends ICMultiblockRecipe {
    public static final int MAX_ITEMS = 8;
    public static final int MAX_FLUIDS = 2;
    public static final int MAX_ENERGY = 1600000;
    public static final int MAX_ITEM_AMOUNT = 64;
    public static final int MAX_FLUID_AMOUNT = 8000;
    public static final int OUTPUT_AMOUNT = 1000;
    public static final int TIME = 800;
    public static DeferredHolder<RecipeSerializer<?>, ColloidalMixerRecipeSerializer> SERIALIZER;
    public static final ICCachedRecipeList<ColloidalMixerRecipe> RECIPES = new ICCachedRecipeList<>(IFabRecipeTypes.COLLOIDAL_MIXER);
    private static volatile Accepted accepted;
    private final Ingredient key;
    private final Fluid output;

    public ColloidalMixerRecipe(Ingredient key, List<ICIngredientWithSize> items, List<SizedFluidIngredient> fluids, Fluid output, int energy) {
        super(ICTagOutput.EMPTY, IFabRecipeTypes.COLLOIDAL_MIXER, TIME, energy);
        this.key = key;
        this.output = output;
        setInputListWithSizes(items);
        this.fluidInputList = List.copyOf(fluids);
        this.fluidOutputList = List.of(new FluidStack(output, OUTPUT_AMOUNT));
    }

    @Override protected ICRecipeSerializer<?> getICSerializer() { return SERIALIZER.get(); }

    public static List<ColloidalMixerRecipe> all(Level level) {
        List<RecipeHolder<ColloidalMixerRecipe>> source = RECIPES.getRecipes(level);
        Accepted cached = accepted;
        if (cached != null && cached.source == source) { return cached.list; }
        List<RecipeHolder<ColloidalMixerRecipe>> sorted = new ArrayList<>(source);
        sorted.sort(Comparator.comparing(RecipeHolder::id));
        List<ColloidalMixerRecipe> list = new ArrayList<>(sorted.size());
        for (RecipeHolder<ColloidalMixerRecipe> holder : sorted) {
            ColloidalMixerRecipe recipe = holder.value();
            if (Arrays.stream(recipe.key.getItems()).anyMatch(stack -> list.stream().anyMatch(other -> other.key.test(stack)))) {
                ImmersiveFabrication.LOGGER.warn("Colloidal mixer recipe {} rejected, its key is already used", holder.id());
                continue;
            }
            list.add(recipe);
        }
        List<ColloidalMixerRecipe> result = Collections.unmodifiableList(list);
        accepted = new Accepted(source, result);
        return result;
    }

    @Nullable public static ColloidalMixerRecipe byKey(@Nullable Level level, ItemStack stack) {
        if (level == null || stack.isEmpty()) { return null; }
        for (ColloidalMixerRecipe recipe : all(level)) {
            if (recipe.key.test(stack)) { return recipe; }
        }
        return null;
    }

    public Ingredient getKey() { return key; }

    public Fluid getOutput() { return output; }

    public ItemStack getExample(int item) {
        ItemStack[] stacks = getItemInputs().get(item).getMatchingStacks();
        return stacks.length == 0 ? ItemStack.EMPTY : stacks[0];
    }

    public boolean usesFluid(FluidStack fluid) { return getFluidInputs().stream().anyMatch(input -> input.ingredient().test(fluid)); }

    public boolean accepts(ItemStack stack, List<ItemStack> others) {
        for (ICIngredientWithSize item : getItemInputs()) {
            if (item.testIgnoringSize(stack) && others.stream().noneMatch(item::testIgnoringSize)) { return true; }
        }
        return false;
    }

    public int allot(List<ItemStack> slots, int buckets, int[] take) {
        for (int i = 0; i < getItemInputs().size(); i++) {
            ICIngredientWithSize item = getItemInputs().get(i);
            int need = item.getCount() * buckets;
            for (int slot = 0; slot < slots.size() && need > 0; slot++) {
                ItemStack stack = slots.get(slot);
                if (stack.isEmpty() || !item.testIgnoringSize(stack)) { continue; }
                int amount = Math.min(need, stack.getCount() - take[slot]);
                take[slot] += amount;
                need -= amount;
            }
            if (need > 0) { return i; }
        }
        return -1;
    }

    private record Accepted(List<RecipeHolder<ColloidalMixerRecipe>> source, List<ColloidalMixerRecipe> list) {}
}
