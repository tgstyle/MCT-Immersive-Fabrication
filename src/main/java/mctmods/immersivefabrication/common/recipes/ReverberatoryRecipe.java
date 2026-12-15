package mctmods.immersivefabrication.common.recipes;

import net.minecraft.item.ItemStack;

import java.util.function.Predicate;

public final class ReverberatoryRecipe {
    private final ItemStack ingot;
    private final ItemStack slag;
    private final Predicate<ItemStack> inputA;
    private final Predicate<ItemStack> inputB;
    private final boolean furnaceOnly;

    private ReverberatoryRecipe(Predicate<ItemStack> inputA, Predicate<ItemStack> inputB, ItemStack ingot, ItemStack slag, boolean furnaceOnly) {
        this.inputA = inputA;
        this.inputB = inputB;
        this.ingot = ingot.copy();
        this.slag = slag.copy();
        this.furnaceOnly = furnaceOnly;
    }

    public static ReverberatoryRecipe single(Predicate<ItemStack> input, ItemStack ingot, ItemStack slag) { return new ReverberatoryRecipe(input, null, ingot, slag, false); }

    public static ReverberatoryRecipe smelting(Predicate<ItemStack> input, ItemStack output, ItemStack slag) { return new ReverberatoryRecipe(input, null, output, slag, true); }

    public static ReverberatoryRecipe alloy(Predicate<ItemStack> inputA, Predicate<ItemStack> inputB, ItemStack ingot) { return new ReverberatoryRecipe(inputA, inputB, ingot, ItemStack.EMPTY, false); }

    public ItemStack getIngot() { return ingot.copy(); }

    public boolean isFurnaceOnly() { return furnaceOnly; }

    public ItemStack getSlag() { return slag.copy(); }

    public boolean isAlloy() { return inputB != null; }

    public boolean matchesA(ItemStack stack) { return !stack.isEmpty() && inputA.test(stack); }

    public boolean matchesB(ItemStack stack) { return inputB != null && !stack.isEmpty() && inputB.test(stack); }

    public boolean matchesInput(ItemStack stack) { return matchesA(stack) || matchesB(stack); }
}
