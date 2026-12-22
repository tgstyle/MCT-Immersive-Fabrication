package mctmods.immersivefabrication.core.registration;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.gui.CokeOvenMenu;
import mctmods.immersivefabrication.common.gui.ColloidalMixerMenu;
import mctmods.immersivefabrication.common.multiblocks.metal.logic.ColloidalMixerLogic;
import mctmods.immersivefabrication.common.gui.ReverberatoryFurnaceMenu;
import mctmods.immersivefabrication.common.gui.TarStillMenu;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.CokeOvenLogic;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.ReverberatoryFurnaceLogic;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.TarStillLogic;

import com.immersiveconvergence.api.gui.ArgContainer;
import com.immersiveconvergence.api.gui.MultiblockContainer;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class IFabMenuTypes {
    public static final DeferredRegister<MenuType<?>> REGISTER = DeferredRegister.create(ForgeRegistries.MENU_TYPES, ImmersiveFabrication.MODID);
    public static final MultiblockContainer<CokeOvenLogic.State, CokeOvenMenu> COKE_OVEN = new MultiblockContainer<>(ArgContainer.registerType(REGISTER, "coke_oven", (type, id, inv, buffer) -> CokeOvenMenu.makeClient(type, id, inv)), CokeOvenMenu::makeServer);
    public static final MultiblockContainer<TarStillLogic.State, TarStillMenu> TAR_STILL = new MultiblockContainer<>(ArgContainer.registerType(REGISTER, "tar_still", (type, id, inv, buffer) -> TarStillMenu.makeClient(type, id, inv)), TarStillMenu::makeServer);
    public static final MultiblockContainer<ReverberatoryFurnaceLogic.State, ReverberatoryFurnaceMenu> REVERBERATORY = new MultiblockContainer<>(ArgContainer.registerType(REGISTER, "reverberatory", (type, id, inv, buffer) -> ReverberatoryFurnaceMenu.makeClient(type, id, inv)), ReverberatoryFurnaceMenu::makeServer);
    public static final MultiblockContainer<ColloidalMixerLogic.State, ColloidalMixerMenu> COLLOIDAL_MIXER = new MultiblockContainer<>(ArgContainer.registerType(REGISTER, "colloidal_mixer", (type, id, inv, buffer) -> ColloidalMixerMenu.makeClient(type, id, inv)), ColloidalMixerMenu::makeServer);

    private IFabMenuTypes() {}

    public static void register(IEventBus bus) { REGISTER.register(bus); }
}
