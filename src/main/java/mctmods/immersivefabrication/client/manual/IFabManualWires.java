package mctmods.immersivefabrication.client.manual;

import mctmods.immersivefabrication.core.registration.IFabBlocks;
import mctmods.immersivefabrication.core.registration.IFabItems;

import com.immersiveconvergence.api.manual.ICManual;

import net.minecraft.world.item.ItemStack;

public final class IFabManualWires {
    private IFabManualWires() {}

    public static void register() {
        ICManual.addEntry("ifabWires", IFabManual.CAT_WIRES, ICManual.crafting("ifabWires0", new ItemStack(IFabItems.coil("copper").get())), ICManual.text("ifabWires1"));
        ICManual.addEntry("ifabTerminals", IFabManual.CAT_WIRES, ICManual.crafting("ifabTerminals0", new ItemStack(IFabBlocks.TERMINAL_LV.get())), ICManual.text("ifabTerminals1"));
        ICManual.addEntry("ifabAnchor", IFabManual.CAT_WIRES, ICManual.crafting("ifabAnchor0", new ItemStack(IFabBlocks.ANCHOR.get())), ICManual.text("ifabAnchor1"));
        ICManual.addEntry("ifabTransformers", IFabManual.CAT_WIRES, ICManual.crafting("ifabTransformers0", new ItemStack(IFabBlocks.TRANSFORMER.get())), ICManual.text("ifabTransformers1"), ICManual.crafting("ifabTransformers2", new ItemStack(IFabBlocks.TRANSFORMER_HV.get())), ICManual.text("ifabTransformers3"));
    }
}
