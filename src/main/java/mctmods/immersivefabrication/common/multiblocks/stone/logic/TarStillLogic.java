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
import com.immersiveconvergence.api.multiblock.blocks.component.IServerTickableComponent;
import com.immersiveconvergence.api.multiblock.blocks.component.MultiblockGui;
import com.immersiveconvergence.api.multiblock.blocks.env.IInitialMultiblockContext;
import com.immersiveconvergence.api.multiblock.blocks.env.IMultiblockContext;
import com.immersiveconvergence.api.multiblock.blocks.logic.IMultiblockLogic;
import com.immersiveconvergence.api.multiblock.blocks.logic.IMultiblockState;
import com.immersiveconvergence.api.multiblock.blocks.util.CapabilityPosition;
import com.immersiveconvergence.api.multiblock.blocks.util.MultiblockFace;
import com.immersiveconvergence.api.multiblock.blocks.util.RelativeBlockFace;
import com.immersiveconvergence.api.multiblock.blocks.util.ShapeType;
import com.immersiveconvergence.api.multiblock.blocks.util.StoredCapability;
import com.immersiveconvergence.api.util.ConstrainedItemHandler;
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
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

public class TarStillLogic implements IMultiblockLogic<TarStillLogic.State>, IServerTickableComponent<TarStillLogic.State>, IFluidOutputPump<TarStillLogic.State> {
    public static final int TANK = 8000;
    public static final int CYCLE_TICKS = 120;
    public static final int GAS_PER_CYCLE = 25;
    public static final int CREOSOTE_HALF_PER_CYCLE = 125;
    public static final int FUEL_SLOT = 0;
    public static final int BUCKET_IN = 1;
    public static final int BUCKET_OUT = 2;
    public static final int SLOTS = 3;
    private static final AABB DOOR_BOX = new AABB(0.0D, 0.0D, 0.6875D, 1.0D, 1.0D, 0.84375D);
    private static final double DOOR_PIVOT_X = 0.0D;
    private static final double DOOR_PIVOT_Z = 0.78125D;
    private static BlockPos DOOR_CELL;
    private static BlockPos HINGE_CELL;
    private static MultiblockFace GAS_PORT;
    private static MultiblockFace CREOSOTE_PORT;
    private static MultiblockFace ITEM_INPUT_PORT;
    private static final MultiblockGui<State> GUI = new MultiblockGui<>(IFabMenuTypes.TAR_STILL);

    static { ShapeData.readPois(ImmersiveFabrication.class, ImmersiveFabrication.MODID, "tar_still", TarStillLogic::loadPois); }

    @Override public void tickServer(IMultiblockContext<State> ctx) {
        State state = ctx.getState();
        boolean wasActive = state.isActive();
        boolean wasPaused = state.paused;
        State.Result result = state.tick(ForgeHooks.getBurnTime(state.inventory.get(FUEL_SLOT), null), state.gas.getFluidAmount(), state.creosote.getFluidAmount());
        boolean changed = result.consume;
        if (result.consume) {
            state.burning = ItemHandlerHelper.copyStackWithSize(state.inventory.get(FUEL_SLOT), 1);
            ICUtils.consumeOne(state.inventory, FUEL_SLOT);
        }
        if (state.burn <= 0) { state.burning = ItemStack.EMPTY; }
        if (result.gas > 0) { state.gas.drain(result.gas, FluidAction.EXECUTE); }
        if (result.creosote > 0) { state.creosote.fill(new FluidStack(IFabFluids.CREOSOTE.getStillGetter().get(), result.creosote), FluidAction.EXECUTE); }
        changed |= state.creosote.getFluidAmount() > 0 && ICFluidUtils.fillFluidContainer(state.creosote, BUCKET_IN, BUCKET_OUT, state.slots);
        pumpOutputs(ctx);
        boolean active = state.isActive();
        MultiblockPartBlockNonMirrorActive.show(ctx, DOOR_CELL, active);
        if (active != wasActive || state.paused != wasPaused || result.consume || active && ctx.getLevel().getRawLevel().getGameTime() % 8 == 0) { ctx.requestMasterBESync(); }
        if (changed || active) { ctx.markMasterDirty(); }
    }

    @Override public <T> LazyOptional<T> getCapability(IMultiblockContext<State> ctx, CapabilityPosition position, Capability<T> cap) {
        State state = ctx.getState();
        if (cap == ForgeCapabilities.ITEM_HANDLER && ITEM_INPUT_PORT.at(position)) { return state.inputCap.cast(ctx); }
        if (cap == ForgeCapabilities.FLUID_HANDLER && GAS_PORT.at(position)) { return state.gasCap.cast(ctx); }
        if (cap == ForgeCapabilities.FLUID_HANDLER && CREOSOTE_PORT.at(position)) { return state.creosoteCap.cast(ctx); }
        return LazyOptional.empty();
    }

    public static List<ConstrainedItemHandler.IOConstraint> slotConstraints() { return IntStream.range(0, SLOTS).mapToObj(slot -> ConstrainedItemHandler.IOConstraint.input(stack -> validSlot(slot, stack))).toList(); }

    private static boolean validSlot(int slot, ItemStack stack) {
        if (slot == FUEL_SLOT) { return ForgeHooks.getBurnTime(stack, null) > 0; }
        return slot == BUCKET_IN && FluidUtil.getFluidHandler(stack).isPresent();
    }

    @Override public InteractionResult click(IMultiblockContext<State> ctx, BlockPos posInMultiblock, Player player, InteractionHand hand, BlockHitResult absoluteHit, boolean isClient) {
        State state = ctx.getState();
        boolean panel = HINGE_CELL.equals(posInMultiblock) && state.isDoorOpen() && ICDoorShape.onPanel(ctx, absoluteHit, hingePanel());
        if (!DOOR_CELL.equals(posInMultiblock) && !panel) { return GUI.click(ctx, posInMultiblock, player, hand, absoluteHit, isClient); }
        if (isClient) { return InteractionResult.SUCCESS; }
        long now = ctx.getLevel().getRawLevel().getGameTime();
        ItemStack held = player.getItemInHand(hand);
        if (!state.door.isOpen()) { state.door.set(true, now); }
        else if (held.isEmpty() || ICItemUtils.heldRefused(state.input, player, held)) { state.door.set(false, now); }
        ctx.markDirtyAndSync();
        return InteractionResult.SUCCESS;
    }

    @Override public void dropExtraItems(State state, Consumer<ItemStack> drop) { MultiBlockInventoryUtils.dropItems(state.slots, drop); }

    @Override public State createInitialState(IInitialMultiblockContext<State> ctx) { return new State(ctx); }

    @Override public Function<BlockPos, VoxelShape> shapeGetter(ShapeType shapeType) {
        Function<BlockPos, VoxelShape> base = ShapeData.get(ImmersiveFabrication.class, ImmersiveFabrication.MODID, "tar_still").getter;
        return pos -> DOOR_CELL.equals(pos) ? Shapes.create(DOOR_BOX) : base.apply(pos);
    }

    public static VoxelShape selection(@Nullable BlockEntity be, VoxelShape closed) { return ICDoorShape.selection(be, ICDoorShape.withPanel(be, closed, HINGE_CELL, State.class, State::isDoorOpen, () -> Shapes.create(hingePanel())), DOOR_CELL, State.class, State::isDoorOpen, TarStillLogic::swungDoor); }

    private static AABB hingePanel() { return ICDoorShape.swing(DOOR_BOX, DOOR_PIVOT_X, DOOR_PIVOT_Z).move(DOOR_CELL.getX() - HINGE_CELL.getX(), 0.0D, 0.0D); }

    private static VoxelShape swungDoor() { return ICDoorShape.swung(Shapes.create(DOOR_BOX), List.of(DOOR_BOX), DOOR_PIVOT_X, DOOR_PIVOT_Z); }

    @Override public List<BlockPos> getOutputPositions() { return List.of(CREOSOTE_PORT.posInMultiblock()); }

    @Override public Direction getOutputDirection(IMultiblockContext<State> ctx) { return ctx.getLevel().toAbsolute(CREOSOTE_PORT.face()); }

    @Override public List<RelativeBlockFace> getOutputFacings() { return List.of(CREOSOTE_PORT.face()); }

    @Override public List<MarkableFluidTank> getOutputTanks(State state) { return List.of(state.creosote); }

    private static void loadPois(List<PoIJSONSchema> pois) {
        DOOR_CELL = MultiblockPOIHelper.getPosList(pois, "master").get(0);
        HINGE_CELL = DOOR_CELL.west();
        GAS_PORT = MultiblockFace.ofPoi(pois, "fluid_input0");
        CREOSOTE_PORT = MultiblockFace.ofPoi(pois, "fluid_output0");
        ITEM_INPUT_PORT = MultiblockFace.ofPoi(pois, "item_input0");
        ClearTankRegistry.register(IFabMultiblocks.TAR_STILL_ID, List.of(GAS_PORT.posInMultiblock()), state -> ((State) state).clearGas());
    }

    public static class State implements IMultiblockState {
        private final Runnable markDirty;
        private final NonNullList<ItemStack> inventory = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        private final ConstrainedItemHandler slots;
        private final MarkableFluidTank gas;
        private final MarkableFluidTank creosote;
        private int progress;
        private int creosoteRemainder;
        private int burn;
        private int burnMax;
        private boolean paused;
        private final ICDoor door = new ICDoor();
        private ItemStack burning = ItemStack.EMPTY;
        private final SlotRangeItemHandler input;
        private final StoredCapability<IItemHandler> inputCap;
        private final StoredCapability<IFluidHandler> gasCap;
        private final StoredCapability<IFluidHandler> creosoteCap;

        public State(IInitialMultiblockContext<State> ctx) {
            this.markDirty = ctx.getMarkDirtyRunnable();
            this.slots = new ConstrainedItemHandler(inventory, slotConstraints(), markDirty);
            this.gas = new MarkableFluidTank(TANK, v -> markDirty.run());
            this.gas.setValidator(stack -> stack.getFluid() == CokeOvenLogic.coalGas());
            this.creosote = new MarkableFluidTank(TANK, v -> markDirty.run());
            this.input = new SlotRangeItemHandler(slots, true, false, List.of(new SlotRangeItemHandler.IntRange(FUEL_SLOT, FUEL_SLOT + 1)));
            this.inputCap = new StoredCapability<>(input);
            this.gasCap = new StoredCapability<>(MultiTankFluidHandler.fillOnly(gas, null));
            this.creosoteCap = new StoredCapability<>(MultiTankFluidHandler.drainOnly(creosote, null));
        }

        @Override public void writeSaveNBT(CompoundTag nbt) {
            nbt.put("inventory", slots.saveItems());
            writeCookingNBT(nbt);
            nbt.put("tank0", gas.writeToNBT(new CompoundTag()));
            nbt.put("tank1", creosote.writeToNBT(new CompoundTag()));
            door.write(nbt);
            if (!burning.isEmpty()) { nbt.put("burningItem", burning.save(new CompoundTag())); }
        }

        @Override public void readSaveNBT(CompoundTag nbt) {
            slots.loadItems(nbt.getList("inventory", Tag.TAG_COMPOUND));
            readCookingNBT(nbt);
            gas.readFromNBT(nbt.getCompound("tank0"));
            creosote.readFromNBT(nbt.getCompound("tank1"));
            door.read(nbt);
            burning = nbt.contains("burningItem") ? ItemStack.of(nbt.getCompound("burningItem")) : ItemStack.EMPTY;
        }

        @Override public void writeSyncNBT(CompoundTag nbt) { writeSaveNBT(nbt); }

        @Override public void readSyncNBT(CompoundTag nbt) { readSaveNBT(nbt); }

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

}
