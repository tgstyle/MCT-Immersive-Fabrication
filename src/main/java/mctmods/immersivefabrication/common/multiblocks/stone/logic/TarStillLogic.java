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
import com.immersiveconvergence.api.multiblock.MultiblockPOIHelper;
import com.immersiveconvergence.api.multiblock.PoIJSONSchema;
import com.immersiveconvergence.api.multiblock.blocks.component.IMultiblockComponent;
import com.immersiveconvergence.api.multiblock.blocks.component.IServerTickableComponent;
import com.immersiveconvergence.api.multiblock.blocks.env.IInitialMultiblockContext;
import com.immersiveconvergence.api.multiblock.blocks.env.IMultiblockContext;
import com.immersiveconvergence.api.multiblock.blocks.env.IMultiblockLevel;
import com.immersiveconvergence.api.multiblock.blocks.logic.IMultiblockLogic;
import com.immersiveconvergence.api.multiblock.blocks.logic.IMultiblockState;
import com.immersiveconvergence.api.multiblock.blocks.util.CapabilityPosition;
import com.immersiveconvergence.api.multiblock.blocks.util.ShapeType;
import com.immersiveconvergence.api.util.ICFluidUtils;
import com.immersiveconvergence.api.util.MarkableFluidTank;
import com.immersiveconvergence.api.util.MultiTankFluidHandler;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.annotation.Nonnull;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

public class TarStillLogic implements IMultiblockLogic<TarStillLogic.State>, IServerTickableComponent<TarStillLogic.State> {
    public static final int TANK = 8000;
    public static final int FUEL_SLOT = 0;
    public static final int BUCKET_IN = 1;
    public static final int BUCKET_OUT = 2;
    public static final int SLOTS = 3;
    public static final int CYCLE_TICKS = 120;
    private static final int GAS_PER_CYCLE = 25;
    private static final int CREOSOTE_HALF_PER_CYCLE = 125;
    private static CapabilityPosition FLUID_INPUT0_POI;
    private static CapabilityPosition FLUID_OUTPUT0_POI;
    private static CapabilityPosition ITEM_INPUT0_POI;
    private static final MultiblockGui<State> GUI = new MultiblockGui<>(IFabMenuTypes.TAR_STILL);

    static { IFabShapes.readPois("tar_still", TarStillLogic::loadPois); }

    @Override public State createInitialState(IInitialMultiblockContext<State> ctx) { return new State(ctx); }

    @Override public Function<BlockPos, VoxelShape> shapeGetter(ShapeType shapeType) { return IFabShapes.get("tar_still").getter; }

    @Override public void tickServer(IMultiblockContext<State> ctx) {
        State state = ctx.getState();
        IMultiblockLevel mbLevel = ctx.getLevel();
        Level level = mbLevel.getRawLevel();
        boolean wasActive = state.isActive();
        boolean wasPaused = state.paused;
        Result result = state.tick(StoneMultiblocks.burnTime(state.inventory.get(FUEL_SLOT)), state.gas.getFluidAmount(), state.creosote.getFluidAmount());
        boolean changed = result.consume;
        if (result.consume) { StoneMultiblocks.consumeOne(state.inventory, FUEL_SLOT); }
        if (result.gas > 0) { state.gas.drain(result.gas, FluidAction.EXECUTE); }
        if (result.creosote > 0) { state.creosote.fill(new FluidStack(IFabFluids.CREOSOTE.getStill(), result.creosote), FluidAction.EXECUTE); }
        changed |= state.creosote.getFluidAmount() > 0 && ICFluidUtils.fillFluidContainer(state.creosote, BUCKET_IN, BUCKET_OUT, state.slots);
        StoneMultiblocks.pushFluid(level, mbLevel.toAbsolute(FLUID_OUTPUT0_POI.posInMultiblock()), mbLevel.toAbsolute(FLUID_OUTPUT0_POI.side()), state.creosote);
        boolean active = state.isActive();
        if (active != wasActive || state.paused != wasPaused || active && level.getGameTime() % 8 == 0) { ctx.requestMasterBESync(); }
        if (changed || active) { ctx.markMasterDirty(); }
    }

    @Override public void registerCapabilities(IMultiblockComponent.CapabilityRegistrar<State> register) {
        register.register(Capabilities.ItemHandler.BLOCK, (state, position) -> ITEM_INPUT0_POI.equals(position) ? state.input : null);
        register.register(Capabilities.FluidHandler.BLOCK, (state, position) -> {
            if (FLUID_INPUT0_POI.equals(position)) { return state.gasCap; }
            return FLUID_OUTPUT0_POI.equals(position) ? state.creosoteCap : null;
        });
    }

    @Override public ItemInteractionResult click(IMultiblockContext<State> ctx, BlockPos posInMultiblock, Player player, InteractionHand hand, BlockHitResult absoluteHit, boolean isClient) {
        return GUI.open(ctx, posInMultiblock, player, hand, isClient);
    }

    @Override public void dropExtraItems(State state, Consumer<ItemStack> drop) { StoneMultiblocks.dropAll(state.inventory, drop); }

    public static boolean validSlot(int slot, ItemStack stack) {
        if (slot == FUEL_SLOT) { return StoneMultiblocks.isFuel(stack); }
        return slot == BUCKET_IN && FluidUtil.getFluidHandler(stack).isPresent();
    }

    private static void loadPois(List<PoIJSONSchema> pois) {
        FLUID_INPUT0_POI = MultiblockPOIHelper.getCapabilityPosition(pois, "fluid_input0");
        FLUID_OUTPUT0_POI = MultiblockPOIHelper.getCapabilityPosition(pois, "fluid_output0");
        ITEM_INPUT0_POI = MultiblockPOIHelper.getCapabilityPosition(pois, "item_input0");
        ClearTankRegistry.register(IFabMultiblocks.TAR_STILL_ID, List.of(FLUID_INPUT0_POI.posInMultiblock()), state -> ((State) state).clearGas());
    }

    public static class State implements IMultiblockState {
        private final NonNullList<ItemStack> inventory = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        private final StoneMultiblocks.Slots slots;
        private final MarkableFluidTank gas;
        private final MarkableFluidTank creosote;
        private final IFluidHandler gasCap;
        private final IFluidHandler creosoteCap;
        private final Input input;
        private final Runnable onChanged;
        private int progress;
        private int creosoteRemainder;
        private int burn;
        private int burnMax;
        private boolean paused;

        public State(IInitialMultiblockContext<State> ctx) {
            Runnable markDirty = ctx.getMarkDirtyRunnable();
            Runnable sync = ctx.getSyncRunnable();
            Runnable changed = () -> {
                markDirty.run();
                sync.run();
            };
            this.onChanged = changed;
            this.slots = new StoneMultiblocks.Slots(inventory, changed, TarStillLogic::validSlot);
            this.gas = new MarkableFluidTank(TANK, v -> changed.run());
            this.gas.setValidator(stack -> stack.getFluid() == CokeOvenLogic.rawGas());
            this.creosote = new MarkableFluidTank(TANK, v -> changed.run());
            this.gasCap = new MultiTankFluidHandler(gas, false, true, null);
            this.creosoteCap = new MultiTankFluidHandler(creosote, true, false, null);
            this.input = new Input(this);
        }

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

        private Result tick(int fuelBurnTime, int gas, int creosoteAmount) {
            Result result = new Result();
            if (burn == 0 && fuelBurnTime <= 0) {
                paused = false;
                return result;
            }
            int next = progress + 1;
            int needGas = next * GAS_PER_CYCLE / CYCLE_TICKS - progress * GAS_PER_CYCLE / CYCLE_TICKS;
            int half = creosoteRemainder + next * CREOSOTE_HALF_PER_CYCLE / CYCLE_TICKS - progress * CREOSOTE_HALF_PER_CYCLE / CYCLE_TICKS;
            int needCreosote = half / 2;
            if (gas <= 0 || gas < needGas || creosoteAmount + needCreosote > TANK) {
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

        public MarkableFluidTank getGas() { return gas; }

        public MarkableFluidTank getCreosote() { return creosote; }

        public void markChanged() { onChanged.run(); }

        @Override public void writeSaveNBT(CompoundTag nbt, Provider provider) { write(nbt, provider); }

        @Override public void readSaveNBT(CompoundTag nbt, Provider provider) { read(nbt, provider); }

        @Override public void writeSyncNBT(CompoundTag nbt, Provider provider) { write(nbt, provider); }

        @Override public void readSyncNBT(CompoundTag nbt, Provider provider) { read(nbt, provider); }

        private void write(CompoundTag nbt, Provider provider) {
            nbt.put("inventory", StoneMultiblocks.writeInventory(inventory, provider));
            nbt.putInt("processTimeRemaining", progress == 0 ? 0 : CYCLE_TICKS - progress);
            nbt.putInt("creosoteRemainder", creosoteRemainder);
            nbt.putInt("burnRemaining", burn);
            nbt.putInt("totalBurnTime", burnMax);
            nbt.putBoolean("paused", paused);
            nbt.put("tank0", gas.getFluid().saveOptional(provider));
            nbt.put("tank1", creosote.getFluid().saveOptional(provider));
        }

        private void read(CompoundTag nbt, Provider provider) {
            StoneMultiblocks.readInventory(nbt.getList("inventory", Tag.TAG_COMPOUND), inventory, provider);
            int remaining = nbt.getInt("processTimeRemaining");
            progress = remaining <= 0 ? 0 : CYCLE_TICKS - Math.min(remaining, CYCLE_TICKS);
            creosoteRemainder = nbt.getInt("creosoteRemainder");
            burn = nbt.getInt("burnRemaining");
            burnMax = nbt.getInt("totalBurnTime");
            paused = nbt.getBoolean("paused");
            FluidTanks.read(gas, provider, nbt.getCompound("tank0"));
            FluidTanks.read(creosote, provider, nbt.getCompound("tank1"));
        }
    }

    private static final class Result {
        public boolean consume;
        public int gas;
        public int creosote;
    }

    private static final class Input extends StoneItemInput {
        private final State state;

        private Input(State state) {
            super(state::markChanged);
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
