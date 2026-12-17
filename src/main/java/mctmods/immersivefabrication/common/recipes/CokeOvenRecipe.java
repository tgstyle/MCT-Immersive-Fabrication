package mctmods.immersivefabrication.common.recipes;

import mctmods.immersivefabrication.common.tileentities.TileEntityCokeOvenMaster;
import mctmods.immersivefabrication.core.registration.IFabFluids;

import com.immersiveconvergence.api.util.ICOreDict;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;

public final class CokeOvenRecipe {
    private final List<ItemStack> inputs;
    private final ItemStack output;
    private final FluidStack gas;
    private final FluidStack flue;
    private final int ticks;

    private CokeOvenRecipe(List<ItemStack> inputs, ItemStack output, FluidStack gas, @Nullable FluidStack flue, int ticks) {
        this.inputs = inputs;
        this.output = output;
        this.gas = gas;
        this.flue = flue;
        this.ticks = ticks;
    }

    public static List<CokeOvenRecipe> all() {
        Fluid flueFluid = FluidRegistry.isFluidRegistered(TileEntityCokeOvenMaster.FLUE_GAS) ? FluidRegistry.getFluid(TileEntityCokeOvenMaster.FLUE_GAS) : null;
        FluidStack flue = flueFluid == null ? null : new FluidStack(flueFluid, TileEntityCokeOvenMaster.COOK_UNITS / TileEntityCokeOvenMaster.FLUE_BURN_TICKS_PER_MB);
        return Collections.singletonList(new CokeOvenRecipe(ICOreDict.oreStacks(TileEntityCokeOvenMaster.COAL_BLOCK_ORE), TileEntityCokeOvenMaster.cokeBlock(), new FluidStack(IFabFluids.coalGas, TileEntityCokeOvenMaster.GAS_PER_BLOCK), flue, TileEntityCokeOvenMaster.COOK_UNITS));
    }

    public List<ItemStack> getInputs() { return inputs; }

    public ItemStack getOutput() { return output.copy(); }

    public FluidStack getGas() { return gas.copy(); }

    @Nullable public FluidStack getFlue() { return flue == null ? null : flue.copy(); }

    public int getTicks() { return ticks; }
}
