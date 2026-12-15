package mctmods.immersivefabrication.common.recipes;

import net.minecraft.item.ItemStack;

import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

public final class ReverberatoryRecipe {
    private final ItemStack ingot;
    private final ItemStack slag;
    private final Predicate<ItemStack> inputA;
    private final Predicate<ItemStack> inputB;
    private final boolean furnaceOnly;
    private final List<ItemStack> inputsA;
    private final List<ItemStack> inputsB;

    private ReverberatoryRecipe(Predicate<ItemStack> inputA, List<ItemStack> inputsA, Predicate<ItemStack> inputB, List<ItemStack> inputsB, ItemStack ingot, ItemStack slag, boolean furnaceOnly) {
        this.inputA = inputA;
        this.inputsA = inputsA;
        this.inputB = inputB;
        this.inputsB = inputsB;
        this.ingot = ingot.copy();
        this.slag = slag.copy();
        this.furnaceOnly = furnaceOnly;
    }

    public static ReverberatoryRecipe single(Predicate<ItemStack> input, List<ItemStack> inputs, ItemStack ingot, ItemStack slag) { return new ReverberatoryRecipe(input, inputs, null, Collections.emptyList(), ingot, slag, false); }

    public static ReverberatoryRecipe smelting(Predicate<ItemStack> input, List<ItemStack> inputs, ItemStack output, ItemStack slag) { return new ReverberatoryRecipe(input, inputs, null, Collections.emptyList(), output, slag, true); }

    public static ReverberatoryRecipe alloy(Predicate<ItemStack> inputA, List<ItemStack> inputsA, Predicate<ItemStack> inputB, List<ItemStack> inputsB, ItemStack ingot) { return new ReverberatoryRecipe(inputA, inputsA, inputB, inputsB, ingot, ItemStack.EMPTY, false); }

    public List<ItemStack> getInputsA() { return inputsA; }

    public List<ItemStack> getInputsB() { return inputsB; }

    public ItemStack getIngot() { return ingot.copy(); }

    public boolean isFurnaceOnly() { return furnaceOnly; }

    public ItemStack getSlag() { return slag.copy(); }

    public boolean isAlloy() { return inputB != null; }

    public boolean matchesA(ItemStack stack) { return !stack.isEmpty() && inputA.test(stack); }

    public boolean matchesB(ItemStack stack) { return inputB != null && !stack.isEmpty() && inputB.test(stack); }

    public boolean matchesInput(ItemStack stack) { return matchesA(stack) || matchesB(stack); }
}
