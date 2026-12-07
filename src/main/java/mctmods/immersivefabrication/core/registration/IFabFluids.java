package mctmods.immersivefabrication.core.registration;

import com.immersiveconvergence.api.fluid.ICBlockFluid;
import com.immersiveconvergence.api.fluid.ICFluids;

import mctmods.immersivefabrication.ImmersiveFabrication;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = ImmersiveFabrication.MODID)
public final class IFabFluids {
    public static final List<ICBlockFluid> BLOCKS = new ArrayList<>();
    public static Fluid creosote;
    public static Fluid biodiesel;
    public static Fluid cokeOvenGas;

    private IFabFluids() {}

    public static void register() {
        creosote = fluid("creosote", 1100, 3000, 40, 400, false);
        biodiesel = fluid("biodiesel", 789, 1000, 60, 200, false);
        cokeOvenGas = fluid("raw_coke_oven_gas", -700, 800, 100, 300, true);
    }

    private static Fluid fluid(String name, int density, int viscosity, int flammability, int fireSpread, boolean gaseous) {
        boolean fresh = !FluidRegistry.isFluidRegistered(name);
        Fluid fluid = ICFluids.register(ImmersiveFabrication.MODID, name, density, viscosity, gaseous);
        if (fresh) { BLOCKS.add(new ICBlockFluid(fluid, Material.WATER, ImmersiveFabrication.MODID, "fluid_" + name).setFlammability(flammability, fireSpread)); }
        return fluid;
    }

    @SubscribeEvent public static void onRegisterBlocks(RegistryEvent.Register<Block> event) {
        for (ICBlockFluid block : BLOCKS) { event.getRegistry().register(block.setRegistryName(ImmersiveFabrication.MODID, block.name)); }
    }
}
