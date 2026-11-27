package mctmods.immersivefabrication.client.util;

import mctmods.immersivefabrication.ImmersiveFabrication;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.resource.PathPackResources;

public final class ItGuiPackInstaller {
    private static final String IT_MOD_ID = "immersivetechnology";
    private static final String PACK_ID = "ifab_it_gui";

    private ItGuiPackInstaller() {}

    public static void install(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES || !ModList.get().isLoaded(IT_MOD_ID)) { return; }
        var modFile = ModList.get().getModFileById(ImmersiveFabrication.MODID).getFile();
        event.addRepositorySource(consumer -> {
            Pack pack = Pack.readMetaAndCreate(PACK_ID, Component.literal("ImmersiveFabrication IT GUI"), true, id -> new PathPackResources(id, true, modFile.findResource("ifab_it_pack")), PackType.CLIENT_RESOURCES, Pack.Position.TOP, PackSource.BUILT_IN);
            if (pack != null) { consumer.accept(pack); }
        });
    }
}
