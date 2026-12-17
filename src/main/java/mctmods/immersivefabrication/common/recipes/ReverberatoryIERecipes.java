package mctmods.immersivefabrication.common.recipes;

import com.immersiveconvergence.api.ICIntegration;
import com.immersiveconvergence.api.crafting.ICFurnaceRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import java.util.ArrayList;
import java.util.List;

public final class ReverberatoryIERecipes {
    private static final String ORES = "Ores";
    private static final String ALLOYING = "Alloying";

    private ReverberatoryIERecipes() {}

    public static List<ReverberatoryRecipe> build(Level level) {
        List<ReverberatoryRecipe> rows = new ArrayList<>();
        for (ICFurnaceRecipe recipe : ICIntegration.furnaceRecipes(level)) {
            if (recipe.input().size() != 1) { continue; }
            if (recipe.additiveCount() == 0 && (recipe.specialType() == null || ORES.equals(recipe.specialType()))) { addSingle(level, rows, recipe); }
            else if (recipe.additiveCount() == 1 && recipe.additive() != null && recipe.additive().size() == 1 && (recipe.specialType() == null || ALLOYING.equals(recipe.specialType()))) { addAlloy(level, rows, recipe.input(), recipe.additive(), recipe.output()); }
        }
        return rows;
    }

    private static void addSingle(Level level, List<ReverberatoryRecipe> rows, ICFurnaceRecipe recipe) {
        ItemStack example = recipe.input().example();
        if (example.isEmpty() || recipe.output().isEmpty() || contains(rows, example, ItemStack.EMPTY)) { return; }
        ItemStack ingot = recipe.output().copy();
        if (!recipe.slag().isEmpty()) { ingot.setCount(Math.max(1, ingot.getCount() / 2)); }
        rows.add(ReverberatoryRecipe.single(recipe.input().matcher(), ingot, recipe.slag().copy(), ReverberatoryRecipes.blockOf(level, ingot)));
    }

    private static void addAlloy(Level level, List<ReverberatoryRecipe> rows, ICFurnaceRecipe.Input inputA, ICFurnaceRecipe.Input inputB, ItemStack output) {
        if (inputA.example().isEmpty() || inputB.example().isEmpty() || output.isEmpty() || contains(rows, inputA.example(), inputB.example())) { return; }
        rows.add(ReverberatoryRecipe.alloy(inputA.matcher(), inputB.matcher(), output, ReverberatoryRecipes.blockOf(level, output)));
    }

    private static boolean contains(List<ReverberatoryRecipe> rows, ItemStack a, ItemStack b) {
        for (ReverberatoryRecipe row : rows) {
            if (b.isEmpty() ? !row.isAlloy() && row.matchesA(a) : row.isAlloy() && (row.matchesA(a) && row.matchesB(b) || row.matchesA(b) && row.matchesB(a))) { return true; }
        }
        return false;
    }
}
