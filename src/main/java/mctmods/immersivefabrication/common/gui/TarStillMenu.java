package mctmods.immersivefabrication.common.gui;

import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblocks;
import mctmods.immersivefabrication.common.multiblocks.stone.tarstill.TarStillRules;
import mctmods.immersivefabrication.common.multiblocks.stone.tarstill.logic.TarStillLogic;

import com.immersiveconvergence.api.gui.BaseContainerMenu;
import com.immersiveconvergence.api.gui.MenuSyncData;
import com.immersiveconvergence.api.gui.ModSlot;
import com.immersiveconvergence.api.util.MarkableFluidTank;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import javax.annotation.Nullable;

public class TarStillMenu extends BaseContainerMenu {
    private final MarkableFluidTank gas;
    private final MarkableFluidTank creosote;
    private int burn;
    private int burnMax;
    private int progress;
    private int paused;

    public static TarStillMenu makeServer(MenuType<TarStillMenu> type, int id, Inventory invPlayer, BaseContainerMenu.MultiblockMenuContext<TarStillLogic.State> ctx) {
        TarStillLogic.State state = ctx.mbContext().getState();
        return new TarStillMenu(BaseContainerMenu.multiblockCtx(type, id, ctx), invPlayer, state.getSlots(), state.getGas(), state.getCreosote(), state);
    }

    public static TarStillMenu makeClient(MenuType<TarStillMenu> type, int id, Inventory invPlayer) {
        return new TarStillMenu(BaseContainerMenu.clientCtx(type, id), invPlayer, new StoneMultiblocks.Slots(NonNullList.withSize(TarStillRules.SLOTS, ItemStack.EMPTY), () -> {}, TarStillLogic::validSlot), new MarkableFluidTank(TarStillRules.TANK, v -> {}), new MarkableFluidTank(TarStillRules.TANK, v -> {}), null);
    }

    protected TarStillMenu(BaseContainerMenu.MenuContext ctx, Inventory inventoryPlayer, IItemHandler slots, MarkableFluidTank gas, MarkableFluidTank creosote, @Nullable TarStillLogic.State state) {
        super(ctx);
        this.gas = gas;
        this.creosote = creosote;
        addSlot(new ModSlot.Fuel(slots, TarStillRules.FUEL_SLOT, 39, 41));
        addSlot(new ModSlot.FluidContainer(slots, TarStillRules.BUCKET_IN, 151, 17, 0));
        addSlot(new ModSlot.Output(slots, TarStillRules.BUCKET_OUT, 151, 50));
        ownSlotCount = TarStillRules.SLOTS;
        addPlayerInventorySlots(inventoryPlayer);
        addGenericData(MenuSyncData.fluid(gas));
        addGenericData(MenuSyncData.fluid(creosote));
        addGenericData(MenuSyncData.int32(() -> state != null ? state.getCooking().burn() : burn, i -> burn = i));
        addGenericData(MenuSyncData.int32(() -> state != null ? state.getCooking().burnMax() : burnMax, i -> burnMax = i));
        addGenericData(MenuSyncData.int32(() -> state != null ? state.getCooking().progress() : progress, i -> progress = i));
        addGenericData(MenuSyncData.int32(() -> state != null ? (state.getCooking().paused() ? 1 : 0) : paused, i -> paused = i));
    }

    public MarkableFluidTank getGas() { return gas; }

    public MarkableFluidTank getCreosote() { return creosote; }

    public int getBurn() { return burn; }

    public int getBurnMax() { return burnMax; }

    public int getProgress() { return progress; }
}
