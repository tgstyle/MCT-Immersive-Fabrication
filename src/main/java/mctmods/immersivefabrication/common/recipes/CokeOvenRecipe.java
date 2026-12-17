package mctmods.immersivefabrication.common.recipes;

import mctmods.immersivefabrication.common.multiblocks.stone.logic.CokeOvenLogic;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidStack;
import java.util.List;
import javax.annotation.Nullable;

public final class CokeOvenRecipe {
    private final Ingredient input;
    private final ItemStack output;
    private final FluidStack gas;
    private final FluidStack flue;
    private final int ticks;

    private CokeOvenRecipe(Ingredient input, ItemStack output, FluidStack gas, FluidStack flue, int ticks) {
        this.input = input;
        this.output = output;
        this.gas = gas;
        this.flue = flue;
        this.ticks = ticks;
    }

    public static List<CokeOvenRecipe> all() {
        Fluid flueFluid = CokeOvenLogic.flueGas();
        FluidStack flue = flueFluid == Fluids.EMPTY ? FluidStack.EMPTY : new FluidStack(flueFluid, CokeOvenLogic.COOK_UNITS / CokeOvenLogic.FLUE_BURN_TICKS_PER_MB);
        return List.of(new CokeOvenRecipe(Ingredient.of(Tags.Items.STORAGE_BLOCKS_COAL), CokeOvenLogic.cokeBlock(), new FluidStack(CokeOvenLogic.coalGas(), CokeOvenLogic.GAS_PER_BLOCK), flue, CokeOvenLogic.COOK_UNITS));
    }

    public Ingredient getInput() { return input; }

    public ItemStack getOutput() { return output.copy(); }

    public FluidStack getGas() { return gas.copy(); }

    @Nullable public FluidStack getFlue() { return flue.isEmpty() ? null : flue.copy(); }

    public int getTicks() { return ticks; }
}
