package mctmods.immersivefabrication.common.multiblocks.stone.logic;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.multiblocks.MultiblockGui;
import mctmods.immersivefabrication.common.multiblocks.stone.ReverberatoryBasin;
import mctmods.immersivefabrication.common.multiblocks.stone.ReverberatoryMode;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneItemInput;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblocks;
import mctmods.immersivefabrication.common.recipes.ReverberatoryRecipes;
import mctmods.immersivefabrication.common.util.StoneDoor;
import mctmods.immersivefabrication.common.util.StoneDoorShape;
import mctmods.immersivefabrication.common.util.StonePorts;
import mctmods.immersivefabrication.common.util.StoneState;
import mctmods.immersivefabrication.core.registration.IFabMenuTypes;
import mctmods.immersivefabrication.core.registration.IFabMultiblocks;

import com.immersiveconvergence.ImmersiveConvergence;
import com.immersiveconvergence.api.block.ModProperties;
import com.immersiveconvergence.api.multiblock.IDataReloadAware;
import com.immersiveconvergence.api.multiblock.MultiblockPOIHelper;
import com.immersiveconvergence.api.multiblock.PoIJSONSchema;
import com.immersiveconvergence.api.multiblock.ShapeData;
import com.immersiveconvergence.api.multiblock.blocks.component.IClientTickableComponent;
import com.immersiveconvergence.api.multiblock.blocks.component.IServerTickableComponent;
import com.immersiveconvergence.api.multiblock.blocks.env.IInitialMultiblockContext;
import com.immersiveconvergence.api.multiblock.blocks.env.IMultiblockContext;
import com.immersiveconvergence.api.multiblock.blocks.logic.IMultiblockLogic;
import com.immersiveconvergence.api.multiblock.blocks.util.CapabilityPosition;
import com.immersiveconvergence.api.multiblock.blocks.util.MultiblockFace;
import com.immersiveconvergence.api.multiblock.blocks.util.RelativeBlockFace;
import com.immersiveconvergence.api.multiblock.blocks.util.ShapeType;
import com.immersiveconvergence.api.multiblock.blocks.util.StoredCapability;
import com.immersiveconvergence.api.util.ICUtils;
import com.immersiveconvergence.api.util.MultiBlockInventoryUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public class ReverberatoryLogic implements IMultiblockLogic<ReverberatoryLogic.State>, IServerTickableComponent<ReverberatoryLogic.State>, IClientTickableComponent<ReverberatoryLogic.State> {
    public static final int CYCLE_TICKS = 80;
    public static final int SLOTS = 5;
    public static final int FUEL_SLOT = 0;
    public static final int INPUT_A = 1;
    public static final int INPUT_B = 2;
    public static final int SLAG_SLOT = 3;
    public static final int PRODUCT_SLOT = 4;
    private static final int BLOCK_INGOTS = 9;
    private static final BlockPos CHIMNEY = new BlockPos(1, 3, 1);
    private static final MultiblockGui<State> GUI = new MultiblockGui<>(IFabMenuTypes.REVERBERATORY);
    private static final AABB DOOR_BOX = new AABB(0.25D, 0.0D, 0.75D, 0.75D, 0.75D, 1.0D);
    private static final double DOOR_PIVOT_X = 0.25D;
    private static final double DOOR_PIVOT_Z = 0.8125D;
    public static BlockPos DOOR_CELL;
    public static MultiblockFace INPUT_PORT;
    public static BlockPos SLAG_CELL;
    public static BlockPos PRODUCT_CELL;

    static { ShapeData.readPois(ImmersiveFabrication.class, ImmersiveFabrication.MODID, "reverberatory_furnace", ReverberatoryLogic::loadPois); }

    @Override public void tickClient(IMultiblockContext<State> ctx) {
        Level level = ctx.getLevel().getRawLevel();
        if (!ctx.getState().active || level.getGameTime() % 4 != 0) { return; }
        BlockPos top = ctx.getLevel().toAbsolute(CHIMNEY);
        double x = top.getX() + 0.5;
        double y = top.getY() + 1.0;
        double z = top.getZ() + 0.5;
        ImmersiveConvergence.proxy.coloredSmoke(level, x, y, z, 0, 0.125, 0, 0.2F, 0.2F, 0.2F);
    }

    @Override public void tickServer(IMultiblockContext<State> ctx) {
        State state = ctx.getState();
        Level level = ctx.getLevel().getRawLevel();
        boolean wasActive = state.active;
        boolean wasStreaming = state.streaming;
        ReverberatoryRecipes.Match match = ReverberatoryRecipes.find(level, state.mode, state.inventory.get(INPUT_A), state.inventory.get(INPUT_B));
        state.streaming = match != null;
        boolean changed = false;
        boolean outputs = false;
        boolean blocked = false;
        if (!state.blockMode && state.pending > 0) {
            outputs = state.flushPending();
            blocked = state.pending > 0;
        }
        state.active = false;
        if (match == null) { state.progress = 0; }
        else if (!blocked && state.canOutput(match)) {
            if (state.burn == 0 && ReverberatoryRecipes.isFuel(state.inventory.get(FUEL_SLOT))) {
                state.burn = StoneMultiblocks.burnTime(state.inventory.get(FUEL_SLOT));
                state.burnMax = state.burn;
                ICUtils.consumeOne(state.inventory, FUEL_SLOT);
                changed = true;
            }
            if (state.burn > 0) {
                state.active = true;
                state.burn--;
                state.progress++;
                if (state.progress >= CYCLE_TICKS) {
                    state.complete(match);
                    outputs = true;
                }
            }
        }
        showActive(ctx, level, state.active);
        if (state.active != wasActive || state.streaming != wasStreaming || outputs || state.inputsChanged()) { ctx.requestMasterBESync(); }
        if (changed || outputs || state.active) { ctx.markMasterDirty(); }
    }

    private static void showActive(IMultiblockContext<State> ctx, Level level, boolean active) {
        BlockPos master = ctx.getLevel().toAbsolute(DOOR_CELL);
        BlockState shown = level.getBlockState(master);
        if (shown.hasProperty(ModProperties.ACTIVE) && shown.getValue(ModProperties.ACTIVE) != active) { level.setBlock(master, shown.setValue(ModProperties.ACTIVE, active), 3); }
    }

    @Override public <T> LazyOptional<T> getCapability(IMultiblockContext<State> ctx, CapabilityPosition position, Capability<T> cap) {
        if (cap != ForgeCapabilities.ITEM_HANDLER) { return LazyOptional.empty(); }
        State state = ctx.getState();
        if (StonePorts.at(INPUT_PORT, position)) { return state.inputCap.cast(ctx); }
        if (!exposed(ctx, position)) { return LazyOptional.empty(); }
        if (SLAG_CELL.equals(position.posInMultiblock())) { return state.slagCap.cast(ctx); }
        if (PRODUCT_CELL.equals(position.posInMultiblock())) { return state.productCap.cast(ctx); }
        return LazyOptional.empty();
    }

    private static boolean exposed(IMultiblockContext<State> ctx, CapabilityPosition position) {
        RelativeBlockFace side = position.side();
        if (side == null || side == RelativeBlockFace.UP) { return false; }
        BlockPos neighbor = side.offsetRelative(position.posInMultiblock(), 1);
        ShapeData shape = shape();
        boolean inside = neighbor.getX() >= 0 && neighbor.getY() >= 0 && neighbor.getZ() >= 0 && neighbor.getX() < shape.width && neighbor.getY() < shape.height && neighbor.getZ() < shape.length;
        return !inside || !ctx.getLevel().getBlockState(neighbor).is(IFabMultiblocks.REVERBERATORY.block().get());
    }

    @Override public InteractionResult click(IMultiblockContext<State> ctx, BlockPos posInMultiblock, Player player, InteractionHand hand, BlockHitResult absoluteHit, boolean isClient) {
        if (!DOOR_CELL.equals(posInMultiblock)) { return GUI.open(ctx, posInMultiblock, player, hand, isClient); }
        if (isClient) { return InteractionResult.SUCCESS; }
        State state = ctx.getState();
        long now = ctx.getLevel().getRawLevel().getGameTime();
        ItemStack held = player.getItemInHand(hand);
        if (!state.door.isOpen()) { state.door.set(true, now); }
        else if (held.isEmpty() || !insertHeld(state, player, held)) { state.door.set(false, now); }
        ctx.markDirtyAndSync();
        return InteractionResult.SUCCESS;
    }

    private static boolean insertHeld(State state, Player player, ItemStack held) {
        ItemStack remaining = state.input.insertItem(0, held, false);
        int accepted = held.getCount() - remaining.getCount();
        if (accepted > 0 && !player.getAbilities().instabuild) { held.shrink(accepted); }
        return accepted > 0;
    }

    @Override public void dropExtraItems(State state, Consumer<ItemStack> drop) {
        MultiBlockInventoryUtils.dropItems(state.slots, drop);
        if (state.pending > 0) {
            drop.accept(ItemHandlerHelper.copyStackWithSize(state.pendingOut, state.pending));
            state.pending = 0;
            state.pendingOut = ItemStack.EMPTY;
        }
    }

    @Override public State createInitialState(IInitialMultiblockContext<State> ctx) { return new State(ctx); }

    @Override public Function<BlockPos, VoxelShape> shapeGetter(ShapeType shapeType) { return shape().getter; }

    public static VoxelShape selection(@Nullable BlockEntity be, VoxelShape closed) { return StoneDoorShape.selection(be, closed, DOOR_CELL, State.class, state -> state.getDoor().isOpen(), ReverberatoryLogic::swungDoor); }

    private static VoxelShape swungDoor() { return StoneDoorShape.swung(Shapes.join(shape().getter.apply(DOOR_CELL), Shapes.create(DOOR_BOX), BooleanOp.ONLY_FIRST), List.of(DOOR_BOX), DOOR_PIVOT_X, DOOR_PIVOT_Z); }

    private static ShapeData shape() { return ShapeData.get(ImmersiveFabrication.class, ImmersiveFabrication.MODID, "reverberatory_furnace"); }

    private static void loadPois(List<PoIJSONSchema> pois) {
        DOOR_CELL = MultiblockPOIHelper.getPosList(pois, "master").get(0);
        INPUT_PORT = StonePorts.port(pois, "item_input0");
        SLAG_CELL = MultiblockPOIHelper.getPosList(pois, "item_output0").get(0);
        PRODUCT_CELL = MultiblockPOIHelper.getPosList(pois, "item_output1").get(0);
    }

    public static class State extends StoneState implements IDataReloadAware {
        private final NonNullList<ItemStack> inventory = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        private final StoneMultiblocks.Slots slots = new StoneMultiblocks.Slots(inventory, () -> {}, (slot, stack) -> true);
        private final Input input = new Input(this);
        private final StoredCapability<IItemHandler> inputCap;
        private final StoredCapability<IItemHandler> slagCap;
        private final StoredCapability<IItemHandler> productCap;
        private ReverberatoryMode mode = ReverberatoryMode.AUTOMATIC;
        private ItemStack pendingOut = ItemStack.EMPTY;
        private ItemStack shownA = ItemStack.EMPTY;
        private ItemStack shownB = ItemStack.EMPTY;
        private boolean blockMode;
        private final StoneDoor door = new StoneDoor();
        private boolean streaming;
        private boolean active;
        private int burn;
        private int burnMax;
        private int progress;
        private int pending;

        public State(IInitialMultiblockContext<State> ctx) {
            super(ctx);
            this.inputCap = new StoredCapability<>(input);
            this.slagCap = new StoredCapability<>(new ReverberatoryBasin(this::changed, this, SLAG_SLOT));
            this.productCap = new StoredCapability<>(new ReverberatoryBasin(this::changed, this, PRODUCT_SLOT));
        }

        @Override public void onDataReload(IInitialMultiblockContext<?> context) {}

        private boolean inputsChanged() {
            ItemStack a = inventory.get(INPUT_A);
            ItemStack b = inventory.get(INPUT_B);
            boolean same = ItemStack.isSameItemSameTags(a, shownA) && ItemStack.isSameItemSameTags(b, shownB);
            shownA = a.copy();
            shownB = b.copy();
            return !same;
        }

        private boolean flushPending() {
            int moved = Math.min(pending, room(inventory.get(PRODUCT_SLOT), pendingOut));
            if (moved <= 0) { return false; }
            add(PRODUCT_SLOT, ItemHandlerHelper.copyStackWithSize(pendingOut, moved));
            pending -= moved;
            if (pending == 0) { pendingOut = ItemStack.EMPTY; }
            return true;
        }

        private boolean canOutput(ReverberatoryRecipes.Match match) {
            ItemStack slag = match.recipe.slag();
            if (!slag.isEmpty() && room(inventory.get(SLAG_SLOT), slag) < slag.getCount()) { return false; }
            ItemStack ingot = match.recipe.ingot();
            ItemStack block = blockMode ? match.recipe.block() : ItemStack.EMPTY;
            if (block.isEmpty()) { return room(inventory.get(PRODUCT_SLOT), ingot) >= ingot.getCount(); }
            if (pending > 0 && !ItemHandlerHelper.canItemStacksStack(pendingOut, ingot)) { return false; }
            return pending + ingot.getCount() < BLOCK_INGOTS || room(inventory.get(PRODUCT_SLOT), block) >= block.getCount();
        }

        private void complete(ReverberatoryRecipes.Match match) {
            ICUtils.consumeOne(inventory, INPUT_A + match.first);
            if (match.second >= 0) { ICUtils.consumeOne(inventory, INPUT_A + match.second); }
            ItemStack slag = match.recipe.slag();
            if (!slag.isEmpty()) { add(SLAG_SLOT, slag); }
            ItemStack ingot = match.recipe.ingot();
            ItemStack block = blockMode ? match.recipe.block() : ItemStack.EMPTY;
            if (block.isEmpty()) { add(PRODUCT_SLOT, ingot); }
            else {
                pending += ingot.getCount();
                pendingOut = ItemHandlerHelper.copyStackWithSize(ingot, 1);
                while (pending >= BLOCK_INGOTS) {
                    add(PRODUCT_SLOT, block);
                    pending -= BLOCK_INGOTS;
                }
                if (pending == 0) { pendingOut = ItemStack.EMPTY; }
            }
            progress = 0;
        }

        private void add(int slot, ItemStack stack) {
            ItemStack current = inventory.get(slot);
            if (current.isEmpty()) { inventory.set(slot, stack.copy()); }
            else { current.grow(stack.getCount()); }
        }

        private static int room(ItemStack slot, ItemStack add) {
            if (add.isEmpty()) { return 0; }
            if (slot.isEmpty()) { return add.getMaxStackSize(); }
            return ItemHandlerHelper.canItemStacksStack(slot, add) ? slot.getMaxStackSize() - slot.getCount() : 0;
        }

        @Override public void writeSaveNBT(CompoundTag nbt) {
            StoneMultiblocks.writeInventory(nbt, inventory);
            nbt.putInt("burnRemaining", burn);
            nbt.putInt("totalBurnTime", burnMax);
            nbt.putInt("progress", progress);
            nbt.putInt("mode", mode.ordinal());
            nbt.putBoolean("blockMode", blockMode);
            nbt.putInt("pending", pending);
            if (pending > 0) { nbt.put("pendingOut", pendingOut.save(new CompoundTag())); }
            door.write(nbt);
            nbt.putBoolean("streaming", streaming);
            nbt.putBoolean("active", active);
        }

        @Override public void readSaveNBT(CompoundTag nbt) {
            StoneMultiblocks.readInventory(nbt, inventory);
            burn = nbt.getInt("burnRemaining");
            burnMax = nbt.getInt("totalBurnTime");
            progress = nbt.getInt("progress");
            mode = nbt.contains("mode") ? ReverberatoryMode.fromOrdinal(nbt.getInt("mode")) : ReverberatoryMode.AUTOMATIC;
            blockMode = nbt.getBoolean("blockMode");
            pending = Math.max(0, Math.min(BLOCK_INGOTS - 1, nbt.getInt("pending")));
            pendingOut = pending > 0 ? ItemStack.of(nbt.getCompound("pendingOut")) : ItemStack.EMPTY;
            door.read(nbt);
            streaming = nbt.getBoolean("streaming");
            active = nbt.getBoolean("active");
        }

        public NonNullList<ItemStack> getInventory() { return inventory; }

        public boolean isActive() { return active; }

        public ReverberatoryMode getMode() { return mode; }

        public void nextMode() {
            mode = mode.next();
            changed();
        }

        public boolean isBlockMode() { return blockMode; }

        public void toggleBlockMode() {
            blockMode = !blockMode;
            changed();
        }

        public int getProgress() { return progress; }

        public int getBurn() { return burn; }

        public int getBurnMax() { return burnMax; }

        public boolean isStreaming() { return streaming; }

        public StoneDoor getDoor() { return door; }

        public int getPending() { return pending; }
    }

    private static final class Input extends StoneItemInput {
        private final State state;

        private Input(State state) {
            super(state::changed);
            this.state = state;
        }

        @Override public int getSlots() { return 3; }

        @Override @Nonnull public ItemStack getStackInSlot(int slot) { return slot >= 0 && slot < 3 ? state.inventory.get(slot) : ItemStack.EMPTY; }

        @Override @Nonnull public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
            Level level = state.level();
            if (stack.isEmpty() || level == null) { return stack; }
            boolean fuel = ReverberatoryRecipes.isFuel(stack);
            if (!fuel && !accepts(level, stack)) { return stack; }
            ItemStack remaining = fuel ? insertStacked(state.inventory.subList(FUEL_SLOT, INPUT_A), 0, stack, simulate) : stack;
            if (!remaining.isEmpty() && accepts(level, remaining)) { remaining = insertInput(remaining, simulate); }
            if (!simulate && remaining.getCount() < stack.getCount()) { sync(); }
            return remaining;
        }

        private boolean accepts(Level level, ItemStack stack) { return ReverberatoryRecipes.accepts(level, state.mode, stack, state.inventory.get(INPUT_A), state.inventory.get(INPUT_B)); }

        private ItemStack insertInput(ItemStack stack, boolean simulate) {
            ItemStack remaining = insertStacked(state.inventory.subList(INPUT_A, INPUT_B), 0, stack, simulate);
            return remaining.getCount() == stack.getCount() ? insertStacked(state.inventory.subList(INPUT_B, INPUT_B + 1), 0, stack, simulate) : remaining;
        }
    }
}
