package mctmods.immersivefabrication.common.multiblocks.stone.logic;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.multiblocks.stone.types.ReverberatoryFurnaceType;
import mctmods.immersivefabrication.common.recipes.ReverberatoryRecipes;
import mctmods.immersivefabrication.core.registration.IFabMenuTypes;
import mctmods.immersivefabrication.core.registration.IFabMultiblocks;

import com.immersiveconvergence.ImmersiveConvergence;
import com.immersiveconvergence.api.multiblock.ICDoor;
import com.immersiveconvergence.api.multiblock.ICDoorShape;
import com.immersiveconvergence.api.multiblock.IDataReloadAware;
import com.immersiveconvergence.api.multiblock.MultiblockPOIHelper;
import com.immersiveconvergence.api.multiblock.MultiblockPartBlockNonMirrorActive;
import com.immersiveconvergence.api.multiblock.PoIJSONSchema;
import com.immersiveconvergence.api.multiblock.ShapeData;
import com.immersiveconvergence.api.multiblock.blocks.component.IClientTickableComponent;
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
import com.immersiveconvergence.api.util.ICItemUtils;
import com.immersiveconvergence.api.util.ICStackingInput;
import com.immersiveconvergence.api.util.ICUtils;
import com.immersiveconvergence.api.util.MultiBlockInventoryUtils;
import com.immersiveconvergence.api.util.SlotRangeItemHandler;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

public class ReverberatoryFurnaceLogic implements IMultiblockLogic<ReverberatoryFurnaceLogic.State>, IServerTickableComponent<ReverberatoryFurnaceLogic.State>, IClientTickableComponent<ReverberatoryFurnaceLogic.State> {
    public static final int CYCLE_TICKS = 80;
    public static final int SLOTS = 6;
    public static final int FUEL_SLOT = 0;
    public static final int INPUT_A = 1;
    public static final int INPUT_B = 2;
    public static final int SLAG_SLOT = 3;
    public static final int PRODUCT_SLOT = 4;
    public static final int LEFTOVER_SLOT = 5;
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

    static { ShapeData.readPois(ImmersiveFabrication.class, ImmersiveFabrication.MODID, "reverberatory_furnace", ReverberatoryFurnaceLogic::loadPois); }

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
        boolean wasSlagging = state.slagging;
        boolean changed = false;
        boolean outputs = false;
        boolean blocked = false;
        ReverberatoryRecipes.Match match = state.startable(level);
        if (state.applyRequests(match == null)) {
            outputs = true;
            match = state.startable(level);
        }
        if (state.runLeft == 0 && state.pending > 0 && (!state.blockMode || match != null && !ItemHandlerHelper.canItemStacksStack(state.pendingOut, match.recipe.ingot()))) {
            outputs |= state.flushPending();
            blocked = state.pending > 0;
        }
        state.active = false;
        if (state.runLeft == 0 && match == null) { state.progress = 0; }
        else if (!blocked && state.canOutput(state.ingotOf(match), state.slagOf(match), state.blockOf(match))) {
            if (state.burn == 0 && ReverberatoryRecipes.isFuel(state.inventory.get(FUEL_SLOT))) {
                state.burn = ForgeHooks.getBurnTime(state.inventory.get(FUEL_SLOT), null);
                state.burnMax = state.burn;
                ICUtils.consumeOne(state.inventory, FUEL_SLOT);
                changed = true;
            }
            if (state.burn > 0) {
                if (match != null) { state.startRun(match); }
                state.active = true;
                state.burn--;
                state.progress++;
                if (state.progress >= CYCLE_TICKS) {
                    state.complete();
                    outputs = true;
                }
            }
        }
        state.streaming = state.active;
        state.slagging = state.active && !state.slagOf(match).isEmpty();
        state.updateFill(match);
        MultiblockPartBlockNonMirrorActive.show(ctx, DOOR_CELL, state.active);
        if (state.active != wasActive || state.streaming != wasStreaming || state.slagging != wasSlagging || outputs || state.inputsChanged()) { ctx.requestMasterBESync(); }
        if (changed || outputs || state.active) { ctx.markMasterDirty(); }
    }

    @Override public <T> LazyOptional<T> getCapability(IMultiblockContext<State> ctx, CapabilityPosition position, Capability<T> cap) {
        if (cap != ForgeCapabilities.ITEM_HANDLER) { return LazyOptional.empty(); }
        State state = ctx.getState();
        if (INPUT_PORT.at(position)) { return state.inputCap.cast(ctx); }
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
        State state = ctx.getState();
        if (!DOOR_CELL.equals(posInMultiblock)) {
            int slot = hand == InteractionHand.MAIN_HAND && player.getItemInHand(hand).isEmpty() ? state.takeSlot(posInMultiblock) : -1;
            if (slot < 0) { return GUI.click(ctx, posInMultiblock, player, hand, absoluteHit, isClient); }
            if (!isClient) {
                ItemStack taken = state.inventory.get(slot);
                state.inventory.set(slot, ItemStack.EMPTY);
                ICItemUtils.giveBack(player, hand, taken);
                ctx.markDirtyAndSync();
            }
            return InteractionResult.SUCCESS;
        }
        if (isClient) { return InteractionResult.SUCCESS; }
        long now = ctx.getLevel().getRawLevel().getGameTime();
        ItemStack held = player.getItemInHand(hand);
        if (!state.door.isOpen()) { state.door.set(true, now); }
        else if (held.isEmpty() || ICItemUtils.heldRefused(state.input, player, held)) { state.door.set(false, now); }
        ctx.markDirtyAndSync();
        return InteractionResult.SUCCESS;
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

    public static VoxelShape selection(@Nullable BlockEntity be, VoxelShape closed) { return ICDoorShape.selection(be, closed, DOOR_CELL, State.class, state -> state.getDoor().isOpen(), ReverberatoryFurnaceLogic::swungDoor); }

    private static VoxelShape swungDoor() { return ICDoorShape.swung(Shapes.join(shape().getter.apply(DOOR_CELL), Shapes.create(DOOR_BOX), BooleanOp.ONLY_FIRST), List.of(DOOR_BOX), DOOR_PIVOT_X, DOOR_PIVOT_Z); }

    private static ShapeData shape() { return ShapeData.get(ImmersiveFabrication.class, ImmersiveFabrication.MODID, "reverberatory_furnace"); }

    private static void loadPois(List<PoIJSONSchema> pois) {
        DOOR_CELL = MultiblockPOIHelper.getPosList(pois, "master").get(0);
        INPUT_PORT = MultiblockFace.ofPoi(pois, "item_input0");
        SLAG_CELL = MultiblockPOIHelper.getPosList(pois, "item_output0").get(0);
        PRODUCT_CELL = MultiblockPOIHelper.getPosList(pois, "item_output1").get(0);
    }

    public static class State implements IMultiblockState, IDataReloadAware {
        private final Supplier<Level> level;
        private final Runnable markDirty;
        private final NonNullList<ItemStack> inventory = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        private final ConstrainedItemHandler slots;
        private final Input input;
        private final StoredCapability<IItemHandler> inputCap;
        private final StoredCapability<IItemHandler> slagCap;
        private final StoredCapability<IItemHandler> productCap;
        private ReverberatoryFurnaceType mode = ReverberatoryFurnaceType.AUTOMATIC;
        private ItemStack pendingOut = ItemStack.EMPTY;
        private ItemStack shownA = ItemStack.EMPTY;
        private ItemStack shownB = ItemStack.EMPTY;
        private boolean blockMode;
        private ReverberatoryFurnaceType requestedMode;
        private int requestedBlock = -1;
        private final ICDoor door = new ICDoor();
        private boolean streaming;
        private boolean slagging;
        private boolean active;
        private int burn;
        private int burnMax;
        private int progress;
        private int fill;
        private int pending;
        private int runLeft;
        private ItemStack runIngot = ItemStack.EMPTY;
        private ItemStack runSlag = ItemStack.EMPTY;
        private ItemStack runBlock = ItemStack.EMPTY;

        public State(IInitialMultiblockContext<State> ctx) {
            this.level = ctx.levelSupplier();
            this.markDirty = ctx.getMarkDirtyRunnable();
            this.slots = new ConstrainedItemHandler(inventory, Collections.nCopies(SLOTS, ConstrainedItemHandler.IOConstraint.INPUT), markDirty);
            this.input = new Input(this);
            this.inputCap = new StoredCapability<>(input);
            this.slagCap = new StoredCapability<>(new SlotRangeItemHandler(slots, false, true, List.of(new SlotRangeItemHandler.IntRange(SLAG_SLOT, SLAG_SLOT + 1))));
            this.productCap = new StoredCapability<>(new SlotRangeItemHandler(slots, false, true, List.of(new SlotRangeItemHandler.IntRange(PRODUCT_SLOT, LEFTOVER_SLOT + 1))));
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

        private ReverberatoryRecipes.Match startable(Level level) {
            if (runLeft > 0) { return null; }
            ReverberatoryRecipes.Match match = ReverberatoryRecipes.find(level, mode, inventory.get(INPUT_A), inventory.get(INPUT_B));
            if (match == null) { return null; }
            int cycles = cyclesOf(match.recipe.ingot(), match.recipe.block());
            boolean stocked = inventory.get(INPUT_A + match.first).getCount() >= cycles && (match.second < 0 || inventory.get(INPUT_A + match.second).getCount() >= cycles);
            return stocked ? match : null;
        }

        private int cyclesOf(ItemStack ingot, ItemStack block) { return !blockMode || block.isEmpty() ? 1 : (BLOCK_INGOTS + ingot.getCount() - 1) / ingot.getCount(); }

        private ItemStack ingotOf(ReverberatoryRecipes.Match match) { return runLeft > 0 ? runIngot : match == null ? ItemStack.EMPTY : match.recipe.ingot(); }

        private ItemStack slagOf(ReverberatoryRecipes.Match match) { return runLeft > 0 ? runSlag : match == null ? ItemStack.EMPTY : match.recipe.slag(); }

        private ItemStack blockOf(ReverberatoryRecipes.Match match) {
            if (!blockMode) { return ItemStack.EMPTY; }
            return runLeft > 0 ? runBlock : match == null ? ItemStack.EMPTY : match.recipe.block();
        }

        private void startRun(ReverberatoryRecipes.Match match) {
            runIngot = match.recipe.ingot();
            runSlag = match.recipe.slag();
            runBlock = match.recipe.block();
            runLeft = cyclesOf(runIngot, runBlock);
            for (int i = 0; i < runLeft; i++) {
                ICUtils.consumeOne(inventory, INPUT_A + match.first);
                if (match.second >= 0) { ICUtils.consumeOne(inventory, INPUT_A + match.second); }
            }
        }

        private void updateFill(ReverberatoryRecipes.Match match) {
            ItemStack ingot = ingotOf(match);
            if (ingot.isEmpty() || blockOf(match).isEmpty()) { fill = progress * 1000 / CYCLE_TICKS; }
            else { fill = Math.min(1000, (pending * CYCLE_TICKS + progress * ingot.getCount()) * 1000 / (BLOCK_INGOTS * CYCLE_TICKS)); }
        }

        private boolean flushPending() {
            int moved = Math.min(pending, room(inventory.get(LEFTOVER_SLOT), pendingOut));
            if (moved <= 0) { return false; }
            add(LEFTOVER_SLOT, ItemHandlerHelper.copyStackWithSize(pendingOut, moved));
            pending -= moved;
            if (pending == 0) { pendingOut = ItemStack.EMPTY; }
            return true;
        }

        private boolean canOutput(ItemStack ingot, ItemStack slag, ItemStack block) {
            if (!slag.isEmpty() && room(inventory.get(SLAG_SLOT), slag) < slag.getCount()) { return false; }
            if (block.isEmpty()) { return outSlot(ingot, ingot.getCount()) >= 0; }
            if (pending > 0 && !ItemHandlerHelper.canItemStacksStack(pendingOut, ingot)) { return false; }
            int total = pending + ingot.getCount();
            if (total < BLOCK_INGOTS) { return true; }
            int left = total % BLOCK_INGOTS;
            return blockSlot(block, ingot, left) >= 0;
        }

        private int blockSlot(ItemStack block, ItemStack ingot, int left) {
            for (int slot : new int[]{PRODUCT_SLOT, LEFTOVER_SLOT}) {
                int other = slot == PRODUCT_SLOT ? LEFTOVER_SLOT : PRODUCT_SLOT;
                if (room(inventory.get(slot), block) >= block.getCount() && (left == 0 || room(inventory.get(other), ingot) >= left)) { return slot; }
            }
            return -1;
        }

        private int outSlot(ItemStack stack, int count) {
            if (room(inventory.get(PRODUCT_SLOT), stack) >= count) { return PRODUCT_SLOT; }
            return room(inventory.get(LEFTOVER_SLOT), stack) >= count ? LEFTOVER_SLOT : -1;
        }

        private boolean applyRequests(boolean idle) {
            boolean applied = false;
            if (requestedMode != null && progress == 0 && runLeft == 0) {
                mode = requestedMode;
                requestedMode = null;
                applied = true;
            }
            if (requestedBlock >= 0 && progress == 0 && runLeft == 0 && (pending == 0 || idle)) {
                blockMode = requestedBlock == 1;
                requestedBlock = -1;
                applied = true;
            }
            return applied;
        }

        private void complete() {
            ItemStack slag = runSlag;
            ItemStack ingot = runIngot;
            ItemStack block = blockMode ? runBlock : ItemStack.EMPTY;
            runLeft--;
            if (!slag.isEmpty()) { add(SLAG_SLOT, slag); }
            if (block.isEmpty()) { add(outSlot(ingot, ingot.getCount()), ingot); }
            else {
                pending += ingot.getCount();
                pendingOut = ItemHandlerHelper.copyStackWithSize(ingot, 1);
                int slot = pending >= BLOCK_INGOTS ? blockSlot(block, pendingOut, pending % BLOCK_INGOTS) : -1;
                while (pending >= BLOCK_INGOTS) {
                    add(slot, block);
                    pending -= BLOCK_INGOTS;
                }
                if (slot >= 0 && pending > 0) {
                    add(slot == PRODUCT_SLOT ? LEFTOVER_SLOT : PRODUCT_SLOT, ItemHandlerHelper.copyStackWithSize(pendingOut, pending));
                    pending = 0;
                }
                if (pending == 0) { pendingOut = ItemStack.EMPTY; }
            }
            if (runLeft == 0) {
                runIngot = ItemStack.EMPTY;
                runSlag = ItemStack.EMPTY;
                runBlock = ItemStack.EMPTY;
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
            nbt.put("inventory", slots.saveItems());
            nbt.putInt("burnRemaining", burn);
            nbt.putInt("totalBurnTime", burnMax);
            nbt.putInt("progress", progress);
            nbt.putInt("mode", mode.ordinal());
            nbt.putBoolean("blockMode", blockMode);
            nbt.putInt("requestedMode", requestedMode == null ? -1 : requestedMode.ordinal());
            nbt.putInt("requestedBlock", requestedBlock);
            nbt.putInt("pending", pending);
            if (pending > 0) { nbt.put("pendingOut", pendingOut.save(new CompoundTag())); }
            nbt.putInt("runLeft", runLeft);
            if (runLeft > 0) {
                nbt.put("runIngot", runIngot.save(new CompoundTag()));
                nbt.put("runSlag", runSlag.save(new CompoundTag()));
                nbt.put("runBlock", runBlock.save(new CompoundTag()));
            }
            door.write(nbt);
            nbt.putBoolean("streaming", streaming);
            nbt.putBoolean("slagging", slagging);
            nbt.putBoolean("active", active);
        }

        @Override public void readSaveNBT(CompoundTag nbt) {
            slots.loadItems(nbt.getList("inventory", Tag.TAG_COMPOUND));
            burn = nbt.getInt("burnRemaining");
            burnMax = nbt.getInt("totalBurnTime");
            progress = nbt.getInt("progress");
            mode = nbt.contains("mode") ? ReverberatoryFurnaceType.fromOrdinal(nbt.getInt("mode")) : ReverberatoryFurnaceType.AUTOMATIC;
            blockMode = nbt.getBoolean("blockMode");
            requestedMode = nbt.contains("requestedMode") && nbt.getInt("requestedMode") >= 0 ? ReverberatoryFurnaceType.fromOrdinal(nbt.getInt("requestedMode")) : null;
            requestedBlock = nbt.contains("requestedBlock") ? nbt.getInt("requestedBlock") : -1;
            pending = Math.max(0, Math.min(BLOCK_INGOTS - 1, nbt.getInt("pending")));
            pendingOut = pending > 0 ? ItemStack.of(nbt.getCompound("pendingOut")) : ItemStack.EMPTY;
            runLeft = Math.max(0, nbt.getInt("runLeft"));
            runIngot = runLeft > 0 ? ItemStack.of(nbt.getCompound("runIngot")) : ItemStack.EMPTY;
            runSlag = runLeft > 0 ? ItemStack.of(nbt.getCompound("runSlag")) : ItemStack.EMPTY;
            runBlock = runLeft > 0 ? ItemStack.of(nbt.getCompound("runBlock")) : ItemStack.EMPTY;
            door.read(nbt);
            streaming = nbt.getBoolean("streaming");
            slagging = nbt.getBoolean("slagging");
            active = nbt.getBoolean("active");
        }

        @Override public void writeSyncNBT(CompoundTag nbt) { writeSaveNBT(nbt); }

        @Override public void readSyncNBT(CompoundTag nbt) { readSaveNBT(nbt); }

        public NonNullList<ItemStack> getInventory() { return inventory; }

        private int takeSlot(BlockPos cell) {
            if (SLAG_CELL.equals(cell)) { return inventory.get(SLAG_SLOT).isEmpty() ? -1 : SLAG_SLOT; }
            if (!PRODUCT_CELL.equals(cell)) { return -1; }
            for (int slot : new int[]{PRODUCT_SLOT, LEFTOVER_SLOT}) {
                if (inventory.get(slot).getItem() instanceof BlockItem) { return slot; }
            }
            for (int slot : new int[]{PRODUCT_SLOT, LEFTOVER_SLOT}) {
                if (!inventory.get(slot).isEmpty()) { return slot; }
            }
            return -1;
        }

        public boolean isActive() { return active; }

        public ReverberatoryFurnaceType getShownMode() { return requestedMode != null ? requestedMode : mode; }

        public void nextMode() {
            requestedMode = getShownMode().next();
            if (requestedMode == mode) { requestedMode = null; }
            applyRequests(false);
            markDirty.run();
        }

        public boolean isBlockMode() { return blockMode; }

        public boolean isShownBlockMode() { return requestedBlock >= 0 ? requestedBlock == 1 : blockMode; }

        public void toggleBlockMode() {
            requestedBlock = isShownBlockMode() ? 0 : 1;
            if ((requestedBlock == 1) == blockMode) { requestedBlock = -1; }
            applyRequests(false);
            markDirty.run();
        }

        public int getFill() { return fill; }

        public int getBurn() { return burn; }

        public int getBurnMax() { return burnMax; }

        public boolean isStreaming() { return streaming; }

        public boolean isSlagging() { return slagging; }

        public ICDoor getDoor() { return door; }

        public int getPending() { return pending; }
    }

    private static final class Input extends ICStackingInput {
        private final State state;

        private Input(State state) {
            super(state.markDirty);
            this.state = state;
        }

        @Override public int getSlots() { return 3; }

        @Override @Nonnull public ItemStack getStackInSlot(int slot) { return slot >= 0 && slot < 3 ? state.inventory.get(slot) : ItemStack.EMPTY; }

        @Override @Nonnull public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
            Level level = state.level.get();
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
