package mctmods.immersivefabrication.common.recipes;

import mctmods.immersivefabrication.common.multiblocks.stone.logic.CokeOvenLogic;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.TarStillLogic;
import mctmods.immersivefabrication.core.registration.IFabFluids;

import net.minecraftforge.fluids.FluidStack;
import java.util.Collections;
import java.util.List;

public final class TarStillRecipe {
    private final FluidStack gas;
    private final FluidStack creosote;
    private final int ticks;

    private TarStillRecipe(FluidStack gas, FluidStack creosote, int ticks) {
        this.gas = gas;
        this.creosote = creosote;
        this.ticks = ticks;
    }

    public static List<TarStillRecipe> all() {
        return Collections.singletonList(new TarStillRecipe(new FluidStack(CokeOvenLogic.coalGas(), TarStillLogic.GAS_PER_CYCLE), new FluidStack(IFabFluids.CREOSOTE.getStillGetter().get(), TarStillLogic.CREOSOTE_HALF_PER_CYCLE / 2), TarStillLogic.CYCLE_TICKS));
    }

    public FluidStack getGas() { return gas.copy(); }

    public FluidStack getCreosote() { return creosote.copy(); }

    public int getTicks() { return ticks; }
}
