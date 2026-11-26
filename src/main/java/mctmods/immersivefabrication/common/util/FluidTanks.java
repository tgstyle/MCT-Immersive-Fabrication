package mctmods.immersivefabrication.common.util;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public final class FluidTanks {
    private FluidTanks() {}

    public static void read(FluidTank tank, HolderLookup.Provider provider, CompoundTag tag) { tank.setFluid(FluidStack.parseOptional(provider, tag)); }
}
