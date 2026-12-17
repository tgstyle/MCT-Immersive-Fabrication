package mctmods.immersivefabrication.common.recipes;

import mctmods.immersivefabrication.common.multiblocks.stone.logic.CokeOvenLogic;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public final class CokeOvenRecipe {
    private final Ingredient input;
    private final ItemStack output;
    private final FluidStack gas;
    private final FluidStack flue;
    private final int ticks;

    private CokeOvenRecipe(Ingredient input, ItemStack output, FluidStack gas, @Nullable FluidStack flue, int ticks) {
        this.input = input;
        this.output = output;
        this.gas = gas;
        this.flue = flue;
        this.ticks = ticks;
    }

    public static List<CokeOvenRecipe> all() {
        Fluid flueFluid = CokeOvenLogic.flueGas();
        FluidStack flue = flueFluid == Fluids.EMPTY ? null : new FluidStack(flueFluid, CokeOvenLogic.COOK_UNITS / CokeOvenLogic.FLUE_BURN_TICKS_PER_MB);
        return Collections.singletonList(new CokeOvenRecipe(Ingredient.of(CokeOvenLogic.COAL_BLOCK), CokeOvenLogic.cokeBlock(), new FluidStack(CokeOvenLogic.coalGas(), CokeOvenLogic.GAS_PER_BLOCK), flue, CokeOvenLogic.COOK_UNITS));
    }

    public Ingredient getInput() { return input; }

    public ItemStack getOutput() { return output.copy(); }

    public FluidStack getGas() { return gas.copy(); }

    @Nullable public FluidStack getFlue() { return flue == null ? null : flue.copy(); }

    public int getTicks() { return ticks; }
}
