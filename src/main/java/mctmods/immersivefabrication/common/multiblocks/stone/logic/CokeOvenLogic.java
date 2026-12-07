package mctmods.immersivefabrication.common.multiblocks.stone.logic;

import mctmods.immersivefabrication.common.blocks.stone.StoneDecorationType;
import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.multiblocks.MultiblockGui;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneItemInput;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblocks;
import mctmods.immersivefabrication.common.util.FluidTanks;
import mctmods.immersivefabrication.core.registration.IFabBlocks;
import mctmods.immersivefabrication.core.registration.IFabFluids;
import mctmods.immersivefabrication.core.registration.IFabMenuTypes;

import com.immersiveconvergence.api.multiblock.IFluidOutputPump;
import com.immersiveconvergence.api.multiblock.MultiblockPOIHelper;
import com.immersiveconvergence.api.multiblock.PoIJSONSchema;
import com.immersiveconvergence.api.multiblock.ShapeData;
import com.immersiveconvergence.api.multiblock.blocks.component.IClientTickableComponent;
import com.immersiveconvergence.api.multiblock.blocks.component.IMultiblockComponent;
import com.immersiveconvergence.api.multiblock.blocks.component.IServerTickableComponent;
import com.immersiveconvergence.api.multiblock.blocks.env.IInitialMultiblockContext;
import com.immersiveconvergence.api.multiblock.blocks.env.IMultiblockBEHelper;
import com.immersiveconvergence.api.multiblock.blocks.env.IMultiblockContext;
import com.immersiveconvergence.api.multiblock.blocks.env.IMultiblockLevel;
import com.immersiveconvergence.api.multiblock.blocks.logic.IMultiblockBE;
import com.immersiveconvergence.api.multiblock.blocks.logic.IMultiblockLogic;
import com.immersiveconvergence.api.multiblock.blocks.logic.IMultiblockState;
import com.immersiveconvergence.api.multiblock.blocks.util.CapabilityPosition;
import com.immersiveconvergence.api.multiblock.blocks.util.ShapeType;
import com.immersiveconvergence.api.util.ICItemUtils;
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
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

public class CokeOvenLogic implements IMultiblockLogic<CokeOvenLogic.State>, IServerTickableComponent<CokeOvenLogic.State>, IClientTickableComponent<CokeOvenLogic.State>, IFluidOutputPump<CokeOvenLogic.State> {
    public static final int TANK = 8000;
    public static final int DOOR_TICKS = 10;
    public static final float DOOR_ANGLE = -90f;
    private static final int COOK_UNITS = 19200;
    private static final int GAS_PER_BLOCK = 2000;
    private static final int FLUE_BURN_TICKS_PER_MB = 4;
    private static final int FIRE_TICKS = 60;
    private static final ResourceLocation FLUE_GAS = ResourceLocation.fromNamespaceAndPath("immersivetechnology", "flue_gas");
    private static final TagKey<Item> COKE_BLOCKS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/coal_coke"));
    private static final ResourceLocation IE_COKE_BLOCK = ResourceLocation.fromNamespaceAndPath("immersiveengineering", "coke");
    public static BlockPos DOOR_POI;
    private static BlockPos MASTER_POI;
    private static CapabilityPosition FLUID_OUTPUT0_POI;
    private static CapabilityPosition FLUID_OUTPUT1_POI;
    private static CapabilityPosition ITEM_INPUT0_POI;
    private static CapabilityPosition ITEM_OUTPUT0_POI;

    private static final MultiblockGui<State> GUI = new MultiblockGui<>(IFabMenuTypes.COKE_OVEN);

    static { ShapeData.readPois(ImmersiveFabrication.class, ImmersiveFabrication.MODID, "coke_oven", CokeOvenLogic::loadPois); }

    @Override public State createInitialState(IInitialMultiblockContext<State> ctx) { return new State(ctx); }

    @Override public Function<BlockPos, VoxelShape> shapeGetter(ShapeType shapeType) { return ShapeData.get(ImmersiveFabrication.class, ImmersiveFabrication.MODID, "coke_oven").getter; }

    @Override public List<BlockPos> getOutputPositions() { return List.of(FLUID_OUTPUT0_POI.posInMultiblock(), FLUID_OUTPUT1_POI.posInMultiblock()); }

    @Override public Direction getOutputDirection(IMultiblockContext<State> ctx) { return Direction.UP; }

    @Override public List<MarkableFluidTank> getOutputTanks(State state) { return List.of(state.rcog, state.flue); }

    @Override public void tickClient(IMultiblockContext<State> ctx) {
        State state = ctx.getState();
        IMultiblockLevel mbLevel = ctx.getLevel();
        Level level = mbLevel.getRawLevel();
        if (state.fire <= 0 || level.getGameTime() % 3 != 0) { return; }
        BlockPos chamber = mbLevel.toAbsolute(MASTER_POI).relative(mbLevel.getOrientation().front());
        level.addParticle(ParticleTypes.FLAME, chamber.getX() + 0.3 + level.random.nextDouble() * 0.4, chamber.getY() + 0.2 + level.random.nextDouble() * 0.4, chamber.getZ() + 0.3 + level.random.nextDouble() * 0.4, 0.0, 0.02, 0.0);
    }

    @Override public void tickServer(IMultiblockContext<State> ctx) {
        State state = ctx.getState();
        IMultiblockLevel mbLevel = ctx.getLevel();
        Level level = mbLevel.getRawLevel();
        boolean wasActive = state.isActive();
        boolean wasPaused = state.paused;
        boolean wanted = isCoalBlock(state.getChamber()) && !state.doorOpen;
        int[] burnTimes = new int[2];
        for (int i = 0; i < 2; i++) { burnTimes[i] = StoneMultiblocks.burnTime(state.inventory.get(i + 1)); }
        Fluid flueFluid = flueGas();
        Result result = state.tick(wanted, burnTimes, state.rcog.getFluidAmount(), state.flue.getFluidAmount(), flueFluid != Fluids.EMPTY);
        boolean changed = result.finished;
        for (int i = 0; i < 2; i++) {
            if (result.consume[i]) {
                ICUtils.consumeOne(state.inventory, i + 1);
                changed = true;
            }
        }
        if (result.gas > 0) { state.rcog.fill(new FluidStack(rawGas(), result.gas), FluidAction.EXECUTE); }
        if (result.flue > 0 && flueFluid != Fluids.EMPTY) { state.flue.fill(new FluidStack(flueFluid, result.flue), FluidAction.EXECUTE); }
        if (result.finished) { state.setChamber(cokeBlock()); }
        boolean pushed = level.getGameTime() % 8 == 0 && pushCoke(mbLevel, state, ITEM_OUTPUT0_POI);
        changed |= pushed;
        pumpOutputs(ctx);
        if (state.fire > 0) {
            state.fire--;
            changed = true;
        }
        boolean active = state.isActive();
        if (active != wasActive || state.paused != wasPaused || result.finished || pushed || active && level.getGameTime() % 8 == 0) { ctx.requestMasterBESync(); }
        if (changed || active) { ctx.markMasterDirty(); }
    }

    @Override public void registerCapabilities(IMultiblockComponent.CapabilityRegistrar<State> register) {
        register.register(Capabilities.ItemHandler.BLOCK, (state, position) -> ITEM_INPUT0_POI.equals(position) ? state.input : null);
        register.register(Capabilities.FluidHandler.BLOCK, (state, position) -> {
            if (FLUID_OUTPUT0_POI.equals(position)) { return state.rcogCap; }
            return FLUID_OUTPUT1_POI.equals(position) ? state.flueCap : null;
        });
    }

    @Override public ItemInteractionResult click(IMultiblockContext<State> ctx, BlockPos posInMultiblock, Player player, InteractionHand hand, BlockHitResult absoluteHit, boolean isClient) {
        if (useDoor(ctx, posInMultiblock, player, hand, absoluteHit.getDirection(), isClient)) { return ItemInteractionResult.SUCCESS; }
        return GUI.open(ctx, posInMultiblock, player, hand, isClient);
    }

    @Override public void dropExtraItems(State state, Consumer<ItemStack> drop) { MultiBlockInventoryUtils.dropItems(state.slots, drop); }

    private static void loadPois(List<PoIJSONSchema> pois) {
        MASTER_POI = MultiblockPOIHelper.getPosList(pois, "master").getFirst();
        DOOR_POI = MultiblockPOIHelper.getPosList(pois, "trigger").getFirst();
        FLUID_OUTPUT0_POI = MultiblockPOIHelper.getCapabilityPosition(pois, "fluid_output0");
        FLUID_OUTPUT1_POI = MultiblockPOIHelper.getCapabilityPosition(pois, "fluid_output1");
        ITEM_INPUT0_POI = MultiblockPOIHelper.getCapabilityPosition(pois, "item_input0");
        ITEM_OUTPUT0_POI = MultiblockPOIHelper.getCapabilityPosition(pois, "item_output0");
    }

    public static VoxelShape selection(@Nullable BlockEntity be, VoxelShape closed) {
        if (!(be instanceof IMultiblockBE<?> multiblockBE)) { return closed; }
        IMultiblockBEHelper<?> helper = multiblockBE.getHelper();
        if (!DOOR_POI.equals(helper.getPositionInMB())) { return closed; }
        IMultiblockContext<?> ctx = helper.getContext();
        if (ctx == null || !(ctx.getState() instanceof State state) || !state.isDoorOpen()) { return closed; }
        return ctx.getLevel().getOrientation().transformRelativeShape(swingOpen(ShapeData.get(ImmersiveFabrication.class, ImmersiveFabrication.MODID, "coke_oven").getter.apply(DOOR_POI)));
    }

    private static AABB swingOpen(AABB box) { return new AABB(1.0D - box.maxZ, box.minY, 1.0D + box.minX, 1.0D - box.minZ, box.maxY, 1.0D + box.maxX); }

    private static VoxelShape swingOpen(VoxelShape local) {
        VoxelShape swung = Shapes.block();
        for (AABB box : local.toAabbs()) {
            if (box.minZ >= 1.0D) { swung = Shapes.or(swung, Shapes.create(swingOpen(box))); }
        }
        return swung;
    }

    private static boolean useDoor(IMultiblockContext<State> ctx, BlockPos cell, Player player, InteractionHand hand, Direction side, boolean isClient) {
        IMultiblockLevel level = ctx.getLevel();
        State state = ctx.getState();
        Direction face = level.getOrientation().front().getOpposite();
        boolean inside = state.isDoorOpen() && side == face && level.toAbsolute(cell).equals(level.toAbsolute(DOOR_POI).relative(face.getClockWise()));
        if (!DOOR_POI.equals(cell) && !inside) { return false; }
        if (isClient) { return true; }
        long now = level.getRawLevel().getGameTime();
        ItemStack held = player.getItemInHand(hand);
        ItemStack chamber = state.getChamber();
        if (!state.isDoorOpen()) {
            if (state.getProgress() > 0 && isCoalBlock(chamber)) {
                state.setChamber(ItemStack.EMPTY);
                state.loseCooking();
                state.setFire(FIRE_TICKS);
            }
            state.setDoor(true, now);
        }
        else if (isCokeBlock(chamber)) {
            ItemHandlerHelper.giveItemToPlayer(player, chamber, hand == InteractionHand.MAIN_HAND ? player.getInventory().selected : -1);
            state.setChamber(ItemStack.EMPTY);
        }
        else {
            if (chamber.isEmpty() && isCoalBlock(held)) {
                state.setChamber(held.copyWithCount(1));
                if (!player.getAbilities().instabuild) { held.shrink(1); }
            }
            state.setDoor(false, now);
        }
        ctx.markDirtyAndSync();
        return true;
    }

    public static ItemStack cokeBlock() {
        if (ModList.get().isLoaded("immersiveengineering")) {
            Block block = BuiltInRegistries.BLOCK.get(IE_COKE_BLOCK);
            if (block != Blocks.AIR) { return new ItemStack(block); }
        }
        return new ItemStack(IFabBlocks.STONE_DECORATION.get(StoneDecorationType.COAL_COKE_BLOCK).get());
    }

    public static boolean isCoalBlock(ItemStack stack) { return stack.is(Tags.Items.STORAGE_BLOCKS_COAL); }

    public static boolean isCokeBlock(ItemStack stack) { return stack.is(COKE_BLOCKS); }

    private static Fluid flueGas() { return BuiltInRegistries.FLUID.get(FLUE_GAS); }

    public static Fluid rawGas() { return IFabFluids.RAW_COKE_OVEN_GAS.getStill(); }

    private static boolean pushCoke(IMultiblockLevel level, State state, CapabilityPosition port) {
        if (!isCokeBlock(state.getChamber())) { return false; }
        for (BlockPos target : cokeTargets(level, port)) {
            if (tryInsert(level, state, target)) { return true; }
        }
        return false;
    }

    private static List<BlockPos> cokeTargets(IMultiblockLevel level, CapabilityPosition port) {
        List<BlockPos> targets = new ArrayList<>();
        Direction facing = level.toAbsolute(port.side());
        if (facing == null) { return targets; }
        targets.add(level.toAbsolute(port.posInMultiblock()).relative(facing));
        ShapeData shape = ShapeData.get(ImmersiveFabrication.class, ImmersiveFabrication.MODID, "coke_oven");
        for (int z = 0; z < shape.length; z++) {
            for (int x = 0; x < shape.width; x++) {
                BlockPos cell = new BlockPos(x, 0, z);
                if (!cell.equals(port.posInMultiblock())) { targets.add(level.toAbsolute(cell).below()); }
            }
        }
        return targets;
    }

    private static boolean tryInsert(IMultiblockLevel level, State state, BlockPos target) {
        IItemHandler handler = level.getRawLevel().getCapability(Capabilities.ItemHandler.BLOCK, target, Direction.UP);
        if (handler == null || !ICItemUtils.insertStackIntoInventory(handler, state.getChamber().copyWithCount(1), false).isEmpty()) { return false; }
        state.setChamber(ItemStack.EMPTY);
        return true;
    }

    private static final class Result {
        public final boolean[] consume = new boolean[2];
        public int gas;
        public int flue;
        public boolean finished;
    }

    private static final class Input extends StoneItemInput {
        private final State state;

        private Input(State state) {
            super(state::markChanged);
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
            if (!StoneMultiblocks.isFuel(stack)) { return stack; }
            return insertFuel(stack, simulate);
        }

        private ItemStack insertChamber(ItemStack stack, boolean simulate) {
            if (!state.getChamber().isEmpty()) { return stack; }
            if (!simulate) {
                state.setChamber(stack.copyWithCount(1));
                sync();
            }
            return stack.getCount() > 1 ? stack.copyWithCount(stack.getCount() - 1) : ItemStack.EMPTY;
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

    public static class State implements IMultiblockState {
        private final NonNullList<ItemStack> inventory = NonNullList.withSize(3, ItemStack.EMPTY);
        private final MarkableFluidTank rcog;
        private final MarkableFluidTank flue;
        private final IFluidHandler rcogCap;
        private final IFluidHandler flueCap;
        private final Input input;
        private final ItemStackHandler slots;
        private final Runnable onChanged;
        private boolean doorOpen;
        private long doorTime;
        private int fire;
        private int fuelNext;
        private int progress;
        private int flueRemainder;
        private final int[] burn = new int[2];
        private final int[] burnMax = new int[2];
        private boolean paused;
        private boolean stepped;

        public State(IInitialMultiblockContext<State> ctx) {
            Runnable markDirty = ctx.getMarkDirtyRunnable();
            Runnable sync = ctx.getSyncRunnable();
            Runnable changed = () -> {
                markDirty.run();
                sync.run();
            };
            this.onChanged = changed;
            this.rcog = new MarkableFluidTank(TANK, v -> changed.run());
            this.flue = new MarkableFluidTank(TANK, v -> changed.run());
            this.rcogCap = new MultiTankFluidHandler(rcog, true, false, null);
            this.flueCap = new MultiTankFluidHandler(flue, true, false, null);
            this.input = new Input(this);
            this.slots = new ItemStackHandler(inventory);
        }

        public boolean isActive() { return (stepped || paused) && !paused; }

        public ItemStack getChamber() { return inventory.getFirst(); }

        public void setChamber(ItemStack stack) { inventory.set(0, stack); }

        public NonNullList<ItemStack> getInventory() { return inventory; }

        public int getFuelNext() { return fuelNext; }

        public void setFuelNext(int slot) { fuelNext = slot; }

        public boolean isDoorOpen() { return doorOpen; }

        public void setDoor(boolean open, long time) {
            doorOpen = open;
            doorTime = time;
        }

        public long getDoorTime() { return doorTime; }

        public int getFire() { return fire; }

        public void setFire(int ticks) { fire = ticks; }

        public int getBurn(int side) { return burn[side]; }

        public int getProgress() { return progress; }

        public boolean isPaused() { return paused; }

        public void loseCooking() {
            progress = 0;
            flueRemainder = 0;
            stepped = false;
        }

        private Result tick(boolean wanted, int[] fuelBurnTimes, int rcogAmount, int flueAmount, boolean flueExists) {
            Result result = new Result();
            stepped = false;
            int n = 0;
            for (int i = 0; i < 2; i++) {
                if (wanted && (burn[i] > 0 || fuelBurnTimes[i] > 0)) {
                    n++;
                }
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
                if (burn[i] > 0) {
                    burn[i]--;
                }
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

        public MarkableFluidTank getRcog() { return rcog; }

        public MarkableFluidTank getFlue() { return flue; }

        public void markChanged() { onChanged.run(); }

        @Override public void writeSaveNBT(CompoundTag nbt, Provider provider) { write(nbt, provider); }

        @Override public void readSaveNBT(CompoundTag nbt, Provider provider) { read(nbt, provider); }

        @Override public void writeSyncNBT(CompoundTag nbt, Provider provider) { write(nbt, provider); }

        @Override public void readSyncNBT(CompoundTag nbt, Provider provider) { read(nbt, provider); }

        private void write(CompoundTag nbt, Provider provider) {
            nbt.put("inventory", StoneMultiblocks.writeInventory(inventory, provider));
            nbt.putInt("processTimeRemaining", progress == 0 ? 0 : COOK_UNITS - progress);
            nbt.putInt("flueRemainder", flueRemainder);
            nbt.putIntArray("burnRemaining", burn.clone());
            nbt.putIntArray("totalBurnTime", burnMax.clone());
            nbt.putBoolean("paused", paused);
            nbt.putInt("fuelNext", fuelNext);
            nbt.putBoolean("doorOpen", doorOpen);
            nbt.putLong("doorTime", doorTime);
            nbt.putInt("fire", fire);
            nbt.put("tank0", rcog.getFluid().saveOptional(provider));
            nbt.put("tank1", flue.getFluid().saveOptional(provider));
        }

        private void read(CompoundTag nbt, Provider provider) {
            StoneMultiblocks.readInventory(nbt.getList("inventory", Tag.TAG_COMPOUND), inventory, provider);
            int remaining = nbt.getInt("processTimeRemaining");
            progress = remaining <= 0 ? 0 : COOK_UNITS - Math.min(remaining, COOK_UNITS);
            flueRemainder = nbt.getInt("flueRemainder");
            readArray(nbt.getIntArray("burnRemaining"), burn);
            readArray(nbt.getIntArray("totalBurnTime"), burnMax);
            paused = nbt.getBoolean("paused");
            stepped = false;
            fuelNext = nbt.getInt("fuelNext");
            doorOpen = nbt.getBoolean("doorOpen");
            doorTime = nbt.getLong("doorTime");
            fire = nbt.getInt("fire");
            FluidTanks.read(rcog, provider, nbt.getCompound("tank0"));
            FluidTanks.read(flue, provider, nbt.getCompound("tank1"));
        }

        private static void readArray(int[] source, int[] target) {
            for (int i = 0; i < target.length; i++) {
                target[i] = source.length == target.length ? source[i] : 0;
            }
        }
    }
}
