package mctmods.immersivefabrication.common.multiblocks.stone.logic;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.core.registration.IFabBlocks;
import mctmods.immersivefabrication.core.registration.IFabFluids;
import mctmods.immersivefabrication.core.registration.IFabMenuTypes;

import com.immersiveconvergence.api.ICIntegration;
import com.immersiveconvergence.api.block.ModProperties;
import com.immersiveconvergence.api.multiblock.ICDoor;
import com.immersiveconvergence.api.multiblock.ICDoorShape;
import com.immersiveconvergence.api.multiblock.IDataReloadAware;
import com.immersiveconvergence.api.multiblock.IFluidOutputPump;
import com.immersiveconvergence.api.multiblock.MultiblockPOIHelper;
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
import com.immersiveconvergence.api.multiblock.util.CapabilityReference;
import com.immersiveconvergence.api.util.ConstrainedItemHandler;
import com.immersiveconvergence.api.util.ICItemUtils;
import com.immersiveconvergence.api.util.ICStackingInput;
import com.immersiveconvergence.api.util.ICUtils;
import com.immersiveconvergence.api.util.MarkableFluidTank;
import com.immersiveconvergence.api.util.MultiBlockInventoryUtils;
import com.immersiveconvergence.api.util.MultiTankFluidHandler;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.registries.ForgeRegistries;

public class CokeOvenLogic implements IMultiblockLogic<CokeOvenLogic.State>, IServerTickableComponent<CokeOvenLogic.State>, IClientTickableComponent<CokeOvenLogic.State>, IFluidOutputPump<CokeOvenLogic.State> {
    public static final int TANK = 8000;
    public static final int COOK_UNITS = 19200;
    public static final int GAS_PER_BLOCK = 2000;
    public static final int FLUE_BURN_TICKS_PER_MB = 4;
    private static final int FIRE_TICKS = 60;
    public static final TagKey<Item> COAL_BLOCK = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", "storage_blocks/coal"));
    private static final TagKey<Item> COKE_BLOCK = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", "storage_blocks/coal_coke"));
    private static final ResourceLocation FLUE_GAS = ResourceLocation.fromNamespaceAndPath("immersivetechnology", "flue_gas");
    public static BlockPos DOOR_CELL;
    public static BlockPos CHAMBER_CELL;
    private static BlockPos MASTER_CELL;
    public static MultiblockFace RCOG_PORT;
    public static MultiblockFace FLUE_PORT;
    public static MultiblockFace ITEM_INPUT_PORT;
    public static MultiblockFace ITEM_OUTPUT_PORT;
    private static final MultiblockGui<State> GUI = new MultiblockGui<>(IFabMenuTypes.COKE_OVEN);

    static { ShapeData.readPois(ImmersiveFabrication.class, ImmersiveFabrication.MODID, "coke_oven", CokeOvenLogic::loadPois); }

    @Override public void tickClient(IMultiblockContext<State> ctx) {
        Level level = ctx.getLevel().getRawLevel();
        if (ctx.getState().fire <= 0 || level.getGameTime() % 3 != 0) { return; }
        BlockPos chamber = ctx.getLevel().toAbsolute(CHAMBER_CELL);
        RandomSource random = level.random;
        level.addParticle(ParticleTypes.FLAME, chamber.getX() + 0.3 + random.nextDouble() * 0.4, chamber.getY() + 0.2 + random.nextDouble() * 0.4, chamber.getZ() + 0.3 + random.nextDouble() * 0.4, 0.0, 0.02, 0.0);
    }

    @Override public void tickServer(IMultiblockContext<State> ctx) {
        State state = ctx.getState();
        boolean wasActive = state.isActive();
        boolean wasPaused = state.paused;
        boolean wanted = isCoalBlock(state.getChamber()) && !state.isDoorOpen();
        int[] burnTimes = new int[2];
        for (int i = 0; i < 2; i++) { burnTimes[i] = ForgeHooks.getBurnTime(state.inventory.get(i + 1), null); }
        Fluid flueFluid = flueGas();
        boolean flueExists = flueFluid != Fluids.EMPTY;
        State.Result result = state.tick(wanted, burnTimes, state.rcog.getFluidAmount(), state.flue.getFluidAmount(), flueExists);
        boolean changed = result.finished;
        for (int i = 0; i < 2; i++) {
            if (result.consume[i]) {
                ICUtils.consumeOne(state.inventory, i + 1);
                changed = true;
            }
        }
        if (result.gas > 0) { state.rcog.fill(new FluidStack(coalGas(), result.gas), FluidAction.EXECUTE); }
        if (result.flue > 0 && flueExists) { state.flue.fill(new FluidStack(flueFluid, result.flue), FluidAction.EXECUTE); }
        if (result.finished) { state.setChamber(cokeBlock()); }
        long time = ctx.getLevel().getRawLevel().getGameTime();
        boolean pushed = time % 8 == 0 && pushCoke(state);
        changed |= pushed;
        pumpOutputs(ctx);
        if (state.fire > 0) {
            state.fire--;
            changed = true;
        }
        boolean active = state.isActive();
        if (active != wasActive) { showActive(ctx, ctx.getLevel().getRawLevel(), active); }
        if (active != wasActive || state.paused != wasPaused || result.finished || pushed || active && time % 8 == 0) { ctx.requestMasterBESync(); }
        if (changed || active) { ctx.markMasterDirty(); }
    }

    private static void showActive(IMultiblockContext<State> ctx, Level level, boolean active) {
        BlockPos master = ctx.getLevel().toAbsolute(MASTER_CELL);
        BlockState shown = level.getBlockState(master);
        if (shown.hasProperty(ModProperties.ACTIVE) && shown.getValue(ModProperties.ACTIVE) != active) { level.setBlock(master, shown.setValue(ModProperties.ACTIVE, active), 3); }
    }

    @Override public <T> LazyOptional<T> getCapability(IMultiblockContext<State> ctx, CapabilityPosition position, Capability<T> cap) {
        State state = ctx.getState();
        if (cap == ForgeCapabilities.ITEM_HANDLER && ITEM_INPUT_PORT.at(position)) { return state.inputCap.cast(ctx); }
        if (cap == ForgeCapabilities.FLUID_HANDLER && RCOG_PORT.at(position)) { return state.rcogCap.cast(ctx); }
        if (cap == ForgeCapabilities.FLUID_HANDLER && FLUE_PORT.at(position)) { return state.flueCap.cast(ctx); }
        return LazyOptional.empty();
    }

    @Override public InteractionResult click(IMultiblockContext<State> ctx, BlockPos posInMultiblock, Player player, InteractionHand hand, BlockHitResult absoluteHit, boolean isClient) {
        InteractionResult door = use(ctx, posInMultiblock, player, hand, absoluteHit.getDirection(), isClient);
        if (door != InteractionResult.PASS) { return door; }
        return GUI.click(ctx, posInMultiblock, player, hand, absoluteHit, isClient);
    }

    @Override public void dropExtraItems(State state, Consumer<ItemStack> drop) { MultiBlockInventoryUtils.dropItems(state.slots, drop); }

    @Override public State createInitialState(IInitialMultiblockContext<State> ctx) { return new State(ctx); }

    @Override public Function<BlockPos, VoxelShape> shapeGetter(ShapeType shapeType) { return shape().getter; }

    private static ShapeData shape() { return ShapeData.get(ImmersiveFabrication.class, ImmersiveFabrication.MODID, "coke_oven"); }

    @Override public List<BlockPos> getOutputPositions() { return List.of(RCOG_PORT.posInMultiblock(), FLUE_PORT.posInMultiblock()); }

    @Override public Direction getOutputDirection(IMultiblockContext<State> ctx) { return ctx.getLevel().toAbsolute(RCOG_PORT.face()); }

    @Override public List<RelativeBlockFace> getOutputFacings() { return List.of(RCOG_PORT.face(), FLUE_PORT.face()); }

    @Override public List<MarkableFluidTank> getOutputTanks(State state) { return List.of(state.rcog, state.flue); }

    private static void loadPois(List<PoIJSONSchema> pois) {
        DOOR_CELL = MultiblockPOIHelper.getPosList(pois, "trigger").get(0);
        MASTER_CELL = MultiblockPOIHelper.getPosList(pois, "master").get(0);
        CHAMBER_CELL = RelativeBlockFace.FRONT.offsetRelative(MASTER_CELL, 1);
        RCOG_PORT = MultiblockFace.ofPoi(pois, "fluid_output0");
        FLUE_PORT = MultiblockFace.ofPoi(pois, "fluid_output1");
        ITEM_INPUT_PORT = MultiblockFace.ofPoi(pois, "item_input0");
        ITEM_OUTPUT_PORT = MultiblockFace.ofPoi(pois, "item_output0");
    }

    public static VoxelShape selection(@Nullable BlockEntity be, VoxelShape closed) { return ICDoorShape.selection(be, closed, DOOR_CELL, State.class, State::isDoorOpen, CokeOvenLogic::swungDoor); }

    private static VoxelShape swungDoor() { return ICDoorShape.swung(Shapes.block(), shape().getter.apply(DOOR_CELL).toAabbs().stream().filter(box -> box.minZ >= 1.0D).toList(), 0.0D, 1.0D); }

    private static InteractionResult use(IMultiblockContext<State> ctx, BlockPos cell, Player player, InteractionHand hand, Direction side, boolean isClient) {
        State state = ctx.getState();
        Direction face = ctx.getLevel().getOrientation().front().getOpposite();
        boolean inside = state.isDoorOpen() && side == face && ctx.getLevel().toAbsolute(cell).equals(ctx.getLevel().toAbsolute(DOOR_CELL).relative(face.getClockWise()));
        if (!DOOR_CELL.equals(cell) && !inside) { return InteractionResult.PASS; }
        if (isClient) { return InteractionResult.SUCCESS; }
        long now = ctx.getLevel().getRawLevel().getGameTime();
        ItemStack held = player.getItemInHand(hand);
        ItemStack chamber = state.getChamber();
        if (!state.isDoorOpen()) {
            if (state.progress > 0 && isCoalBlock(chamber)) {
                state.setChamber(ItemStack.EMPTY);
                state.lose();
                state.setFire(FIRE_TICKS);
            }
            state.getDoor().set(true, now);
        }
        else if (isCokeBlock(chamber)) {
            ICItemUtils.giveBack(player, hand, chamber);
            state.setChamber(ItemStack.EMPTY);
        }
        else {
            if (chamber.isEmpty() && isCoalBlock(held)) {
                state.setChamber(ItemHandlerHelper.copyStackWithSize(held, 1));
                if (!player.getAbilities().instabuild) { held.shrink(1); }
            }
            state.getDoor().set(false, now);
        }
        ctx.markDirtyAndSync();
        return InteractionResult.SUCCESS;
    }

    private static boolean pushCoke(State state) {
        if (!isCokeBlock(state.getChamber())) { return false; }
        for (CapabilityReference<IItemHandler> target : state.getCokeTargets()) {
            IItemHandler handler = target.getNullable();
            if (handler == null || !ICItemUtils.insertStackIntoInventory(handler, ItemHandlerHelper.copyStackWithSize(state.getChamber(), 1), false).isEmpty()) { continue; }
            state.setChamber(ItemStack.EMPTY);
            return true;
        }
        return false;
    }

    public static ItemStack cokeBlock() {
        ItemStack preferred = ICIntegration.cokeBlock();
        return preferred.isEmpty() ? new ItemStack(IFabBlocks.ENTRIES.get("coal_coke_block").get()) : preferred;
    }

    public static boolean isCoalBlock(ItemStack stack) { return stack.is(COAL_BLOCK); }

    public static boolean isCokeBlock(ItemStack stack) { return stack.is(COKE_BLOCK); }

    public static List<ConstrainedItemHandler.IOConstraint> slotConstraints() {
        ConstrainedItemHandler.IOConstraint fuel = ConstrainedItemHandler.IOConstraint.input(stack -> ForgeHooks.getBurnTime(stack, null) > 0);
        return List.of(ConstrainedItemHandler.IOConstraint.input(CokeOvenLogic::isCoalBlock), fuel, fuel);
    }

    public static Fluid flueGas() {
        Fluid fluid = ForgeRegistries.FLUIDS.getValue(FLUE_GAS);
        return fluid == null ? Fluids.EMPTY : fluid;
    }

    public static Fluid coalGas() { return IFabFluids.COAL_GAS.getStillGetter().get(); }

    public static class State implements IMultiblockState, IDataReloadAware {
        private final Runnable markDirty;
        private final NonNullList<ItemStack> inventory = NonNullList.withSize(3, ItemStack.EMPTY);
        private final ConstrainedItemHandler slots;
        private final MarkableFluidTank rcog;
        private final MarkableFluidTank flue;
        private final ICDoor door = new ICDoor();
        private int fire;
        private int fuelNext;
        private int progress;
        private int flueRemainder;
        private final int[] burn = new int[2];
        private final int[] burnMax = new int[2];
        private boolean paused;
        private boolean stepped;
        private final StoredCapability<IItemHandler> inputCap;
        private final StoredCapability<IFluidHandler> rcogCap;
        private final StoredCapability<IFluidHandler> flueCap;
        private List<CapabilityReference<IItemHandler>> cokeTargets;

        public State(IInitialMultiblockContext<State> ctx) {
            this.markDirty = ctx.getMarkDirtyRunnable();
            this.rcog = new MarkableFluidTank(TANK, v -> markDirty.run());
            this.flue = new MarkableFluidTank(TANK, v -> markDirty.run());
            this.inputCap = new StoredCapability<>(new Input(this));
            this.rcogCap = new StoredCapability<>(MultiTankFluidHandler.drainOnly(rcog, null));
            this.flueCap = new StoredCapability<>(MultiTankFluidHandler.drainOnly(flue, null));
            this.slots = new ConstrainedItemHandler(inventory, slotConstraints(), markDirty);
            bind(ctx);
        }

        @Override public void onDataReload(IInitialMultiblockContext<?> context) { bind(context); }

        private void bind(IInitialMultiblockContext<?> ctx) { this.cokeTargets = cokeTargets(ctx); }

        private static List<CapabilityReference<IItemHandler>> cokeTargets(IInitialMultiblockContext<?> ctx) {
            ShapeData shape = shape();
            List<CapabilityReference<IItemHandler>> targets = new ArrayList<>();
            targets.add(ctx.getCapabilityAt(ForgeCapabilities.ITEM_HANDLER, MultiblockPOIHelper.opposing(ITEM_OUTPUT_PORT.face(), ITEM_OUTPUT_PORT.posInMultiblock())));
            for (int z = 0; z < shape.length; z++) {
                for (int x = 0; x < shape.width; x++) {
                    BlockPos cell = new BlockPos(x, 0, z);
                    if (!cell.equals(ITEM_OUTPUT_PORT.posInMultiblock())) { targets.add(ctx.getCapabilityAt(ForgeCapabilities.ITEM_HANDLER, MultiblockPOIHelper.opposing(RelativeBlockFace.DOWN, cell))); }
                }
            }
            return targets;
        }

        @Override public void writeSaveNBT(CompoundTag nbt) {
            nbt.put("inventory", slots.saveItems());
            writeCookingNBT(nbt);
            nbt.putInt("fuelNext", fuelNext);
            door.write(nbt);
            nbt.putInt("fire", fire);
            nbt.put("tank0", rcog.writeToNBT(new CompoundTag()));
            nbt.put("tank1", flue.writeToNBT(new CompoundTag()));
        }

        @Override public void readSaveNBT(CompoundTag nbt) {
            slots.loadItems(nbt.getList("inventory", Tag.TAG_COMPOUND));
            readCookingNBT(nbt);
            fuelNext = nbt.getInt("fuelNext");
            door.read(nbt);
            fire = nbt.getInt("fire");
            rcog.readFromNBT(nbt.getCompound("tank0"));
            flue.readFromNBT(nbt.getCompound("tank1"));
        }

        @Override public void writeSyncNBT(CompoundTag nbt) { writeSaveNBT(nbt); }

        @Override public void readSyncNBT(CompoundTag nbt) { readSaveNBT(nbt); }

        public boolean isActive() { return (stepped || paused) && !paused; }

        public ItemStack getChamber() { return inventory.get(0); }

        public void setChamber(ItemStack stack) { inventory.set(0, stack); }

        public NonNullList<ItemStack> getInventory() { return inventory; }

        public int getFuelNext() { return fuelNext; }

        public void setFuelNext(int slot) { fuelNext = slot; }

        public ICDoor getDoor() { return door; }

        public ConstrainedItemHandler getSlots() { return slots; }

        public boolean isDoorOpen() { return door.isOpen(); }

        public int getFire() { return fire; }

        public void setFire(int ticks) { fire = ticks; }

        public int getBurn(int side) { return burn[side]; }

        public int getProgress() { return progress; }

        public boolean isPaused() { return paused; }

        private Result tick(boolean wanted, int[] fuelBurnTimes, int rcogAmount, int flueAmount, boolean flueExists) {
            Result result = new Result();
            stepped = false;
            int n = 0;
            for (int i = 0; i < 2; i++) {
                if (wanted && (burn[i] > 0 || fuelBurnTimes[i] > 0)) { n++; }
            }
            if (n == 0) {
                paused = false;
                return result;
            }
            int newProgress = progress + n;
            int needGas = (int) ((long) newProgress * GAS_PER_BLOCK / COOK_UNITS - (long) progress * GAS_PER_BLOCK / COOK_UNITS);
            int needFlue = flueExists ? (flueRemainder + n) / FLUE_BURN_TICKS_PER_MB : 0;
            if (rcogAmount >= TANK || flueExists && flueAmount >= TANK || rcogAmount + needGas > TANK || flueExists && flueAmount + needFlue > TANK) {
                paused = true;
                return result;
            }
            paused = false;
            stepped = true;
            for (int i = 0; i < 2; i++) {
                if (burn[i] == 0 && fuelBurnTimes[i] > 0) {
                    result.consume[i] = true;
                    burn[i] = fuelBurnTimes[i];
                    burnMax[i] = fuelBurnTimes[i];
                }
                if (burn[i] > 0) { burn[i]--; }
            }
            progress = Math.min(newProgress, COOK_UNITS);
            flueRemainder = (flueRemainder + n) % FLUE_BURN_TICKS_PER_MB;
            result.gas = needGas;
            result.flue = needFlue;
            if (progress == COOK_UNITS) {
                result.finished = true;
                progress = 0;
                flueRemainder = 0;
            }
            return result;
        }

        private void lose() {
            progress = 0;
            flueRemainder = 0;
            stepped = false;
        }

        private void writeCookingNBT(CompoundTag tag) {
            tag.putInt("processTimeRemaining", progress == 0 ? 0 : COOK_UNITS - progress);
            tag.putInt("flueRemainder", flueRemainder);
            tag.putIntArray("burnRemaining", burn.clone());
            tag.putIntArray("totalBurnTime", burnMax.clone());
            tag.putBoolean("paused", paused);
        }

        private void readCookingNBT(CompoundTag tag) {
            int remaining = tag.getInt("processTimeRemaining");
            progress = remaining <= 0 ? 0 : COOK_UNITS - Math.min(remaining, COOK_UNITS);
            flueRemainder = tag.getInt("flueRemainder");
            readArray(tag.getIntArray("burnRemaining"), burn);
            readArray(tag.getIntArray("totalBurnTime"), burnMax);
            paused = tag.getBoolean("paused");
            stepped = false;
        }

        private static void readArray(int[] source, int[] target) {
            for (int i = 0; i < target.length; i++) {
                target[i] = source.length == target.length ? source[i] : 0;
            }
        }

        private static final class Result {
            private final boolean[] consume = new boolean[2];
            private int gas;
            private int flue;
            private boolean finished;
        }

        public MarkableFluidTank getRcog() { return rcog; }

        public MarkableFluidTank getFlue() { return flue; }

        public List<CapabilityReference<IItemHandler>> getCokeTargets() { return cokeTargets; }
    }

    private static final class Input extends ICStackingInput {
        private final State state;

        private Input(State state) {
            super(state.markDirty);
            this.state = state;
        }

        @Override public int getSlots() { return 3; }

        @Override @Nonnull public ItemStack getStackInSlot(int slot) {
            if (slot >= 0 && slot < 3) { return state.getInventory().get(slot); }
            return ItemStack.EMPTY;
        }

        @Override @Nonnull public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
            if (stack.isEmpty()) { return stack; }
            if (isCoalBlock(stack)) { return insertChamber(stack, simulate); }
            if (ForgeHooks.getBurnTime(stack, null) <= 0) { return stack; }
            return insertFuel(stack, simulate);
        }

        private ItemStack insertChamber(ItemStack stack, boolean simulate) {
            if (!state.getChamber().isEmpty()) { return stack; }
            if (!simulate) {
                state.setChamber(ItemHandlerHelper.copyStackWithSize(stack, 1));
                sync();
            }
            return stack.getCount() > 1 ? ItemHandlerHelper.copyStackWithSize(stack, stack.getCount() - 1) : ItemStack.EMPTY;
        }

        private ItemStack insertFuel(ItemStack stack, boolean simulate) {
            int first = state.getFuelNext() == 0 ? 0 : 1;
            ItemStack remaining = insertStacked(state.getInventory().subList(1, 3), first, stack, simulate);
            if (remaining.getCount() < stack.getCount() && !simulate) {
                state.setFuelNext(1 - first);
                sync();
            }
            return remaining;
        }
    }
}
