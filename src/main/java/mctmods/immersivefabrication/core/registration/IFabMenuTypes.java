package mctmods.immersivefabrication.core.registration;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.gui.CokeOvenMenu;
import mctmods.immersivefabrication.common.gui.ReverberatoryMenu;
import mctmods.immersivefabrication.common.gui.TarStillMenu;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.CokeOvenLogic;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.ReverberatoryLogic;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.TarStillLogic;

import com.immersiveconvergence.api.gui.ArgContainer;
import com.immersiveconvergence.api.gui.BaseContainerMenu;
import com.immersiveconvergence.api.multiblock.blocks.env.IMultiblockContext;
import com.immersiveconvergence.api.multiblock.blocks.logic.IMultiblockState;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class IFabMenuTypes {
    public static final DeferredRegister<MenuType<?>> REGISTER = DeferredRegister.create(ForgeRegistries.MENU_TYPES, ImmersiveFabrication.MODID);
    public static final MultiblockContainer<CokeOvenLogic.State, CokeOvenMenu> COKE_OVEN = new MultiblockContainer<>(ArgContainer.registerType(REGISTER, "coke_oven", (type, id, inv, buffer) -> CokeOvenMenu.makeClient(type, id, inv)), CokeOvenMenu::makeServer);
    public static final MultiblockContainer<TarStillLogic.State, TarStillMenu> TAR_STILL = new MultiblockContainer<>(ArgContainer.registerType(REGISTER, "tar_still", (type, id, inv, buffer) -> TarStillMenu.makeClient(type, id, inv)), TarStillMenu::makeServer);
    public static final MultiblockContainer<ReverberatoryLogic.State, ReverberatoryMenu> REVERBERATORY = new MultiblockContainer<>(ArgContainer.registerType(REGISTER, "reverberatory", (type, id, inv, buffer) -> ReverberatoryMenu.makeClient(type, id, inv)), ReverberatoryMenu::makeServer);

    private IFabMenuTypes() {}

    public static void register(IEventBus bus) { REGISTER.register(bus); }

    public static class MultiblockContainer<S extends IMultiblockState, C extends BaseContainerMenu> extends ArgContainer<BaseContainerMenu.MultiblockMenuContext<S>, C> {
        private MultiblockContainer(Supplier<MenuType<C>> type, ArgContainer.IArgContainerConstructor<BaseContainerMenu.MultiblockMenuContext<S>, C> factory) { super(type, factory); }

        public MenuProvider provide(IMultiblockContext<S> ctx, BlockPos relativeClicked) { return this.provide(new BaseContainerMenu.MultiblockMenuContext<>(ctx, ctx.getLevel().toAbsolute(relativeClicked))); }
    }
}
