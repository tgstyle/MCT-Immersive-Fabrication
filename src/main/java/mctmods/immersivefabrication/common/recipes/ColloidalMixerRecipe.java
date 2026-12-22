package mctmods.immersivefabrication.common.recipes;

import com.immersiveconvergence.api.crafting.ICIngredient;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ColloidalMixerRecipe {
    public static final int MAX_ITEMS = 8;
    public static final int MAX_FLUIDS = 2;
    public static final int MAX_ENERGY = 1600000;
    private static final int MAX_ITEM_AMOUNT = 64;
    private static final int MAX_FLUID_AMOUNT = 8000;
    private final String id;
    private final ICIngredient key;
    private final List<ICIngredient> items;
    private final List<FluidStack> fluids;
    private final Fluid output;
    private final int energy;

    public ColloidalMixerRecipe(String id, ICIngredient key, List<ICIngredient> items, List<FluidStack> fluids, Fluid output, int energy) {
        if (id == null || id.isEmpty() || key == null || !FluidRegistry.isFluidRegistered(output) || items.size() > MAX_ITEMS || fluids.isEmpty() || fluids.size() > MAX_FLUIDS || energy < 0 || energy > MAX_ENERGY) { throw new IllegalArgumentException("Invalid colloidal mixer recipe"); }
        for (ICIngredient item : items) {
            if (item.inputSize <= 0 || item.inputSize > MAX_ITEM_AMOUNT) { throw new IllegalArgumentException("Invalid colloidal mixer item amount"); }
        }
        for (FluidStack fluid : fluids) {
            if (fluid == null || fluid.amount <= 0 || fluid.amount > MAX_FLUID_AMOUNT) { throw new IllegalArgumentException("Invalid colloidal mixer fluid amount"); }
        }
        if (fluids.size() == MAX_FLUIDS && fluids.get(0).getFluid() == fluids.get(1).getFluid()) { throw new IllegalArgumentException("Colloidal mixer input fluids must differ"); }
        this.id = id;
        this.key = key;
        this.items = Collections.unmodifiableList(new ArrayList<>(items));
        this.fluids = Collections.unmodifiableList(new ArrayList<>(fluids));
        this.output = output;
        this.energy = energy;
    }

    public String getId() { return id; }

    public ICIngredient getKey() { return key; }

    public List<ICIngredient> getItems() { return items; }

    public List<FluidStack> getFluids() { return fluids; }

    public Fluid getOutput() { return output; }

    public int getEnergy() { return energy; }

    public ItemStack getExample(int item) {
        ItemStack example = items.get(item).getExampleStack().copy();
        if (example.getMetadata() == OreDictionary.WILDCARD_VALUE) { example.setItemDamage(0); }
        return example;
    }

    public boolean usesFluid(Fluid fluid) {
        for (FluidStack input : fluids) {
            if (input.getFluid() == fluid) { return true; }
        }
        return false;
    }

    public boolean accepts(ItemStack stack, List<ItemStack> others) {
        for (ICIngredient item : items) {
            if (item.matchesItemStackIgnoringSize(stack) && others.stream().noneMatch(item::matchesItemStackIgnoringSize)) { return true; }
        }
        return false;
    }

    public int allot(List<ItemStack> slots, int buckets, int[] take) {
        for (int i = 0; i < items.size(); i++) {
            ICIngredient item = items.get(i);
            int need = item.inputSize * buckets;
            for (int slot = 0; slot < slots.size() && need > 0; slot++) {
                ItemStack stack = slots.get(slot);
                if (!item.matchesItemStackIgnoringSize(stack)) { continue; }
                int amount = Math.min(need, stack.getCount() - take[slot]);
                take[slot] += amount;
                need -= amount;
            }
            if (need > 0) { return i; }
        }
        return -1;
    }
}
