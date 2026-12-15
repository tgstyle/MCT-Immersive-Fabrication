package mctmods.immersivefabrication.client.manual;

import mctmods.immersivefabrication.common.multiblocks.stone.CokeOvenMultiblock;
import mctmods.immersivefabrication.common.multiblocks.stone.ReverberatoryMultiblock;
import mctmods.immersivefabrication.common.multiblocks.stone.TarStillMultiblock;
import mctmods.immersivefabrication.core.registration.IFabBlocks;

import com.immersiveconvergence.api.manual.ICManual;

import net.minecraft.world.item.ItemStack;

public final class IFabManualMachines {
    private IFabManualMachines() {}

    public static void register() {
        ICManual.addEntry("ifabCokeOven", IFabManual.CAT_MACHINES,
                ICManual.multiblock("ifabCokeOven0", CokeOvenMultiblock.INSTANCE),
                ICManual.text("ifabCokeOven1"),
                ICManual.text("ifabCokeOven2"),
                ICManual.text("ifabCokeOven3"));
        ICManual.addEntry("ifabReverberatoryFurnace", IFabManual.CAT_MACHINES,
                ICManual.multiblock("ifabReverberatoryFurnace0", ReverberatoryMultiblock.INSTANCE),
                ICManual.text("ifabReverberatoryFurnace1"),
                ICManual.text("ifabReverberatoryFurnace2"),
                ICManual.text("ifabReverberatoryFurnace3"));
        ICManual.addEntry("ifabTarStill", IFabManual.CAT_MACHINES,
                ICManual.multiblock("ifabTarStill0", TarStillMultiblock.INSTANCE),
                ICManual.text("ifabTarStill1"),
                ICManual.text("ifabTarStill2"));
        ICManual.addEntry("ifabIndustrialPump", IFabManual.CAT_MACHINES,
                ICManual.crafting("ifabIndustrialPump0", new ItemStack(IFabBlocks.INDUSTRIAL_PUMP.get())),
                ICManual.text("ifabIndustrialPump1"),
                ICManual.text("ifabIndustrialPump2"),
                ICManual.text("ifabIndustrialPump3"));
        ICManual.addEntry("ifabFluidPipes", IFabManual.CAT_MACHINES,
                ICManual.crafting("ifabFluidPipes0", new ItemStack(IFabBlocks.FLUID_PIPE.get())),
                ICManual.text("ifabFluidPipes1"));
        ICManual.addEntry("ifabFluidOutlet", IFabManual.CAT_MACHINES, ICManual.crafting("ifabFluidOutlet0", new ItemStack(IFabBlocks.ENTRIES.get("fluid_placer").get())));
        ICManual.addEntry("ifabHeatingElement", IFabManual.CAT_MACHINES,
                ICManual.crafting("ifabHeatingElement0", new ItemStack(IFabBlocks.HEATING_ELEMENT.get())),
                ICManual.text("ifabHeatingElement1"));
    }
}
