package mctmods.immersivefabrication.client.manual;

import mctmods.immersivefabrication.core.registration.IFabItems;

import com.immersiveconvergence.api.manual.ICManual;

import net.minecraft.world.item.ItemStack;

public final class IFabManualGeneral {
    private IFabManualGeneral() {}

    public static void register() {
        ICManual.addEntry("ifabIntro", IFabManual.CAT_IFAB, ICManual.text("ifabIntro0"));
        ICManual.addEntry("ifabHammer", IFabManual.CAT_IFAB, ICManual.crafting("ifabHammer0", new ItemStack(IFabItems.HAMMER.get())), ICManual.text("ifabHammer1"));
        ICManual.addEntry("ifabCutters", IFabManual.CAT_IFAB, ICManual.crafting("ifabCutters0", new ItemStack(IFabItems.CUTTERS.get())), ICManual.text("ifabCutters1"));
        ICManual.addEntry("ifabScrewdriver", IFabManual.CAT_IFAB, ICManual.crafting("ifabScrewdriver0", new ItemStack(IFabItems.SCREWDRIVER.get())), ICManual.text("ifabScrewdriver1"));
        ICManual.addEntry("ifabOres", IFabManual.CAT_IFAB, ICManual.text("ifabOres0"));
        ICManual.addEntry("ifabMaterials", IFabManual.CAT_IFAB, ICManual.text("ifabMaterials0"), ICManual.text("ifabMaterials1"));
        ICManual.addEntry("ifabFlax", IFabManual.CAT_IFAB, ICManual.text("ifabFlax0"), ICManual.text("ifabFlax1"));
        ICManual.addEntry("ifabDecoration", IFabManual.CAT_IFAB, ICManual.text("ifabDecoration0"), ICManual.text("ifabDecoration1"));
    }
}
