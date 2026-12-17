package mctmods.immersivefabrication.common.recipes;

import com.immersiveconvergence.api.ICIntegration;
import com.immersiveconvergence.api.crafting.ICFurnaceRecipe;
import com.immersiveconvergence.api.util.ICOreDict;
import net.minecraft.item.ItemStack;
import java.util.ArrayList;
import java.util.List;

public final class ReverberatoryIERecipes {
    private static final String ORES = "Ores";
    private static final String ALLOYING = "Alloying";

    private ReverberatoryIERecipes() {}

    public static List<ReverberatoryRecipe> build() {
        List<ReverberatoryRecipe> rows = new ArrayList<>();
        for (ICFurnaceRecipe recipe : ICIntegration.furnaceRecipes()) {
            if (recipe.input.size != 1) { continue; }
            if (recipe.additiveCount == 0 && (recipe.specialType == null || ORES.equals(recipe.specialType))) { addSingle(rows, recipe); }
            else if (recipe.additiveCount == 1 && recipe.additive != null && recipe.additive.size == 1 && (recipe.specialType == null || ALLOYING.equals(recipe.specialType))) { addAlloy(rows, recipe.input, recipe.additive, recipe.output); }
        }
        return rows;
    }

    private static void addSingle(List<ReverberatoryRecipe> rows, ICFurnaceRecipe recipe) {
        ItemStack example = recipe.input.example;
        if (example.isEmpty() || recipe.output.isEmpty() || contains(rows, example, ItemStack.EMPTY)) { return; }
        boolean ore = ORES.equals(recipe.specialType);
        ItemStack ingot = recipe.output.copy();
        if (ore) { ingot.setCount(Math.max(1, ingot.getCount() / 2)); }
        rows.add(ReverberatoryRecipe.single(recipe.input.matcher, ICOreDict.singleStacks(recipe.input.stacks), ingot, ore ? recipe.slag : ItemStack.EMPTY));
    }

    private static void addAlloy(List<ReverberatoryRecipe> rows, ICFurnaceRecipe.Input inputA, ICFurnaceRecipe.Input inputB, ItemStack output) {
        if (inputA.example.isEmpty() || inputB.example.isEmpty() || output.isEmpty() || contains(rows, inputA.example, inputB.example)) { return; }
        rows.add(ReverberatoryRecipe.alloy(inputA.matcher, ICOreDict.singleStacks(inputA.stacks), inputB.matcher, ICOreDict.singleStacks(inputB.stacks), output));
    }

    private static boolean contains(List<ReverberatoryRecipe> rows, ItemStack a, ItemStack b) {
        for (ReverberatoryRecipe row : rows) {
            if (b.isEmpty() ? !row.isAlloy() && row.matchesA(a) : row.isAlloy() && (row.matchesA(a) && row.matchesB(b) || row.matchesA(b) && row.matchesB(a))) { return true; }
        }
        return false;
    }
}
