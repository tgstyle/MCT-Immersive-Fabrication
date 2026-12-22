package mctmods.immersivefabrication.common.recipes;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.core.registration.IFabRecipeTypes;

import com.immersiveconvergence.api.crafting.ICCachedRecipeList;
import com.immersiveconvergence.api.crafting.ICFluidTagInput;
import com.immersiveconvergence.api.crafting.ICIngredientWithSize;
import com.immersiveconvergence.api.crafting.ICMultiblockRecipe;
import com.immersiveconvergence.api.crafting.ICRecipeSerializer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.RegistryObject;

public class ColloidalMixerRecipe extends ICMultiblockRecipe {
    public static final int MAX_ITEMS = 8;
    public static final int MAX_FLUIDS = 2;
    public static final int MAX_ENERGY = 1600000;
    public static final int MAX_ITEM_AMOUNT = 64;
    public static final int MAX_FLUID_AMOUNT = 8000;
    public static final int OUTPUT_AMOUNT = 1000;
    public static final int TIME = 800;
    public static RegistryObject<ICRecipeSerializer<ColloidalMixerRecipe>> SERIALIZER;
    public static final ICCachedRecipeList<ColloidalMixerRecipe> RECIPES = new ICCachedRecipeList<>(IFabRecipeTypes.COLLOIDAL_MIXER);
    private static volatile Accepted accepted;
    private final Ingredient key;
    private final Fluid output;

    public ColloidalMixerRecipe(ResourceLocation id, Ingredient key, List<ICIngredientWithSize> items, List<ICFluidTagInput> fluids, Fluid output, int energy) {
        super(IFabRecipeTypes.COLLOIDAL_MIXER, id, TIME, energy);
        this.key = key;
        this.output = output;
        setInputListWithSizes(items);
        this.fluidInputList = List.copyOf(fluids);
        this.fluidOutputList = List.of(new FluidStack(output, OUTPUT_AMOUNT));
    }

    @Override protected ICRecipeSerializer<?> getICSerializer() { return SERIALIZER.get(); }

    public static List<ColloidalMixerRecipe> all(Level level) {
        Collection<ColloidalMixerRecipe> source = RECIPES.getRecipes(level);
        Accepted cached = accepted;
        if (cached != null && cached.source == source) { return cached.list; }
        List<ColloidalMixerRecipe> sorted = new ArrayList<>(source);
        sorted.sort(Comparator.comparing(ColloidalMixerRecipe::getId));
        List<ColloidalMixerRecipe> list = new ArrayList<>(sorted.size());
        for (ColloidalMixerRecipe recipe : sorted) {
            if (Arrays.stream(recipe.key.getItems()).anyMatch(stack -> list.stream().anyMatch(other -> other.key.test(stack)))) {
                ImmersiveFabrication.LOGGER.warn("Colloidal mixer recipe {} rejected, its key is already used", recipe.getId());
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

    public boolean usesFluid(FluidStack fluid) { return getFluidInputs().stream().anyMatch(input -> input.testIgnoringAmount(fluid)); }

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

    private record Accepted(Collection<ColloidalMixerRecipe> source, List<ColloidalMixerRecipe> list) {}
}
