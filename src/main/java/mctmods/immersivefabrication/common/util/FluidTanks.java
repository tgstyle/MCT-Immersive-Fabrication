package mctmods.immersivefabrication.common.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.templates.FluidTank;

public final class FluidTanks {
    private FluidTanks() {}

    public static void read(FluidTank tank, CompoundTag tag) { tank.setFluid(FluidStack.loadFluidStackFromNBT(tag)); }
}
