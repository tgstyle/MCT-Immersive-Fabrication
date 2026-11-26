package mctmods.immersivefabrication.common.util;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;

public final class FluidTanks {
    private FluidTanks() {}

    public static void read(FluidTank tank, NBTTagCompound tag) { tank.setFluid(FluidStack.loadFluidStackFromNBT(tag)); }
}
