package mctmods.immersivefabrication.common.recipes;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public record ReverberatoryRecipe(Ingredient ingredientA, Ingredient ingredientB, ItemStack ingot, ItemStack slag, ItemStack block, boolean furnaceOnly) {
    public ReverberatoryRecipe {
        ingot = ingot.copy();
        slag = slag.copy();
        block = block.copy();
    }

    public static ReverberatoryRecipe single(Ingredient input, ItemStack ingot, ItemStack slag, ItemStack block) { return new ReverberatoryRecipe(input, null, ingot, slag, block, false); }

    public static ReverberatoryRecipe smelting(Ingredient input, ItemStack output, ItemStack slag, ItemStack block) { return new ReverberatoryRecipe(input, null, output, slag, block, true); }

    public static ReverberatoryRecipe alloy(Ingredient inputA, Ingredient inputB, ItemStack ingot, ItemStack block) { return new ReverberatoryRecipe(inputA, inputB, ingot, ItemStack.EMPTY, block, false); }

    @Override public ItemStack ingot() { return ingot.copy(); }

    @Override public ItemStack slag() { return slag.copy(); }

    @Override public ItemStack block() { return block.copy(); }

    public boolean isAlloy() { return ingredientB != null; }

    public boolean matchesA(ItemStack stack) { return !stack.isEmpty() && ingredientA.test(stack); }

    public boolean matchesB(ItemStack stack) { return ingredientB != null && !stack.isEmpty() && ingredientB.test(stack); }

    public boolean matchesInput(ItemStack stack) { return matchesA(stack) || matchesB(stack); }
}
