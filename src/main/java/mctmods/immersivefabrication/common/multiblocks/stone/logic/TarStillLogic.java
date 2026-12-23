package mctmods.immersivefabrication.common.multiblocks.stone.logic;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.core.registration.IFabFluids;
import mctmods.immersivefabrication.core.registration.IFabMenuTypes;
import mctmods.immersivefabrication.core.registration.IFabMultiblocks;

import com.immersiveconvergence.api.multiblock.ClearTankRegistry;
import com.immersiveconvergence.api.multiblock.ICDoor;
import com.immersiveconvergence.api.multiblock.ICDoorShape;
import com.immersiveconvergence.api.multiblock.IFluidOutputPump;
import com.immersiveconvergence.api.multiblock.MultiblockPOIHelper;
import com.immersiveconvergence.api.multiblock.MultiblockPartBlockNonMirrorActive;
import com.immersiveconvergence.api.multiblock.PoIJSONSchema;
import com.immersiveconvergence.api.multiblock.ShapeData;
import com.immersiveconvergence.api.multiblock.blocks.component.IMultiblockComponent;
import com.immersiveconvergence.api.multiblock.blocks.component.IServerTickableComponent;
import com.immersiveconvergence.api.multiblock.blocks.component.MultiblockGui;
import com.immersiveconvergence.api.multiblock.blocks.env.IInitialMultiblockContext;
import com.immersiveconvergence.api.multiblock.blocks.env.IMultiblockContext;
import com.immersiveconvergence.api.multiblock.blocks.env.IMultiblockLevel;
import com.immersiveconvergence.api.multiblock.blocks.logic.IMultiblockLogic;
import com.immersiveconvergence.api.multiblock.blocks.logic.IMultiblockState;
import com.immersiveconvergence.api.multiblock.blocks.util.CapabilityPosition;
import com.immersiveconvergence.api.multiblock.blocks.util.ShapeType;
import com.immersiveconvergence.api.util.ConstrainedItemHandler;
import com.immersiveconvergence.api.util.ConstrainedItemHandler.IOConstraint;
import com.immersiveconvergence.api.util.ICFluidUtils;
import com.immersiveconvergence.api.util.ICItemUtils;
import com.immersiveconvergence.api.util.ICUtils;
import com.immersiveconvergence.api.util.MarkableFluidTank;
import com.immersiveconvergence.api.util.MultiBlockInventoryUtils;
import com.immersiveconvergence.api.util.MultiTankFluidHandler;
import com.immersiveconvergence.api.util.SlotRangeItemHandler;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.items.IItemHandler;

public class TarStillLogic implements IMultiblockLogic<TarStillLogic.State>, IServerTickableComponent<TarStillLogic.State>, IFluidOutputPump<TarStillLogic.State> {
    public static final int TANK = 8000;
    public static final int FUEL_SLOT = 0;
    public static final int BUCKET_IN = 1;
    public static final int BUCKET_OUT = 2;
    public static final int SLOTS = 3;
    public static final int CYCLE_TICKS = 120;
    public static final int GAS_PER_CYCLE = 25;
    public static final int CREOSOTE_HALF_PER_CYCLE = 125;
    private static final AABB DOOR_BOX = new AABB(0.0D, 0.0D, 0.6875D, 1.0D, 1.0D, 0.84375D);
    private static final double DOOR_PIVOT_X = 0.0D;
    private static final double DOOR_PIVOT_Z = 0.78125D;
    private static BlockPos DOOR_CELL;
    private static BlockPos HINGE_CELL;
    private static CapabilityPosition FLUID_INPUT0_POI;
    private static CapabilityPosition FLUID_OUTPUT0_POI;
    private static CapabilityPosition ITEM_INPUT0_POI;
    private static final MultiblockGui<State> GUI = new MultiblockGui<>(IFabMenuTypes.TAR_STILL);

    static { ShapeData.readPois(ImmersiveFabrication.class, ImmersiveFabrication.MODID, "tar_still", TarStillLogic::loadPois); }

    @Override public State createInitialState(IInitialMultiblockContext<State> ctx) { return new State(ctx); }

    @Override public Function<BlockPos, VoxelShape> shapeGetter(ShapeType shapeType) {
        Function<BlockPos, VoxelShape> base = ShapeData.get(ImmersiveFabrication.class, ImmersiveFabrication.MODID, "tar_still").getter;
        return pos -> DOOR_CELL.equals(pos) ? Shapes.create(DOOR_BOX) : base.apply(pos);
    }

    public static VoxelShape selection(@Nullable BlockEntity be, VoxelShape closed) { return ICDoorShape.selection(be, ICDoorShape.withPanel(be, closed, HINGE_CELL, State.class, State::isDoorOpen, () -> Shapes.create(hingePanel())), DOOR_CELL, State.class, State::isDoorOpen, TarStillLogic::swungDoor); }

    private static AABB hingePanel() { return ICDoorShape.swing(DOOR_BOX, DOOR_PIVOT_X, DOOR_PIVOT_Z).move(DOOR_CELL.getX() - HINGE_CELL.getX(), 0.0D, 0.0D); }

    private static VoxelShape swungDoor() { return ICDoorShape.swung(Shapes.create(DOOR_BOX), List.of(DOOR_BOX), DOOR_PIVOT_X, DOOR_PIVOT_Z); }

    @Override public List<BlockPos> getOutputPositions() { return List.of(FLUID_OUTPUT0_POI.posInMultiblock()); }

    @Override public Direction getOutputDirection(IMultiblockContext<State> ctx) { return ctx.getLevel().toAbsolute(FLUID_OUTPUT0_POI.side()); }

    @Override public List<MarkableFluidTank> getOutputTanks(State state) { return List.of(state.creosote); }

    @Override public void tickServer(IMultiblockContext<State> ctx) {
        State state = ctx.getState();
        IMultiblockLevel mbLevel = ctx.getLevel();
        Level level = mbLevel.getRawLevel();
        boolean wasActive = state.isActive();
        boolean wasPaused = state.paused;
        Result result = state.tick(state.inventory.get(FUEL_SLOT).getBurnTime(null), state.gas.getFluidAmount(), state.creosote.getFluidAmount());
        boolean changed = result.consume;
        if (result.consume) {
            state.burning = state.inventory.get(FUEL_SLOT).copyWithCount(1);
            ICUtils.consumeOne(state.inventory, FUEL_SLOT);
        }
        if (state.burn <= 0) { state.burning = ItemStack.EMPTY; }
        if (result.gas > 0) { state.gas.drain(result.gas, FluidAction.EXECUTE); }
        if (result.creosote > 0) { state.creosote.fill(new FluidStack(IFabFluids.CREOSOTE.getStill(), result.creosote), FluidAction.EXECUTE); }
        changed |= state.creosote.getFluidAmount() > 0 && ICFluidUtils.fillFluidContainer(state.creosote, BUCKET_IN, BUCKET_OUT, state.slots);
        pumpOutputs(ctx);
        boolean active = state.isActive();
        MultiblockPartBlockNonMirrorActive.show(ctx, DOOR_CELL, active);
        if (active != wasActive || state.paused != wasPaused || result.consume || active && level.getGameTime() % 8 == 0) { ctx.requestMasterBESync(); }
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
        State state = ctx.getState();
        boolean panel = HINGE_CELL.equals(posInMultiblock) && state.isDoorOpen() && ICDoorShape.onPanel(ctx, absoluteHit, hingePanel());
        if (!DOOR_CELL.equals(posInMultiblock) && !panel) { return GUI.click(ctx, posInMultiblock, player, hand, absoluteHit, isClient); }
        if (isClient) { return ItemInteractionResult.SUCCESS; }
        long now = ctx.getLevel().getRawLevel().getGameTime();
        ItemStack held = player.getItemInHand(hand);
        if (!state.door.isOpen()) { state.door.set(true, now); }
        else if (held.isEmpty() || ICItemUtils.heldRefused(state.input, player, held)) { state.door.set(false, now); }
        ctx.markDirtyAndSync();
        return ItemInteractionResult.SUCCESS;
    }

    @Override public void dropExtraItems(State state, Consumer<ItemStack> drop) { MultiBlockInventoryUtils.dropItems(state.slots, drop); }

    public static List<IOConstraint> slotConstraints() { return IntStream.range(0, SLOTS).mapToObj(slot -> IOConstraint.input(stack -> validSlot(slot, stack))).toList(); }

    private static boolean validSlot(int slot, ItemStack stack) {
        if (slot == FUEL_SLOT) { return stack.getBurnTime(null) > 0; }
        return slot == BUCKET_IN && FluidUtil.getFluidHandler(stack).isPresent();
    }

    private static void loadPois(List<PoIJSONSchema> pois) {
        DOOR_CELL = MultiblockPOIHelper.getPosList(pois, "master").getFirst();
        HINGE_CELL = DOOR_CELL.west();
        FLUID_INPUT0_POI = MultiblockPOIHelper.getCapabilityPosition(pois, "fluid_input0");
        FLUID_OUTPUT0_POI = MultiblockPOIHelper.getCapabilityPosition(pois, "fluid_output0");
        ITEM_INPUT0_POI = MultiblockPOIHelper.getCapabilityPosition(pois, "item_input0");
        ClearTankRegistry.register(IFabMultiblocks.TAR_STILL_ID, List.of(FLUID_INPUT0_POI.posInMultiblock()), state -> ((State) state).clearGas());
    }

    public static class State implements IMultiblockState {
        private final Runnable markDirty;
        private final NonNullList<ItemStack> inventory = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        private final ConstrainedItemHandler slots;
        private final MarkableFluidTank gas;
        private final MarkableFluidTank creosote;
        private final IFluidHandler gasCap;
        private final IFluidHandler creosoteCap;
        private final IItemHandler input;
        private final ICDoor door = new ICDoor();
        private ItemStack burning = ItemStack.EMPTY;
        private int progress;
        private int creosoteRemainder;
        private int burn;
        private int burnMax;
        private boolean paused;

        public State(IInitialMultiblockContext<State> ctx) {
            this.markDirty = ctx.getMarkDirtyRunnable();
            this.slots = new ConstrainedItemHandler(inventory, slotConstraints(), markDirty);
            this.gas = new MarkableFluidTank(TANK, v -> markDirty.run());
            this.gas.setValidator(stack -> stack.getFluid() == CokeOvenLogic.coalGas());
            this.creosote = new MarkableFluidTank(TANK, v -> markDirty.run());
            this.gasCap = new MultiTankFluidHandler(gas, false, true, null);
            this.creosoteCap = new MultiTankFluidHandler(creosote, true, false, null);
            this.input = new SlotRangeItemHandler(slots, true, false, List.of(new SlotRangeItemHandler.IntRange(FUEL_SLOT, FUEL_SLOT + 1)));
        }

        public boolean isActive() { return burn > 0 && !paused; }

        public ICDoor getDoor() { return door; }

        public boolean isDoorOpen() { return door.isOpen(); }

        public ItemStack getChamberItem() { return inventory.get(FUEL_SLOT).isEmpty() ? burning : inventory.get(FUEL_SLOT); }

        private int clearGas() {
            gas.drain(gas.getCapacity(), FluidAction.EXECUTE);
            return 1;
        }

        public NonNullList<ItemStack> getInventory() { return inventory; }

        public ConstrainedItemHandler getSlots() { return slots; }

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

        @Override public void writeSaveNBT(CompoundTag nbt, Provider provider) {
            nbt.put("inventory", slots.saveItems(provider));
            nbt.putInt("processTimeRemaining", progress == 0 ? 0 : CYCLE_TICKS - progress);
            nbt.putInt("creosoteRemainder", creosoteRemainder);
            nbt.putInt("burnRemaining", burn);
            nbt.putInt("totalBurnTime", burnMax);
            nbt.putBoolean("paused", paused);
            nbt.put("tank0", gas.getFluid().saveOptional(provider));
            nbt.put("tank1", creosote.getFluid().saveOptional(provider));
            door.write(nbt);
            if (!burning.isEmpty()) { nbt.put("burningItem", burning.save(provider)); }
        }

        @Override public void readSaveNBT(CompoundTag nbt, Provider provider) {
            slots.loadItems(provider, nbt.getList("inventory", Tag.TAG_COMPOUND));
            int remaining = nbt.getInt("processTimeRemaining");
            progress = remaining <= 0 ? 0 : CYCLE_TICKS - Math.min(remaining, CYCLE_TICKS);
            creosoteRemainder = nbt.getInt("creosoteRemainder");
            burn = nbt.getInt("burnRemaining");
            burnMax = nbt.getInt("totalBurnTime");
            paused = nbt.getBoolean("paused");
            gas.setFluid(FluidStack.parseOptional(provider, nbt.getCompound("tank0")));
            creosote.setFluid(FluidStack.parseOptional(provider, nbt.getCompound("tank1")));
            door.read(nbt);
            burning = nbt.contains("burningItem") ? ItemStack.parseOptional(provider, nbt.getCompound("burningItem")) : ItemStack.EMPTY;
        }

        @Override public void writeSyncNBT(CompoundTag nbt, Provider provider) { writeSaveNBT(nbt, provider); }

        @Override public void readSyncNBT(CompoundTag nbt, Provider provider) { readSaveNBT(nbt, provider); }
    }

    private static final class Result {
        public boolean consume;
        public int gas;
        public int creosote;
    }
}
