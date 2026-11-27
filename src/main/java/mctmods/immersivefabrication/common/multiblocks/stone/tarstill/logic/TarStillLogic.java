package mctmods.immersivefabrication.common.multiblocks.stone.tarstill.logic;

import mctmods.immersivefabrication.common.multiblocks.IFabShapes;
import mctmods.immersivefabrication.common.multiblocks.MultiblockGui;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblocks;
import mctmods.immersivefabrication.common.multiblocks.stone.cokeoven.CokeOvenFluids;
import mctmods.immersivefabrication.common.multiblocks.stone.tarstill.TarStillCooking;
import mctmods.immersivefabrication.common.multiblocks.stone.tarstill.TarStillInput;
import mctmods.immersivefabrication.common.multiblocks.stone.tarstill.TarStillRules;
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
    private static BlockPos DOOR_POI;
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
        boolean wasPaused = state.cooking.paused();
        TarStillCooking.Result result = state.cooking.tick(StoneMultiblocks.burnTime(state.inventory.get(TarStillRules.FUEL_SLOT)), state.gas.getFluidAmount(), state.creosote.getFluidAmount());
        boolean changed = result.consume;
        if (result.consume) { StoneMultiblocks.consumeOne(state.inventory, TarStillRules.FUEL_SLOT); }
        if (result.gas > 0) { state.gas.drain(result.gas, FluidAction.EXECUTE); }
        if (result.creosote > 0) { state.creosote.fill(new FluidStack(IFabFluids.CREOSOTE.getStill(), result.creosote), FluidAction.EXECUTE); }
        changed |= state.creosote.getFluidAmount() > 0 && ICFluidUtils.fillFluidContainer(state.creosote, TarStillRules.BUCKET_IN, TarStillRules.BUCKET_OUT, state.slots);
        StoneMultiblocks.pushFluid(level, mbLevel.toAbsolute(FLUID_OUTPUT0_POI.posInMultiblock()), mbLevel.toAbsolute(FLUID_OUTPUT0_POI.side()), state.creosote);
        boolean active = state.isActive();
        if (active != wasActive || state.cooking.paused() != wasPaused || active && level.getGameTime() % 8 == 0) { ctx.requestMasterBESync(); }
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
        if (!DOOR_POI.equals(posInMultiblock)) { return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION; }
        return GUI.open(ctx, posInMultiblock, player, hand, isClient);
    }

    @Override public void dropExtraItems(State state, Consumer<ItemStack> drop) { StoneMultiblocks.dropAll(state.inventory, drop); }

    public static boolean validSlot(int slot, ItemStack stack) {
        if (slot == TarStillRules.FUEL_SLOT) { return StoneMultiblocks.isFuel(stack); }
        return slot == TarStillRules.BUCKET_IN && FluidUtil.getFluidHandler(stack).isPresent();
    }

    private static void loadPois(List<PoIJSONSchema> pois) {
        DOOR_POI = MultiblockPOIHelper.getPosList(pois, "trigger").getFirst();
        FLUID_INPUT0_POI = MultiblockPOIHelper.getCapabilityPosition(pois, "fluid_input0");
        FLUID_OUTPUT0_POI = MultiblockPOIHelper.getCapabilityPosition(pois, "fluid_output0");
        ITEM_INPUT0_POI = MultiblockPOIHelper.getCapabilityPosition(pois, "item_input0");
        ClearTankRegistry.register(IFabMultiblocks.TAR_STILL_ID, List.of(FLUID_INPUT0_POI.posInMultiblock()), state -> ((State) state).clearGas());
    }

    public static class State implements IMultiblockState {
        private final NonNullList<ItemStack> inventory = NonNullList.withSize(TarStillRules.SLOTS, ItemStack.EMPTY);
        private final StoneMultiblocks.Slots slots;
        private final MarkableFluidTank gas;
        private final MarkableFluidTank creosote;
        private final IFluidHandler gasCap;
        private final IFluidHandler creosoteCap;
        private final TarStillInput input;
        private final TarStillCooking cooking = new TarStillCooking();
        private final Runnable onChanged;

        public State(IInitialMultiblockContext<State> ctx) {
            Runnable markDirty = ctx.getMarkDirtyRunnable();
            Runnable sync = ctx.getSyncRunnable();
            Runnable changed = () -> {
                markDirty.run();
                sync.run();
            };
            this.onChanged = changed;
            this.slots = new StoneMultiblocks.Slots(inventory, changed, TarStillLogic::validSlot);
            this.gas = new MarkableFluidTank(TarStillRules.TANK, v -> changed.run());
            this.gas.setValidator(stack -> stack.getFluid() == CokeOvenFluids.rawGas());
            this.creosote = new MarkableFluidTank(TarStillRules.TANK, v -> changed.run());
            this.gasCap = new MultiTankFluidHandler(gas, false, true, null);
            this.creosoteCap = new MultiTankFluidHandler(creosote, true, false, null);
            this.input = new TarStillInput(this);
        }

        public boolean isActive() { return cooking.lit() && !cooking.paused(); }

        private int clearGas() {
            gas.drain(gas.getCapacity(), FluidAction.EXECUTE);
            return 1;
        }

        public NonNullList<ItemStack> getInventory() { return inventory; }

        public StoneMultiblocks.Slots getSlots() { return slots; }

        public TarStillCooking getCooking() { return cooking; }

        public MarkableFluidTank getGas() { return gas; }

        public MarkableFluidTank getCreosote() { return creosote; }

        public void markChanged() { onChanged.run(); }

        @Override public void writeSaveNBT(CompoundTag nbt, Provider provider) { write(nbt, provider); }

        @Override public void readSaveNBT(CompoundTag nbt, Provider provider) { read(nbt, provider); }

        @Override public void writeSyncNBT(CompoundTag nbt, Provider provider) { write(nbt, provider); }

        @Override public void readSyncNBT(CompoundTag nbt, Provider provider) { read(nbt, provider); }

        private void write(CompoundTag nbt, Provider provider) {
            nbt.put("inventory", StoneMultiblocks.writeInventory(inventory, provider));
            cooking.writeNBT(nbt);
            nbt.put("tank0", gas.getFluid().saveOptional(provider));
            nbt.put("tank1", creosote.getFluid().saveOptional(provider));
        }

        private void read(CompoundTag nbt, Provider provider) {
            StoneMultiblocks.readInventory(nbt.getList("inventory", Tag.TAG_COMPOUND), inventory, provider);
            cooking.readNBT(nbt);
            FluidTanks.read(gas, provider, nbt.getCompound("tank0"));
            FluidTanks.read(creosote, provider, nbt.getCompound("tank1"));
        }
    }
}
