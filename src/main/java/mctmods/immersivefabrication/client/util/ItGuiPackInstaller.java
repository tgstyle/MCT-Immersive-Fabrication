package mctmods.immersivefabrication.client.util;

import com.immersiveconvergence.client.OverridesResourcePack;

public final class ItGuiPackInstaller {
    private ItGuiPackInstaller() {}

    public static void install() { OverridesResourcePack.addDefaultPack(new ItGuiResourcePack()); }
}
