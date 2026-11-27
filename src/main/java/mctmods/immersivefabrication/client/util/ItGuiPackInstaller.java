package mctmods.immersivefabrication.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResourcePack;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;

import java.util.List;

public final class ItGuiPackInstaller {
    private ItGuiPackInstaller() {}

    public static void install() {
        List<IResourcePack> packs = ObfuscationReflectionHelper.getPrivateValue(Minecraft.class, Minecraft.getMinecraft(), "field_110449_ao");
        packs.add(new ItGuiResourcePack());
    }
}
