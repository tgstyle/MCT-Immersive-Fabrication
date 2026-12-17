package mctmods.immersivefabrication.core.registration;

import mctmods.immersivefabrication.ImmersiveFabrication;

import com.immersiveconvergence.api.util.ICPacks;
import net.minecraft.server.packs.PackType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.AddPackFindersEvent;

public final class IFabWiresPack {
    public static final String FOLDER = "wires_data";

    private IFabWiresPack() {}

    public static void register(IEventBus bus) { bus.addListener(IFabWiresPack::addPack); }

    private static void addPack(AddPackFindersEvent event) {
        ICPacks.addBuiltIn(event, ImmersiveFabrication.MODID, FOLDER, ImmersiveFabrication.MODID + ":" + FOLDER, "IFab wires data", PackType.SERVER_DATA);
    }
}
