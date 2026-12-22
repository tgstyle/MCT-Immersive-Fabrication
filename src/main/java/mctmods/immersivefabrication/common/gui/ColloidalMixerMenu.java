package mctmods.immersivefabrication.common.gui;

import mctmods.immersivefabrication.common.multiblocks.metal.logic.ColloidalMixerLogic;
import mctmods.immersivefabrication.common.multiblocks.metal.logic.ColloidalMixerStatus;
import mctmods.immersivefabrication.common.recipes.ColloidalMixerRecipe;
import mctmods.immersivefabrication.common.util.StoneMultiblocks;

import com.immersiveconvergence.api.energy.ICEnergyStorage;
import com.immersiveconvergence.api.gui.BaseContainerMenu;
import com.immersiveconvergence.api.gui.MenuSyncData;
import com.immersiveconvergence.api.gui.MenuSyncSerializers;
import com.immersiveconvergence.api.gui.ModSlot;
import com.immersiveconvergence.api.util.MarkableFluidTank;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.registries.ForgeRegistries;

public class ColloidalMixerMenu extends BaseContainerMenu {
    public static final int CLEAR_BUTTON = 0;
    public static final int FIRST_RECIPE_BUTTON = 1;
    private static final int INGREDIENT_X = 53;
    private static final int INGREDIENT_Y = 15;
    private static final int INGREDIENT_COLUMNS = 4;
    private static final int INGREDIENT_PITCH_X = 18;
    private static final int INGREDIENT_PITCH_Y = 23;
    private static final int PLAYER_X = 8;
    private static final int PLAYER_Y = 140;
    private static final int HOTBAR_Y = PLAYER_Y + 58;
    private static final int PITCH = 18;
    @Nullable private final ColloidalMixerLogic.State state;
    private final Level level;
    private int picked = -1;
    private boolean spreadOpen;
    private final MarkableFluidTank tank1;
    private final MarkableFluidTank tank2;
    private final MarkableFluidTank vessel;
    private final ICEnergyStorage energy;
    private int progress;
    private int status = ColloidalMixerStatus.NO_KEY.ordinal();
    private int secondTankLocked;
    private ItemStack statusItem = ItemStack.EMPTY;
    private FluidStack statusFluid = FluidStack.EMPTY;
    private FluidStack batchOutput = FluidStack.EMPTY;
    private FluidStack batchInput = FluidStack.EMPTY;

    public static ColloidalMixerMenu makeServer(MenuType<ColloidalMixerMenu> type, int id, Inventory invPlayer, BaseContainerMenu.MultiblockMenuContext<ColloidalMixerLogic.State> ctx) {
        ColloidalMixerLogic.State state = ctx.mbContext().getState();
        return new ColloidalMixerMenu(BaseContainerMenu.multiblockCtx(type, id, ctx), invPlayer, menu -> state.getSlots(), state.getTank1(), state.getTank2(), state.getVessel(), state.getEnergy(), state);
    }

    public static ColloidalMixerMenu makeClient(MenuType<ColloidalMixerMenu> type, int id, Inventory invPlayer) {
        NonNullList<ItemStack> inventory = NonNullList.withSize(ColloidalMixerLogic.INGREDIENT_SLOTS, ItemStack.EMPTY);
        Function<ColloidalMixerMenu, IItemHandler> items = menu -> new StoneMultiblocks.Slots(inventory, () -> {}, (slot, stack) -> ColloidalMixerLogic.validSlot(menu.getPickedRecipe(), inventory, slot, stack));
        return new ColloidalMixerMenu(BaseContainerMenu.clientCtx(type, id), invPlayer, items, new MarkableFluidTank(ColloidalMixerLogic.INPUT_TANK, v -> {}), new MarkableFluidTank(ColloidalMixerLogic.INPUT_TANK, v -> {}), new MarkableFluidTank(ColloidalMixerLogic.VESSEL, v -> {}), new ICEnergyStorage(ColloidalMixerLogic.ENERGY_CAPACITY), null);
    }

    protected ColloidalMixerMenu(BaseContainerMenu.MenuContext ctx, Inventory inventoryPlayer, Function<ColloidalMixerMenu, IItemHandler> items, MarkableFluidTank tank1, MarkableFluidTank tank2, MarkableFluidTank vessel, ICEnergyStorage energy, @Nullable ColloidalMixerLogic.State state) {
        super(ctx);
        this.state = state;
        this.level = inventoryPlayer.player.level();
        this.tank1 = tank1;
        this.tank2 = tank2;
        this.vessel = vessel;
        this.energy = energy;
        IItemHandler handler = items.apply(this);
        for (int i = 0; i < ColloidalMixerLogic.INGREDIENT_SLOTS; i++) {
            addSlot(new ModSlot.Fuel(handler, i, INGREDIENT_X + i % INGREDIENT_COLUMNS * INGREDIENT_PITCH_X, INGREDIENT_Y + i / INGREDIENT_COLUMNS * INGREDIENT_PITCH_Y) {
                @Override public boolean isActive() { return !spreadOpen; }
            });
        }
        ownSlotCount = ColloidalMixerLogic.INGREDIENT_SLOTS;
        for (int i = 0; i < 3; i++) { for (int j = 0; j < 9; j++) { addSlot(new Slot(inventoryPlayer, j + i * 9 + 9, PLAYER_X + j * PITCH, PLAYER_Y + i * PITCH)); } }
        for (int i = 0; i < 9; i++) { addSlot(new Slot(inventoryPlayer, i, PLAYER_X + i * PITCH, HOTBAR_Y)); }
        addGenericData(MenuSyncData.fluid(tank1));
        addGenericData(MenuSyncData.fluid(tank2));
        addGenericData(MenuSyncData.fluid(vessel));
        addGenericData(MenuSyncData.energy(energy));
        addGenericData(MenuSyncData.int32(() -> state != null ? state.getProgress() : progress, i -> progress = i));
        addGenericData(MenuSyncData.int32(() -> state != null ? state.getStatus().ordinal() : status, i -> status = i));
        addGenericData(MenuSyncData.int32(() -> state != null ? (state.isSecondTankLocked() ? 1 : 0) : secondTankLocked, i -> secondTankLocked = i));
        addGenericData(MenuSyncData.int32(() -> state != null ? state.getPickedIndex() : picked, i -> picked = i));
        addGenericData(MenuSyncData.itemStack(() -> state != null ? state.getStatusItem() : statusItem, stack -> statusItem = stack));
        addGenericData(fluidData(() -> state != null ? fluidOf(state.getStatusFluid()) : statusFluid, stack -> statusFluid = stack));
        addGenericData(fluidData(() -> state != null ? state.getBatchOutput() : batchOutput, stack -> batchOutput = stack));
        addGenericData(fluidData(() -> state != null ? (state.getBatchInputs().isEmpty() ? FluidStack.EMPTY : state.getBatchInputs().get(0)) : batchInput, stack -> batchInput = stack));
    }

    private static MenuSyncData<FluidStack> fluidData(Supplier<FluidStack> get, Consumer<FluidStack> set) { return new MenuSyncData<>(MenuSyncSerializers.FLUID_STACK, get, set); }

    private static FluidStack fluidOf(String name) {
        ResourceLocation id = name.isEmpty() ? null : ResourceLocation.tryParse(name);
        Fluid fluid = id == null ? null : ForgeRegistries.FLUIDS.getValue(id);
        return fluid == null ? FluidStack.EMPTY : new FluidStack(fluid, ColloidalMixerLogic.BUCKET);
    }

    @Override public boolean clickMenuButton(@Nonnull Player player, int id) {
        if (state == null || !stillValid(player)) { return false; }
        int button = id & 255;
        if (button == CLEAR_BUTTON) {
            state.pickRecipe("");
            return true;
        }
        List<ColloidalMixerRecipe> recipes = ColloidalMixerRecipe.all(level);
        int index = button - FIRST_RECIPE_BUTTON;
        if (index >= recipes.size()) { return false; }
        state.pickRecipe(recipes.get(index).getId().toString());
        return true;
    }

    @Nullable public ColloidalMixerRecipe getPickedRecipe() {
        List<ColloidalMixerRecipe> recipes = ColloidalMixerRecipe.all(level);
        return picked < 0 || picked >= recipes.size() ? null : recipes.get(picked);
    }

    public boolean isSpreadOpen() { return spreadOpen; }

    public void setSpreadOpen(boolean open) { spreadOpen = open; }

    @Override @Nonnull public ItemStack quickMoveStack(@Nonnull Player player, int index) {
        if (index < ownSlotCount) { return super.quickMoveStack(player, index); }
        Slot source = slots.get(index);
        if (!source.hasItem()) { return ItemStack.EMPTY; }
        ItemStack stack = source.getItem();
        ItemStack before = stack.copy();
        boolean moved = false;
        for (int i = 0; i < ownSlotCount && !stack.isEmpty(); i++) {
            if (slots.get(i).mayPlace(stack)) { moved |= moveItemStackTo(stack, i, i + 1, false); }
        }
        if (!moved) { return ItemStack.EMPTY; }
        if (stack.isEmpty()) { source.set(ItemStack.EMPTY); }
        else { source.setChanged(); }
        return before;
    }

    @Override public boolean canDragTo(@Nonnull Slot slot) { return slot.index >= ownSlotCount; }

    public MarkableFluidTank getTank1() { return tank1; }

    public MarkableFluidTank getTank2() { return tank2; }

    public MarkableFluidTank getVessel() { return vessel; }

    public ICEnergyStorage getEnergy() { return energy; }

    public int getProgress() { return progress; }

    public ColloidalMixerStatus getStatus() { return ColloidalMixerStatus.byIndex(status); }

    public ItemStack getStatusItem() { return statusItem; }

    public FluidStack getStatusFluid() { return statusFluid; }

    public FluidStack getBatchOutput() { return batchOutput; }

    public FluidStack getBatchInput() { return batchInput; }

    public boolean isSecondTankLocked() { return secondTankLocked != 0; }

    public boolean isMixing() { return !batchOutput.isEmpty() && getStatus() == ColloidalMixerStatus.RUNNING; }
}
