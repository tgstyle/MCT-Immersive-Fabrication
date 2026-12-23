package mctmods.immersivefabrication.common.multiblocks.metal.logic;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.multiblocks.metal.types.ColloidalMixerType;
import mctmods.immersivefabrication.common.recipes.ColloidalMixerRecipe;
import mctmods.immersivefabrication.core.registration.IFabMenuTypes;
import mctmods.immersivefabrication.core.registration.IFabMultiblocks;

import com.immersiveconvergence.api.energy.ICEnergyStorage;
import com.immersiveconvergence.api.multiblock.ClearTankRegistry;
import com.immersiveconvergence.api.multiblock.IDataReloadAware;
import com.immersiveconvergence.api.multiblock.MultiblockPOIHelper;
import com.immersiveconvergence.api.multiblock.PoIJSONSchema;
import com.immersiveconvergence.api.multiblock.ShapeData;
import com.immersiveconvergence.api.multiblock.blocks.component.IMultiblockComponent;
import com.immersiveconvergence.api.multiblock.blocks.component.IServerTickableComponent;
import com.immersiveconvergence.api.multiblock.blocks.component.MultiblockGui;
import com.immersiveconvergence.api.multiblock.blocks.component.RedstoneControl;
import com.immersiveconvergence.api.multiblock.blocks.env.IInitialMultiblockContext;
import com.immersiveconvergence.api.multiblock.blocks.env.IMultiblockContext;
import com.immersiveconvergence.api.multiblock.blocks.logic.IMultiblockLogic;
import com.immersiveconvergence.api.multiblock.blocks.logic.IMultiblockState;
import com.immersiveconvergence.api.multiblock.blocks.util.CapabilityPosition;
import com.immersiveconvergence.api.multiblock.blocks.util.ShapeType;
import com.immersiveconvergence.api.util.ConstrainedItemHandler;
import com.immersiveconvergence.api.util.ConstrainedItemHandler.IOConstraint;
import com.immersiveconvergence.api.util.ICSpinAngle;
import com.immersiveconvergence.api.util.MarkableFluidTank;
import com.immersiveconvergence.api.util.MultiBlockInventoryUtils;
import com.immersiveconvergence.api.util.MultiTankFluidHandler;
import com.immersiveconvergence.api.util.SlotRangeItemHandler;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public class ColloidalMixerLogic implements IMultiblockLogic<ColloidalMixerLogic.State>, IServerTickableComponent<ColloidalMixerLogic.State> {
    public static final int INGREDIENT_SLOTS = 8;
    public static final int INPUT_TANK = 8000;
    public static final int VESSEL = 8000;
    public static final int BUCKET = 1000;
    public static final int BATCH_TICKS = ColloidalMixerRecipe.TIME;
    public static final int ENERGY_CAPACITY = 16000;
    private static final int SYNC_INTERVAL = 8;
    private static final MultiblockGui<State> GUI = new MultiblockGui<>(IFabMenuTypes.COLLOIDAL_MIXER);
    private static BlockPos REDSTONE_CELL;
    private static CapabilityPosition FLUID_INPUT_PORT;
    private static CapabilityPosition FLUID_OUTPUT_PORT;
    private static CapabilityPosition ITEM_INPUT_PORT;
    private static CapabilityPosition ENERGY_PORT;

    static { ShapeData.readPois(ImmersiveFabrication.class, ImmersiveFabrication.MODID, "colloidal_mixer", ColloidalMixerLogic::loadPois); }

    public static BlockPos redstonePos() { return REDSTONE_CELL; }

    public static boolean validSlot(@Nullable ColloidalMixerRecipe recipe, List<ItemStack> inventory, int slot, ItemStack stack) {
        if (recipe == null || slot < 0 || slot >= INGREDIENT_SLOTS) { return false; }
        if (ItemStack.isSameItemSameComponents(stack, inventory.get(slot))) { return recipe.accepts(stack, Collections.emptyList()); }
        List<ItemStack> others = new ArrayList<>(inventory);
        others.set(slot, ItemStack.EMPTY);
        return recipe.accepts(stack, others);
    }

    public static List<IOConstraint> slotConstraints(Supplier<ColloidalMixerRecipe> recipe, List<ItemStack> inventory) { return IntStream.range(0, INGREDIENT_SLOTS).mapToObj(slot -> IOConstraint.input(stack -> validSlot(recipe.get(), inventory, slot, stack))).toList(); }

    @Override public ItemInteractionResult click(IMultiblockContext<State> ctx, BlockPos posInMultiblock, Player player, InteractionHand hand, BlockHitResult absoluteHit, boolean isClient) { return GUI.click(ctx, posInMultiblock, player, hand, absoluteHit, isClient); }

    @Override public void tickServer(IMultiblockContext<State> ctx) {
        State state = ctx.getState();
        if (!state.batchOutput.isEmpty()) { mix(ctx, state); }
        else {
            push(state);
            start(ctx, state);
        }
        ctx.setComparatorOutputFor(REDSTONE_CELL, ItemHandlerHelper.calcRedstoneFromInventory(state.slots));
    }

    private void push(State state) {
        if (state.vessel.getFluidAmount() <= 0) { return; }
        IFluidHandler target = state.output.get();
        if (target != null) { FluidUtil.tryFluidTransfer(target, state.vessel, Integer.MAX_VALUE, true); }
    }

    private void start(IMultiblockContext<State> ctx, State state) {
        ColloidalMixerRecipe recipe = state.recipe();
        if (state.vessel.getFluidAmount() > 0) {
            report(ctx, state, ColloidalMixerType.WAITING_DRAIN);
            return;
        }
        if (recipe == null) {
            report(ctx, state, ColloidalMixerType.NO_KEY);
            return;
        }
        int wrong = state.wrongTank(recipe);
        if (wrong > 0) {
            report(ctx, state, wrong == 1 ? ColloidalMixerType.WRONG_FLUID_1 : ColloidalMixerType.WRONG_FLUID_2);
            return;
        }
        List<ItemStack> stock = state.inventory;
        int[] take = new int[INGREDIENT_SLOTS];
        int missing = recipe.allot(stock, 1, take);
        if (missing >= 0) {
            report(ctx, state, ColloidalMixerType.MISSING_ITEM, recipe.getExample(missing), "");
            return;
        }
        List<SizedFluidIngredient> inputs = recipe.getFluidInputs();
        MarkableFluidTank[] tanks = state.assign(recipe);
        int buckets = VESSEL / BUCKET;
        for (int i = 0; i < inputs.size(); i++) {
            int held = tanks[i] == null ? 0 : tanks[i].getFluidAmount() / inputs.get(i).amount();
            if (held == 0) {
                report(ctx, state, ColloidalMixerType.MISSING_FLUID, ItemStack.EMPTY, fluidName(inputs.get(i)));
                return;
            }
            buckets = Math.min(buckets, held);
        }
        Arrays.fill(take, 0);
        while (recipe.allot(stock, buckets, take) >= 0) {
            buckets--;
            Arrays.fill(take, 0);
        }
        int energy = recipe.getTotalProcessEnergy() * buckets;
        if (!state.rsControl.isEnabled(ctx)) {
            report(ctx, state, ColloidalMixerType.REDSTONE);
            return;
        }
        if (state.energy.getEnergyStored() < energy / BATCH_TICKS) {
            report(ctx, state, ColloidalMixerType.NO_POWER);
            return;
        }
        for (int slot = 0; slot < INGREDIENT_SLOTS; slot++) {
            if (take[slot] <= 0) { continue; }
            ItemStack stack = state.inventory.get(slot);
            stack.shrink(take[slot]);
            if (stack.isEmpty()) { state.inventory.set(slot, ItemStack.EMPTY); }
        }
        state.batchInputs.clear();
        for (int i = 0; i < inputs.size(); i++) { state.batchInputs.add(tanks[i].drain(inputs.get(i).amount() * buckets, FluidAction.EXECUTE)); }
        state.batchOutput = new FluidStack(recipe.getOutput(), BUCKET * buckets);
        state.batchEnergy = energy;
        state.progress = 0;
        report(ctx, state, ColloidalMixerType.RUNNING);
        ctx.markDirtyAndSync();
    }

    private void mix(IMultiblockContext<State> ctx, State state) {
        if (!state.rsControl.isEnabled(ctx)) {
            report(ctx, state, ColloidalMixerType.REDSTONE);
            return;
        }
        int need = energyDue(state, state.progress + 1) - energyDue(state, state.progress);
        if (state.energy.getEnergyStored() < need) {
            report(ctx, state, ColloidalMixerType.NO_POWER);
            return;
        }
        state.energy.extractEnergy(need, false);
        state.progress++;
        report(ctx, state, ColloidalMixerType.RUNNING);
        if (state.progress >= BATCH_TICKS) {
            state.vessel.fill(state.batchOutput, FluidAction.EXECUTE);
            state.clearBatch();
            ctx.requestMasterBESync();
        }
        else if (state.progress % SYNC_INTERVAL == 0) { ctx.requestMasterBESync(); }
        ctx.markMasterDirty();
    }

    private static int energyDue(State state, int ticks) { return (int)((long)state.batchEnergy * ticks / BATCH_TICKS); }

    private static String fluidName(SizedFluidIngredient input) {
        FluidStack[] matching = input.getFluids();
        return matching.length == 0 ? "" : String.valueOf(BuiltInRegistries.FLUID.getKey(matching[0].getFluid()));
    }

    private void report(IMultiblockContext<State> ctx, State state, ColloidalMixerType reason) { report(ctx, state, reason, ItemStack.EMPTY, ""); }

    private void report(IMultiblockContext<State> ctx, State state, ColloidalMixerType reason, ItemStack item, String fluid) {
        if (state.status == reason && state.statusFluid.equals(fluid) && ItemStack.matches(state.statusItem, item)) { return; }
        state.status = reason;
        state.statusItem = item.copy();
        state.statusFluid = fluid;
        ctx.markDirtyAndSync();
    }

    @Override public void registerCapabilities(IMultiblockComponent.CapabilityRegistrar<State> register) {
        register.register(Capabilities.ItemHandler.BLOCK, (state, position) -> ITEM_INPUT_PORT.equals(position) ? state.inputCap : null);
        register.register(Capabilities.FluidHandler.BLOCK, (state, position) -> {
            if (FLUID_INPUT_PORT.equals(position)) { return state.fluidInputCap; }
            return FLUID_OUTPUT_PORT.equals(position) ? state.fluidOutputCap : null;
        });
        register.register(Capabilities.EnergyStorage.BLOCK, (state, position) -> ENERGY_PORT.equals(position) ? state.energyCap : null);
    }

    @Override public void dropExtraItems(State state, Consumer<ItemStack> drop) { MultiBlockInventoryUtils.dropItems(state.slots, drop); }

    @Override public State createInitialState(IInitialMultiblockContext<State> ctx) { return new State(ctx); }

    @Override public Function<BlockPos, VoxelShape> shapeGetter(ShapeType shapeType) { return ShapeData.get(ImmersiveFabrication.class, ImmersiveFabrication.MODID, "colloidal_mixer").getter; }

    private static void loadPois(List<PoIJSONSchema> pois) {
        REDSTONE_CELL = MultiblockPOIHelper.getPosList(pois, "redstone0").getFirst();
        FLUID_INPUT_PORT = MultiblockPOIHelper.getCapabilityPosition(pois, "fluid_input0");
        FLUID_OUTPUT_PORT = MultiblockPOIHelper.getCapabilityPosition(pois, "fluid_output0");
        ITEM_INPUT_PORT = MultiblockPOIHelper.getCapabilityPosition(pois, "item_input0");
        ENERGY_PORT = MultiblockPOIHelper.getCapabilityPosition(pois, "energy0");
        ClearTankRegistry.register(IFabMultiblocks.COLLOIDAL_MIXER_ID, List.of(FLUID_INPUT_PORT.posInMultiblock()), state -> ((State) state).clearInputTanks());
    }

    public static class State implements IMultiblockState, IDataReloadAware {
        public final RedstoneControl.RSState rsControl = RedstoneControl.RSState.enabledByDefault();
        private final Supplier<Level> level;
        private final Runnable markDirty;
        private final Runnable sync;
        private final NonNullList<ItemStack> inventory = NonNullList.withSize(INGREDIENT_SLOTS, ItemStack.EMPTY);
        private final ConstrainedItemHandler slots;
        private final MarkableFluidTank tank1;
        private final MarkableFluidTank tank2;
        private final MarkableFluidTank vessel;
        private final ICEnergyStorage energy = new ICEnergyStorage(ENERGY_CAPACITY);
        private final ICSpinAngle arm = new ICSpinAngle(9.0D);
        private final ICSpinAngle swirl = new ICSpinAngle(3.0D);
        private final List<FluidStack> batchInputs = new ArrayList<>();
        private FluidStack batchOutput = FluidStack.EMPTY;
        private int batchEnergy;
        private int progress;
        private ColloidalMixerType status = ColloidalMixerType.NO_KEY;
        private ItemStack statusItem = ItemStack.EMPTY;
        private String statusFluid = "";
        private String recipeId = "";
        private final IItemHandler inputCap;
        private final IFluidHandler fluidInputCap;
        private final IFluidHandler fluidOutputCap;
        private final IEnergyStorage energyCap;
        private Supplier<IFluidHandler> output;

        public State(IInitialMultiblockContext<State> ctx) {
            this.level = ctx.levelSupplier();
            this.markDirty = ctx.getMarkDirtyRunnable();
            this.sync = ctx.getSyncRunnable();
            this.slots = new ConstrainedItemHandler(inventory, slotConstraints(this::recipe, inventory), this::changed);
            this.tank1 = new MarkableFluidTank(INPUT_TANK, v -> changed());
            this.tank2 = new MarkableFluidTank(INPUT_TANK, v -> changed());
            this.vessel = new MarkableFluidTank(VESSEL, v -> changed());
            this.inputCap = new SlotRangeItemHandler(slots, true, false, List.of(new SlotRangeItemHandler.IntRange(0, INGREDIENT_SLOTS)));
            this.fluidInputCap = new InputTanks(this);
            this.fluidOutputCap = new MultiTankFluidHandler(vessel, true, false, null);
            this.energyCap = new EnergyInput(energy, markDirty);
            bindOutput(ctx);
        }

        @Override public void onDataReload(IInitialMultiblockContext<?> context) { bindOutput(context); }

        private void bindOutput(IInitialMultiblockContext<?> context) { this.output = context.getCapabilityAt(Capabilities.FluidHandler.BLOCK, MultiblockPOIHelper.opposing(FLUID_OUTPUT_PORT.side(), FLUID_OUTPUT_PORT.posInMultiblock())); }

        private void changed() {
            Level world = level.get();
            if (world == null || world.isClientSide) { return; }
            markDirty.run();
            sync.run();
        }

        @Nullable private ColloidalMixerRecipe recipe() { return ColloidalMixerRecipe.byId(level.get(), recipeId); }

        private static boolean matches(SizedFluidIngredient input, MarkableFluidTank tank) { return !tank.isEmpty() && input.ingredient().test(tank.getFluid()); }

        @Nullable private MarkableFluidTank pick(SizedFluidIngredient input, MarkableFluidTank first, MarkableFluidTank second) {
            if (matches(input, first)) { return first; }
            return matches(input, second) ? second : null;
        }

        private MarkableFluidTank[] assign(ColloidalMixerRecipe recipe) {
            List<SizedFluidIngredient> inputs = recipe.getFluidInputs();
            SizedFluidIngredient a = inputs.getFirst();
            if (inputs.size() == 1) { return new MarkableFluidTank[]{pick(a, tank1, tank2)}; }
            SizedFluidIngredient b = inputs.get(1);
            int straight = (matches(a, tank1) ? 1 : 0) + (matches(b, tank2) ? 1 : 0);
            int crossed = (matches(a, tank2) ? 1 : 0) + (matches(b, tank1) ? 1 : 0);
            MarkableFluidTank one = crossed > straight ? tank2 : tank1;
            MarkableFluidTank two = one == tank1 ? tank2 : tank1;
            return new MarkableFluidTank[]{matches(a, one) ? one : null, matches(b, two) ? two : null};
        }

        private int targetTank(ColloidalMixerRecipe recipe, FluidStack fluid) {
            if (!tank1.isEmpty() && tank1.getFluid().getFluid() == fluid.getFluid()) { return 0; }
            if (!tank2.isEmpty() && tank2.getFluid().getFluid() == fluid.getFluid()) { return 1; }
            if (recipe.getFluidInputs().stream().noneMatch(input -> input.ingredient().test(fluid) && !matches(input, tank1) && !matches(input, tank2))) { return -1; }
            if (tank1.isEmpty()) { return 0; }
            return recipe.getFluidInputs().size() > 1 && tank2.isEmpty() ? 1 : -1;
        }

        private static boolean foreign(@Nullable ColloidalMixerRecipe recipe, MarkableFluidTank tank) { return !tank.isEmpty() && (recipe == null || !recipe.usesFluid(tank.getFluid())); }

        private int wrongTank(ColloidalMixerRecipe recipe) {
            List<SizedFluidIngredient> inputs = recipe.getFluidInputs();
            MarkableFluidTank[] tanks = assign(recipe);
            boolean lacking = false;
            for (int i = 0; i < inputs.size(); i++) {
                if (tanks[i] == null || tanks[i].getFluidAmount() < inputs.get(i).amount()) { lacking = true; }
            }
            if (!lacking) { return 0; }
            if (inputs.size() == 1) { return tanks[0] == null && !tank1.isEmpty() ? 1 : 0; }
            if (foreign(recipe, tank1)) { return 1; }
            return foreign(recipe, tank2) ? 2 : 0;
        }

        private int clearInputTanks() {
            ColloidalMixerRecipe recipe = recipe();
            boolean unused = foreign(recipe, tank1) || foreign(recipe, tank2);
            int cleared = 0;
            for (MarkableFluidTank tank : new MarkableFluidTank[]{tank1, tank2}) {
                if (tank.isEmpty() || unused && !foreign(recipe, tank)) { continue; }
                tank.drain(Integer.MAX_VALUE, FluidAction.EXECUTE);
                cleared++;
            }
            return cleared;
        }

        private void clearBatch() {
            batchOutput = FluidStack.EMPTY;
            batchInputs.clear();
            batchEnergy = 0;
            progress = 0;
        }

        @Override public void writeSaveNBT(CompoundTag nbt, Provider provider) {
            nbt.put("inventory", slots.saveItems(provider));
            nbt.put("tank1", tank1.getFluid().saveOptional(provider));
            nbt.put("tank2", tank2.getFluid().saveOptional(provider));
            nbt.put("vessel", vessel.getFluid().saveOptional(provider));
            nbt.putInt("energy", energy.getEnergyStored());
            nbt.putInt("status", status.ordinal());
            if (!statusItem.isEmpty()) { nbt.put("statusItem", statusItem.save(provider)); }
            nbt.putString("statusFluid", statusFluid);
            if (!recipeId.isEmpty()) { nbt.putString("recipe", recipeId); }
            if (batchOutput.isEmpty()) { return; }
            nbt.put("batchOutput", batchOutput.saveOptional(provider));
            for (int i = 0; i < batchInputs.size(); i++) { nbt.put("batchInput" + i, batchInputs.get(i).saveOptional(provider)); }
            nbt.putInt("batchEnergy", batchEnergy);
            nbt.putInt("progress", progress);
        }

        @Override public void readSaveNBT(CompoundTag nbt, Provider provider) {
            slots.loadItems(provider, nbt.getList("inventory", Tag.TAG_COMPOUND));
            readTank(tank1, provider, nbt.getCompound("tank1"));
            readTank(tank2, provider, nbt.getCompound("tank2"));
            readTank(vessel, provider, nbt.getCompound("vessel"));
            energy.setStoredEnergy(nbt.getInt("energy"));
            status = ColloidalMixerType.byIndex(nbt.getInt("status"));
            statusItem = nbt.contains("statusItem", Tag.TAG_COMPOUND) ? ItemStack.parseOptional(provider, nbt.getCompound("statusItem")) : ItemStack.EMPTY;
            statusFluid = nbt.getString("statusFluid");
            recipeId = nbt.getString("recipe");
            clearBatch();
            FluidStack output = FluidStack.parseOptional(provider, nbt.getCompound("batchOutput"));
            if (output.isEmpty()) { return; }
            output.setAmount(Math.min(output.getAmount(), VESSEL));
            batchOutput = output;
            for (int i = 0; i < ColloidalMixerRecipe.MAX_FLUIDS; i++) {
                FluidStack input = FluidStack.parseOptional(provider, nbt.getCompound("batchInput" + i));
                if (input.isEmpty()) { continue; }
                input.setAmount(Math.min(input.getAmount(), INPUT_TANK));
                batchInputs.add(input);
            }
            batchEnergy = Mth.clamp(nbt.getInt("batchEnergy"), 0, ColloidalMixerRecipe.MAX_ENERGY * (VESSEL / BUCKET));
            progress = Mth.clamp(nbt.getInt("progress"), 0, BATCH_TICKS - 1);
        }

        private static void readTank(MarkableFluidTank tank, Provider provider, CompoundTag nbt) {
            tank.setFluid(FluidStack.parseOptional(provider, nbt));
            if (tank.getFluidAmount() > tank.getCapacity()) { tank.getFluid().setAmount(tank.getCapacity()); }
        }

        @Override public void writeSyncNBT(CompoundTag nbt, Provider provider) { writeSaveNBT(nbt, provider); }

        @Override public void readSyncNBT(CompoundTag nbt, Provider provider) { readSaveNBT(nbt, provider); }

        public NonNullList<ItemStack> getInventory() { return inventory; }

        public ConstrainedItemHandler getSlots() { return slots; }

        public MarkableFluidTank getTank1() { return tank1; }

        public MarkableFluidTank getTank2() { return tank2; }

        public MarkableFluidTank getVessel() { return vessel; }

        public ICEnergyStorage getEnergy() { return energy; }

        public int getProgress() { return progress; }

        public FluidStack getBatchOutput() { return batchOutput; }

        public List<FluidStack> getBatchInputs() { return Collections.unmodifiableList(batchInputs); }

        public ColloidalMixerType getStatus() { return status; }

        public ItemStack getStatusItem() { return statusItem; }

        public String getStatusFluid() { return statusFluid; }

        public boolean isMixing() { return !batchOutput.isEmpty() && status == ColloidalMixerType.RUNNING; }

        public float armAngle(double time) { return arm.advance(time, isMixing()); }

        public float swirlAngle(double time) { return swirl.advance(time, isMixing()); }

        public boolean isSecondTankLocked() {
            ColloidalMixerRecipe recipe = recipe();
            return recipe != null && recipe.getFluidInputs().size() == 1 && !matches(recipe.getFluidInputs().getFirst(), tank2);
        }

        public int getPickedIndex() {
            ColloidalMixerRecipe recipe = recipe();
            return recipe == null ? -1 : ColloidalMixerRecipe.all(level.get()).indexOf(recipe);
        }

        public void pickRecipe(String id) {
            if (id.equals(recipeId) || !id.isEmpty() && ColloidalMixerRecipe.byId(level.get(), id) == null) { return; }
            recipeId = id;
            changed();
        }
    }

    private record InputTanks(State state) implements IFluidHandler {
        @Override public int getTanks() { return 2; }

        @Override @Nonnull public FluidStack getFluidInTank(int tank) { return (tank == 0 ? state.tank1 : state.tank2).getFluid(); }

        @Override public int getTankCapacity(int tank) { return INPUT_TANK; }

        @Override public boolean isFluidValid(int tank, @Nonnull FluidStack stack) {
            ColloidalMixerRecipe recipe = state.recipe();
            return recipe != null && recipe.usesFluid(stack) && state.targetTank(recipe, stack) == tank;
        }

        @Override public int fill(@Nonnull FluidStack resource, @Nonnull FluidAction action) {
            ColloidalMixerRecipe recipe = state.recipe();
            if (resource.isEmpty() || recipe == null || !recipe.usesFluid(resource)) { return 0; }
            int target = state.targetTank(recipe, resource);
            return target < 0 ? 0 : (target == 0 ? state.tank1 : state.tank2).fill(resource, action);
        }

        @Override @Nonnull public FluidStack drain(@Nonnull FluidStack resource, @Nonnull FluidAction action) { return FluidStack.EMPTY; }

        @Override @Nonnull public FluidStack drain(int maxDrain, @Nonnull FluidAction action) { return FluidStack.EMPTY; }
    }

    private record EnergyInput(ICEnergyStorage energy, Runnable markDirty) implements IEnergyStorage {
        @Override public int receiveEnergy(int amount, boolean simulate) {
            int received = energy.receiveEnergy(amount, simulate);
            if (!simulate && received > 0) { markDirty.run(); }
            return received;
        }

        @Override public int extractEnergy(int amount, boolean simulate) { return 0; }

        @Override public int getEnergyStored() { return energy.getEnergyStored(); }

        @Override public int getMaxEnergyStored() { return energy.getMaxEnergyStored(); }

        @Override public boolean canExtract() { return false; }

        @Override public boolean canReceive() { return true; }
    }
}
