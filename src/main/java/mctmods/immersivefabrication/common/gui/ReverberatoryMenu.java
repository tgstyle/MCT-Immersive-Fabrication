package mctmods.immersivefabrication.common.gui;

import mctmods.immersivefabrication.common.multiblocks.stone.ReverberatoryMode;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblocks;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.ReverberatoryLogic;
import mctmods.immersivefabrication.common.recipes.ReverberatoryRecipes;

import com.immersiveconvergence.api.gui.BaseContainerMenu;
import com.immersiveconvergence.api.gui.MenuSyncData;
import com.immersiveconvergence.api.gui.ModSlot;
import java.util.function.BiPredicate;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandler;

public class ReverberatoryMenu extends BaseContainerMenu {
    public static final int MODE_BUTTON = 0;
    public static final int OUTPUT_BUTTON = 1;
    private final ReverberatoryLogic.State state;
    private int fill;
    private int burn;
    private int burnMax;
    private int mode = ReverberatoryMode.AUTOMATIC.ordinal();
    private int blockMode;

    public static ReverberatoryMenu makeServer(MenuType<ReverberatoryMenu> type, int id, Inventory invPlayer, BaseContainerMenu.MultiblockMenuContext<ReverberatoryLogic.State> ctx) {
        ReverberatoryLogic.State state = ctx.mbContext().getState();
        return new ReverberatoryMenu(BaseContainerMenu.multiblockCtx(type, id, ctx), invPlayer, new StoneMultiblocks.Slots(state.getInventory(), state::changed, validSlots(invPlayer.player.level())), state);
    }

    public static ReverberatoryMenu makeClient(MenuType<ReverberatoryMenu> type, int id, Inventory invPlayer) {
        return new ReverberatoryMenu(BaseContainerMenu.clientCtx(type, id), invPlayer, new StoneMultiblocks.Slots(NonNullList.withSize(ReverberatoryLogic.SLOTS, ItemStack.EMPTY), () -> {}, validSlots(invPlayer.player.level())), null);
    }

    protected ReverberatoryMenu(BaseContainerMenu.MenuContext ctx, Inventory inventoryPlayer, IItemHandler slots, @Nullable ReverberatoryLogic.State state) {
        super(ctx);
        this.state = state;
        addSlot(new ModSlot.Fuel(slots, ReverberatoryLogic.FUEL_SLOT, 44, 53));
        addSlot(new ModSlot.Fuel(slots, ReverberatoryLogic.INPUT_A, 30, 17));
        addSlot(new ModSlot.Fuel(slots, ReverberatoryLogic.INPUT_B, 58, 17));
        addSlot(new ModSlot.Output(slots, ReverberatoryLogic.SLAG_SLOT, 114, 53));
        addSlot(new ModSlot.Output(slots, ReverberatoryLogic.PRODUCT_SLOT, 100, 17));
        addSlot(new ModSlot.Output(slots, ReverberatoryLogic.LEFTOVER_SLOT, 128, 17));
        ownSlotCount = ReverberatoryLogic.SLOTS;
        addPlayerInventorySlots(inventoryPlayer);
        addGenericData(MenuSyncData.int32(() -> state != null ? state.getFill() : fill, i -> fill = i));
        addGenericData(MenuSyncData.int32(() -> state != null ? state.getBurn() : burn, i -> burn = i));
        addGenericData(MenuSyncData.int32(() -> state != null ? state.getBurnMax() : burnMax, i -> burnMax = i));
        addGenericData(MenuSyncData.int32(() -> state != null ? state.getShownMode().ordinal() : mode, i -> mode = i));
        addGenericData(MenuSyncData.int32(() -> state != null ? (state.isShownBlockMode() ? 1 : 0) : blockMode, i -> blockMode = i));
    }

    @Override public boolean clickMenuButton(@Nonnull Player player, int id) {
        if (state == null || !stillValid(player)) { return false; }
        if (id == MODE_BUTTON) { state.nextMode(); }
        else if (id == OUTPUT_BUTTON) { state.toggleBlockMode(); }
        else { return false; }
        return true;
    }

    public int getFill() { return fill; }

    public int getBurn() { return burn; }

    public int getBurnMax() { return burnMax; }

    public ReverberatoryMode getMode() { return ReverberatoryMode.fromOrdinal(mode); }

    public boolean isBlockMode() { return blockMode != 0; }

    private static BiPredicate<Integer, ItemStack> validSlots(Level level) {
        return (slot, stack) -> switch (slot) {
            case ReverberatoryLogic.FUEL_SLOT -> ReverberatoryRecipes.isFuel(stack);
            case ReverberatoryLogic.INPUT_A, ReverberatoryLogic.INPUT_B -> ReverberatoryRecipes.isInput(level, stack);
            default -> false;
        };
    }
}
