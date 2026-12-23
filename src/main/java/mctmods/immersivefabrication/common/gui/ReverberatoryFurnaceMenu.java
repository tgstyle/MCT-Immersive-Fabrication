package mctmods.immersivefabrication.common.gui;

import mctmods.immersivefabrication.common.multiblocks.stone.logic.ReverberatoryFurnaceLogic;
import mctmods.immersivefabrication.common.multiblocks.stone.types.ReverberatoryFurnaceType;
import mctmods.immersivefabrication.common.recipes.ReverberatoryRecipes;

import com.immersiveconvergence.api.gui.BaseContainerMenu;
import com.immersiveconvergence.api.gui.MenuSyncData;
import com.immersiveconvergence.api.gui.ModSlot;
import com.immersiveconvergence.api.util.ConstrainedItemHandler;
import com.immersiveconvergence.api.util.ConstrainedItemHandler.IOConstraint;
import java.util.List;
import java.util.stream.IntStream;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandler;

public class ReverberatoryFurnaceMenu extends BaseContainerMenu {
    public static final int MODE_BUTTON = 0;
    public static final int OUTPUT_BUTTON = 1;
    private final ReverberatoryFurnaceLogic.State state;
    private int fill;
    private int burn;
    private int burnMax;
    private int mode = ReverberatoryFurnaceType.AUTOMATIC.ordinal();
    private int blockMode;

    public static ReverberatoryFurnaceMenu makeServer(MenuType<ReverberatoryFurnaceMenu> type, int id, Inventory invPlayer, BaseContainerMenu.MultiblockMenuContext<ReverberatoryFurnaceLogic.State> ctx) {
        ReverberatoryFurnaceLogic.State state = ctx.mbContext().getState();
        return new ReverberatoryFurnaceMenu(BaseContainerMenu.multiblockCtx(type, id, ctx), invPlayer, new ConstrainedItemHandler(state.getInventory(), slotConstraints(invPlayer.player.level()), ctx.mbContext()::markMasterDirty), state);
    }

    public static ReverberatoryFurnaceMenu makeClient(MenuType<ReverberatoryFurnaceMenu> type, int id, Inventory invPlayer) {
        return new ReverberatoryFurnaceMenu(BaseContainerMenu.clientCtx(type, id), invPlayer, new ConstrainedItemHandler(NonNullList.withSize(ReverberatoryFurnaceLogic.SLOTS, ItemStack.EMPTY), slotConstraints(invPlayer.player.level()), () -> {}), null);
    }

    protected ReverberatoryFurnaceMenu(BaseContainerMenu.MenuContext ctx, Inventory inventoryPlayer, IItemHandler slots, @Nullable ReverberatoryFurnaceLogic.State state) {
        super(ctx);
        this.state = state;
        addSlot(new ModSlot.Fuel(slots, ReverberatoryFurnaceLogic.FUEL_SLOT, 44, 53));
        addSlot(new ModSlot.Fuel(slots, ReverberatoryFurnaceLogic.INPUT_A, 30, 17));
        addSlot(new ModSlot.Fuel(slots, ReverberatoryFurnaceLogic.INPUT_B, 58, 17));
        addSlot(new ModSlot.Output(slots, ReverberatoryFurnaceLogic.SLAG_SLOT, 114, 53));
        addSlot(new ModSlot.Output(slots, ReverberatoryFurnaceLogic.PRODUCT_SLOT, 100, 17));
        addSlot(new ModSlot.Output(slots, ReverberatoryFurnaceLogic.LEFTOVER_SLOT, 128, 17));
        ownSlotCount = ReverberatoryFurnaceLogic.SLOTS;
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

    public ReverberatoryFurnaceType getMode() { return ReverberatoryFurnaceType.fromOrdinal(mode); }

    public boolean isBlockMode() { return blockMode != 0; }

    private static List<IOConstraint> slotConstraints(Level level) { return IntStream.range(0, ReverberatoryFurnaceLogic.SLOTS).mapToObj(slot -> IOConstraint.input(stack -> validSlot(level, slot, stack))).toList(); }

    private static boolean validSlot(Level level, int slot, ItemStack stack) {
        return switch (slot) {
            case ReverberatoryFurnaceLogic.FUEL_SLOT -> ReverberatoryRecipes.isFuel(stack);
            case ReverberatoryFurnaceLogic.INPUT_A, ReverberatoryFurnaceLogic.INPUT_B -> ReverberatoryRecipes.isInput(level, stack);
            default -> false;
        };
    }
}
