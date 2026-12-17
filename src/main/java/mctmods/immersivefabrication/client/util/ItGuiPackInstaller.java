package mctmods.immersivefabrication.client.util;

import mctmods.immersivefabrication.ImmersiveFabrication;

import com.immersiveconvergence.api.util.ICPacks;
import net.minecraft.server.packs.PackType;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.fml.ModList;

public final class ItGuiPackInstaller {
    private static final String IT_MOD_ID = "immersivetechnology";
    private static final String PACK_ID = "ifab_it_gui";

    private ItGuiPackInstaller() {}

    public static void install(AddPackFindersEvent event) {
        if (!ModList.get().isLoaded(IT_MOD_ID)) { return; }
        ICPacks.addBuiltIn(event, ImmersiveFabrication.MODID, "ifab_it_pack", PACK_ID, "ImmersiveFabrication IT GUI", PackType.CLIENT_RESOURCES);
    }
}
