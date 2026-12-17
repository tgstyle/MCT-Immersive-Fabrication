package mctmods.immersivefabrication.client.util;

import mctmods.immersivefabrication.ImmersiveFabrication;

import com.immersiveconvergence.api.util.ICPacks;
import net.minecraft.server.packs.PackType;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.AddPackFindersEvent;

public final class ItGuiPackInstaller {
    private static final String IT_MOD_ID = "immersivetechnology";
    private static final String PACK_PATH = "ifab_it_pack";

    private ItGuiPackInstaller() {}

    public static void install(AddPackFindersEvent event) {
        if (!ModList.get().isLoaded(IT_MOD_ID)) { return; }
        ICPacks.addBuiltIn(event, ImmersiveFabrication.MODID, PACK_PATH, "ImmersiveFabrication IT GUI", PackType.CLIENT_RESOURCES);
    }
}
