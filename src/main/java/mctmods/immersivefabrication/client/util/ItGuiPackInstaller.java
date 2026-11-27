package mctmods.immersivefabrication.client.util;

import mctmods.immersivefabrication.ImmersiveFabrication;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.AddPackFindersEvent;

public final class ItGuiPackInstaller {
    private static final String IT_MOD_ID = "immersivetechnology";
    private static final String PACK_PATH = "ifab_it_pack";

    private ItGuiPackInstaller() {}

    public static void install(AddPackFindersEvent event) {
        if (!ModList.get().isLoaded(IT_MOD_ID)) { return; }
        event.addPackFinders(ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, PACK_PATH), PackType.CLIENT_RESOURCES, Component.literal("ImmersiveFabrication IT GUI"), PackSource.BUILT_IN, true, Pack.Position.TOP);
    }
}
