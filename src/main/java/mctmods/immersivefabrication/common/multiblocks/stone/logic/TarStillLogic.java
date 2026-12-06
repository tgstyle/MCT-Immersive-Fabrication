package mctmods.immersivefabrication.common.multiblocks.stone.logic;

import mctmods.immersivefabrication.common.multiblocks.IFabShapes;
import mctmods.immersivefabrication.common.multiblocks.MultiblockGui;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneItemInput;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblocks;
import mctmods.immersivefabrication.common.util.FluidTanks;
import mctmods.immersivefabrication.core.registration.IFabFluids;
import mctmods.immersivefabrication.core.registration.IFabMenuTypes;
import mctmods.immersivefabrication.core.registration.IFabMultiblocks;

import com.immersiveconvergence.api.multiblock.ClearTankRegistry;
import com.immersiveconvergence.api.multiblock.IDataReloadAware;
import com.immersiveconvergence.api.multiblock.MultiblockPOIHelper;
import com.immersiveconvergence.api.multiblock.PoIJSONSchema;
import com.immersiveconvergence.api.multiblock.blocks.component.IServerTickableComponent;
import com.immersiveconvergence.api.multiblock.blocks.env.IInitialMultiblockContext;
import com.immersiveconvergence.api.multiblock.blocks.env.IMultiblockContext;
import com.immersiveconvergence.api.multiblock.blocks.logic.IMultiblockLogic;
import com.immersiveconvergence.api.multiblock.blocks.logic.IMultiblockState;
import com.immersiveconvergence.api.multiblock.blocks.util.CapabilityPosition;
import com.immersiveconvergence.api.multiblock.blocks.util.MultiblockFace;
import com.immersiveconvergence.api.multiblock.blocks.util.ShapeType;
import com.immersiveconvergence.api.multiblock.blocks.util.StoredCapability;
import com.immersiveconvergence.api.multiblock.util.CapabilityReference;
import com.immersiveconvergence.api.util.ICFluidUtils;
import com.immersiveconvergence.api.util.MarkableFluidTank;
import com.immersiveconvergence.api.util.MultiTankFluidHandler;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nonnull;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraftforge.items.IItemHandler;

public class TarStillLogic implements IMultiblockLogic<TarStillLogic.State>, IServerTickableComponent<TarStillLogic.State> {
    public static final int TANK = 8000;
    public static final int CYCLE_TICKS = 120;
    private static final int GAS_PER_CYCLE = 25;
    private static final int CREOSOTE_HALF_PER_CYCLE = 125;
    public static final int FUEL_SLOT = 0;
    public static final int BUCKET_IN = 1;
    public static final int BUCKET_OUT = 2;
    public static final int SLOTS = 3;
    private static MultiblockFace GAS_PORT;
    private static MultiblockFace CREOSOTE_PORT;
    private static MultiblockFace ITEM_INPUT_PORT;
    private static final MultiblockGui<State> GUI = new MultiblockGui<>(IFabMenuTypes.TAR_STILL);

    static { IFabShapes.readPois("tar_still", TarStillLogic::loadPois); }

    @Override public void tickServer(IMultiblockContext<State> ctx) {
        State state = ctx.getState();
        boolean wasActive = state.isActive();
        boolean wasPaused = state.paused;
        State.Result result = state.tick(StoneMultiblocks.burnTime(state.inventory.get(FUEL_SLOT)), state.gas.getFluidAmount(), state.creosote.getFluidAmount());
        boolean changed = result.consume;
        if (result.consume) { StoneMultiblocks.consumeOne(state.inventory, FUEL_SLOT); }
        if (result.gas > 0) { state.gas.drain(result.gas, FluidAction.EXECUTE); }
        if (result.creosote > 0) { state.creosote.fill(new FluidStack(IFabFluids.CREOSOTE.getStillGetter().get(), result.creosote), FluidAction.EXECUTE); }
        changed |= state.creosote.getFluidAmount() > 0 && ICFluidUtils.fillFluidContainer(state.creosote, BUCKET_IN, BUCKET_OUT, state.slots);
        StoneMultiblocks.pushFluid(state.creosoteTarget, state.creosote);
        boolean active = state.isActive();
        if (active != wasActive || state.paused != wasPaused || active && ctx.getLevel().getRawLevel().getGameTime() % 8 == 0) { ctx.requestMasterBESync(); }
        if (changed || active) { ctx.markMasterDirty(); }
    }

    @Override public <T> LazyOptional<T> getCapability(IMultiblockContext<State> ctx, CapabilityPosition position, Capability<T> cap) {
        State state = ctx.getState();
        if (cap == ForgeCapabilities.ITEM_HANDLER && at(ITEM_INPUT_PORT, position)) { return state.inputCap.cast(ctx); }
        if (cap == ForgeCapabilities.FLUID_HANDLER && at(GAS_PORT, position)) { return state.gasCap.cast(ctx); }
        if (cap == ForgeCapabilities.FLUID_HANDLER && at(CREOSOTE_PORT, position)) { return state.creosoteCap.cast(ctx); }
        return LazyOptional.empty();
    }

    private static boolean at(MultiblockFace poi, CapabilityPosition position) { return poi.face() == position.side() && poi.posInMultiblock().equals(position.posInMultiblock()); }

    public static boolean validSlot(int slot, ItemStack stack) {
        if (slot == FUEL_SLOT) { return StoneMultiblocks.isFuel(stack); }
        return slot == BUCKET_IN && FluidUtil.getFluidHandler(stack).isPresent();
    }

    @Override public InteractionResult click(IMultiblockContext<State> ctx, BlockPos posInMultiblock, Player player, InteractionHand hand, BlockHitResult absoluteHit, boolean isClient) {
        return GUI.open(ctx, posInMultiblock, player, hand, isClient);
    }

    @Override public void dropExtraItems(State state, Consumer<ItemStack> drop) { StoneMultiblocks.dropAll(state.inventory, drop); }

    @Override public State createInitialState(IInitialMultiblockContext<State> ctx) { return new State(ctx); }

    @Override public Function<BlockPos, VoxelShape> shapeGetter(ShapeType shapeType) { return IFabShapes.get("tar_still").getter; }

    private static void loadPois(List<PoIJSONSchema> pois) {
        GAS_PORT = port(pois, "fluid_input0");
        CREOSOTE_PORT = port(pois, "fluid_output0");
        ITEM_INPUT_PORT = port(pois, "item_input0");
        ClearTankRegistry.register(IFabMultiblocks.TAR_STILL_ID, List.of(GAS_PORT.posInMultiblock()), state -> ((State) state).clearGas());
    }

    private static MultiblockFace port(List<PoIJSONSchema> pois, String name) { return new MultiblockFace(MultiblockPOIHelper.getFacing(pois, name), MultiblockPOIHelper.getPosList(pois, name).get(0)); }

    public static class State implements IMultiblockState, IDataReloadAware {
        private final Supplier<Level> level;
        private final Runnable markDirty;
        private final Runnable sync;
        private final NonNullList<ItemStack> inventory = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        private final StoneMultiblocks.Slots slots;
        private final MarkableFluidTank gas;
        private final MarkableFluidTank creosote;
        private int progress;
        private int creosoteRemainder;
        private int burn;
        private int burnMax;
        private boolean paused;
        private final StoredCapability<IItemHandler> inputCap;
        private final StoredCapability<IFluidHandler> gasCap;
        private final StoredCapability<IFluidHandler> creosoteCap;
        private CapabilityReference<IFluidHandler> creosoteTarget;

        public State(IInitialMultiblockContext<State> ctx) {
            this.level = ctx.levelSupplier();
            this.markDirty = ctx.getMarkDirtyRunnable();
            this.sync = ctx.getSyncRunnable();
            this.slots = new StoneMultiblocks.Slots(inventory, this::changed, TarStillLogic::validSlot);
            this.gas = new MarkableFluidTank(TANK, v -> changed());
            this.gas.setValidator(stack -> stack.getFluid() == CokeOvenLogic.rawGas());
            this.creosote = new MarkableFluidTank(TANK, v -> changed());
            this.inputCap = new StoredCapability<>(new Input(this));
            this.gasCap = new StoredCapability<>(MultiTankFluidHandler.fillOnly(gas, null));
            this.creosoteCap = new StoredCapability<>(MultiTankFluidHandler.drainOnly(creosote, null));
            bind(ctx);
        }

        @Override public void onDataReload(IInitialMultiblockContext<?> context) { bind(context); }

        private void bind(IInitialMultiblockContext<?> ctx) { this.creosoteTarget = ctx.getCapabilityAt(ForgeCapabilities.FLUID_HANDLER, MultiblockPOIHelper.opposing(CREOSOTE_PORT.face(), CREOSOTE_PORT.posInMultiblock())); }

        public void changed() {
            Level world = level.get();
            if (world == null || world.isClientSide) { return; }
            markDirty.run();
            sync.run();
        }

        @Override public void writeSaveNBT(CompoundTag nbt) {
            nbt.put("inventory", StoneMultiblocks.writeInventory(inventory));
            writeCookingNBT(nbt);
            nbt.put("tank0", gas.writeToNBT(new CompoundTag()));
            nbt.put("tank1", creosote.writeToNBT(new CompoundTag()));
        }

        @Override public void readSaveNBT(CompoundTag nbt) {
            StoneMultiblocks.readInventory(nbt.getList("inventory", Tag.TAG_COMPOUND), inventory);
            readCookingNBT(nbt);
            FluidTanks.read(gas, nbt.getCompound("tank0"));
            FluidTanks.read(creosote, nbt.getCompound("tank1"));
        }

        @Override public void writeSyncNBT(CompoundTag nbt) { writeSaveNBT(nbt); }

        @Override public void readSyncNBT(CompoundTag nbt) { readSaveNBT(nbt); }

        public boolean isActive() { return burn > 0 && !paused; }

        private int clearGas() {
            gas.drain(gas.getCapacity(), FluidAction.EXECUTE);
            return 1;
        }

        public NonNullList<ItemStack> getInventory() { return inventory; }

        public StoneMultiblocks.Slots getSlots() { return slots; }

        public int getBurn() { return burn; }

        public int getBurnMax() { return burnMax; }

        public int getProgress() { return progress; }

        public boolean isPaused() { return paused; }

        private Result tick(int fuelBurnTime, int gasAmount, int creosoteAmount) {
            Result result = new Result();
            if (burn == 0 && fuelBurnTime <= 0) {
                paused = false;
                return result;
            }
            int next = progress + 1;
            int needGas = next * GAS_PER_CYCLE / CYCLE_TICKS - progress * GAS_PER_CYCLE / CYCLE_TICKS;
            int half = creosoteRemainder + next * CREOSOTE_HALF_PER_CYCLE / CYCLE_TICKS - progress * CREOSOTE_HALF_PER_CYCLE / CYCLE_TICKS;
            int needCreosote = half / 2;
            if (gasAmount <= 0 || gasAmount < needGas || creosoteAmount + needCreosote > TANK) {
                paused = true;
                return result;
            }
            paused = false;
            if (burn == 0) {
                result.consume = true;
                burn = fuelBurnTime;
                burnMax = fuelBurnTime;
            }
            burn--;
            progress = next % CYCLE_TICKS;
            creosoteRemainder = half % 2;
            result.gas = needGas;
            result.creosote = needCreosote;
            return result;
        }

        private void writeCookingNBT(CompoundTag tag) {
            tag.putInt("processTimeRemaining", progress == 0 ? 0 : CYCLE_TICKS - progress);
            tag.putInt("creosoteRemainder", creosoteRemainder);
            tag.putInt("burnRemaining", burn);
            tag.putInt("totalBurnTime", burnMax);
            tag.putBoolean("paused", paused);
        }

        private void readCookingNBT(CompoundTag tag) {
            int remaining = tag.getInt("processTimeRemaining");
            progress = remaining <= 0 ? 0 : CYCLE_TICKS - Math.min(remaining, CYCLE_TICKS);
            creosoteRemainder = tag.getInt("creosoteRemainder");
            burn = tag.getInt("burnRemaining");
            burnMax = tag.getInt("totalBurnTime");
            paused = tag.getBoolean("paused");
        }

        private static final class Result {
            private boolean consume;
            private int gas;
            private int creosote;
        }

        public MarkableFluidTank getGas() { return gas; }

        public MarkableFluidTank getCreosote() { return creosote; }
    }

    private static final class Input extends StoneItemInput {
        private final State state;

        private Input(State state) {
            super(state::changed);
            this.state = state;
        }

        @Override public int getSlots() { return 1; }

        @Override @Nonnull public ItemStack getStackInSlot(int slot) { return slot == 0 ? state.getInventory().get(FUEL_SLOT) : ItemStack.EMPTY; }

        @Override @Nonnull public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
            if (slot != 0 || stack.isEmpty() || !StoneMultiblocks.isFuel(stack)) { return stack; }
            ItemStack remaining = insertStacked(state.getInventory().subList(FUEL_SLOT, FUEL_SLOT + 1), 0, stack, simulate);
            if (remaining.getCount() < stack.getCount() && !simulate) { sync(); }
            return remaining;
        }
    }
}
