package mctmods.immersivefabrication.common.multiblocks.stone.logic;

import mctmods.immersivefabrication.common.multiblocks.stone.StoneItemInput;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneItemInputHolder;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblocks;
import mctmods.immersivefabrication.common.util.StoneDoor;
import mctmods.immersivefabrication.core.registration.IFabFluids;

import com.immersiveconvergence.api.multiblock.ICBlockInterfaces;
import com.immersiveconvergence.api.util.ICFluidTank;
import com.immersiveconvergence.api.util.ICInventoryHandler;
import com.immersiveconvergence.api.util.ICUtils;
import com.immersiveconvergence.api.util.IICInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.IFluidTank;
import net.minecraftforge.items.ItemHandlerHelper;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class TileEntityTarStillMaster extends TileEntityTarStillSlave implements IICInventory, ICBlockInterfaces.IActiveState, ICFluidTank.TankListener, StoneItemInputHolder {
    public static final int TANK = 8000;
    public static final int CYCLE_TICKS = 120;
    public static final int GAS_PER_CYCLE = 25;
    public static final int CREOSOTE_HALF_PER_CYCLE = 125;
    public static final int FUEL_SLOT = 0;
    public static final int BUCKET_IN = 1;
    public static final int BUCKET_OUT = 2;
    public static final int SLOTS = 3;
    private NonNullList<ItemStack> inventory = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    private final ICFluidTank gas = new ICFluidTank(TANK, this);
    private final ICFluidTank creosote = new ICFluidTank(TANK, this);
    private int progress;
    private int creosoteRemainder;
    private int burn;
    private int burnMax;
    private boolean paused;
    private ItemStack burning = ItemStack.EMPTY;
    private final StoneDoor door = new StoneDoor();
    private final Input input = new Input(this);
    private final IFluidTank[] internalTanks = {gas, creosote};

    @Override public boolean isDummy() { return false; }

    @Override @Nonnull public IFluidTank[] getInternalTanks() { return internalTanks; }

    @Override @Nonnull protected IFluidTank[] getAccessibleFluidTanks(@Nullable EnumFacing side, BlockPos position) {
        if (!formed) { return NO_TANKS; }
        if (isPoI("fluid_input0", side, position)) { return tankView(0, gas); }
        if (isPoI("fluid_output0", side, position)) { return tankView(1, creosote); }
        return NO_TANKS;
    }

    @Override protected boolean canFillTankFrom(int iTank, @Nonnull EnumFacing side, @Nonnull FluidStack resource, BlockPos position) { return iTank == 0 && isPoI("fluid_input0", side, position) && resource.getFluid() == IFabFluids.cokeOvenGas; }

    @Override protected boolean canDrainTankFrom(int iTank, @Nonnull EnumFacing side, BlockPos position) { return iTank == 1 && isPoI("fluid_output0", side, position); }

    @Override public StoneItemInput getInput() { return input; }

    @Override public TileEntityTarStillMaster master() { return this; }

    @Override public void update() {
        if (!formed) { return; }
        super.update();
        if (world.isRemote) { return; }
        boolean wasActive = getIsActive();
        boolean wasPaused = paused;
        Result result = tick(StoneMultiblocks.burnTime(inventory.get(FUEL_SLOT)), gas.getFluidAmount(), creosote.getFluidAmount());
        boolean changed = result.consume;
        if (result.consume) {
            burning = ItemHandlerHelper.copyStackWithSize(inventory.get(FUEL_SLOT), 1);
            ICUtils.consumeOne(inventory, FUEL_SLOT);
        }
        if (burn <= 0) { burning = ItemStack.EMPTY; }
        if (result.gas > 0) { gas.drain(result.gas, true); }
        if (result.creosote > 0) { creosote.fill(new FluidStack(IFabFluids.creosote, result.creosote), true); }
        changed |= bucketStep();
        pushFluid("fluid_output0", creosote);
        boolean active = getIsActive();
        if (active != wasActive || paused != wasPaused) {
            markContainingBlockForUpdate(null);
            requestClientSync();
        }
        else if (active && world.getTotalWorldTime() % 8 == 0) { requestClientSync(); }
        if (changed || active) { world.getChunk(getPos()).markDirty(); }
    }

    private boolean bucketStep() {
        ItemStack in = inventory.get(BUCKET_IN);
        if (creosote.getFluidAmount() <= 0 || in.isEmpty()) { return false; }
        ItemStack out = inventory.get(BUCKET_OUT);
        ItemStack filled = ICUtils.fillFluidContainer(creosote, in, out, null);
        if (filled.isEmpty()) { return false; }
        if (in.getCount() == 1 && !ICUtils.isFluidContainerFull(filled)) { inventory.set(BUCKET_IN, filled); }
        else {
            if (out.isEmpty()) { inventory.set(BUCKET_OUT, filled); }
            else { out.grow(filled.getCount()); }
            ICUtils.modifyInvStackSize(inventory, BUCKET_IN, -filled.getCount());
        }
        doGraphicalUpdates(BUCKET_IN);
        doGraphicalUpdates(BUCKET_OUT);
        return true;
    }

    private void writeOwn(NBTTagCompound nbt) {
        nbt.setTag("inventory", ICUtils.writeInventory(inventory));
        nbt.setInteger("processTimeRemaining", progress == 0 ? 0 : CYCLE_TICKS - progress);
        nbt.setInteger("creosoteRemainder", creosoteRemainder);
        nbt.setInteger("burnRemaining", burn);
        nbt.setInteger("totalBurnTime", burnMax);
        nbt.setBoolean("paused", paused);
        if (!burning.isEmpty()) { nbt.setTag("burningItem", burning.writeToNBT(new NBTTagCompound())); }
        door.write(nbt);
        nbt.setTag("tank0", gas.writeToNBT(new NBTTagCompound()));
        nbt.setTag("tank1", creosote.writeToNBT(new NBTTagCompound()));
    }

    private void readOwn(NBTTagCompound nbt) {
        inventory = ICUtils.readInventory(nbt.getTagList("inventory", 10), SLOTS);
        int remaining = nbt.getInteger("processTimeRemaining");
        progress = remaining <= 0 ? 0 : CYCLE_TICKS - Math.min(remaining, CYCLE_TICKS);
        creosoteRemainder = nbt.getInteger("creosoteRemainder");
        burn = nbt.getInteger("burnRemaining");
        burnMax = nbt.getInteger("totalBurnTime");
        paused = nbt.getBoolean("paused");
        burning = nbt.hasKey("burningItem", 10) ? new ItemStack(nbt.getCompoundTag("burningItem")) : ItemStack.EMPTY;
        door.read(nbt);
        gas.readFromNBT(nbt.getCompoundTag("tank0"));
        creosote.readFromNBT(nbt.getCompoundTag("tank1"));
    }

    @Override public void writeCustomNBT(@Nonnull NBTTagCompound nbt, boolean descPacket) {
        super.writeCustomNBT(nbt, descPacket);
        writeOwn(nbt);
    }

    @Override public void readCustomNBT(@Nonnull NBTTagCompound nbt, boolean descPacket) {
        super.readCustomNBT(nbt, descPacket);
        boolean wasActive = getIsActive();
        readOwn(nbt);
        if (getIsActive() != wasActive && world != null && world.isRemote) { world.markBlockRangeForRenderUpdate(getPos().add(-4, -4, -4), getPos().add(4, 4, 4)); }
    }

    @Override public NonNullList<ItemStack> getInventory() { return inventory; }

    @Override public boolean isStackValid(int slot, ItemStack stack) {
        if (slot == FUEL_SLOT) { return StoneMultiblocks.isFuel(stack); }
        return slot == BUCKET_IN && FluidUtil.getFluidHandler(stack) != null;
    }

    @Override public boolean getIsActive() { return isLit() && !paused; }

    @Override public int booleanPropertyIndex(boolean activeState) { return activeState ? 1 : 0; }

    public StoneDoor getDoor() { return door; }

    public boolean isDoorOpen() { return door.isOpen(); }

    public void setDoor(boolean open, long time) { door.set(open, time); }

    public ICFluidTank getGas() { return gas; }

    public ICFluidTank getCreosote() { return creosote; }

    public int getProgress() { return progress; }

    public ItemStack getChamberItem() {
        ItemStack fuel = inventory.get(FUEL_SLOT);
        return fuel.isEmpty() ? burning : fuel;
    }

    public int getBurn() { return burn; }

    public int getBurnMax() { return burnMax; }

    public boolean isLit() { return burn > 0; }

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

    private static final class Result {
        public boolean consume;
        public int gas;
        public int creosote;
    }

    private static final class Input extends StoneItemInput {
        private final TileEntityTarStillMaster still;

        private Input(TileEntityTarStillMaster still) {
            super(still);
            this.still = still;
        }

        @Override public int getSlots() { return 1; }

        @Override @Nonnull public ItemStack getStackInSlot(int slot) { return slot == 0 ? still.getInventory().get(FUEL_SLOT) : ItemStack.EMPTY; }

        @Override @Nonnull public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
            if (slot != 0 || stack.isEmpty() || !StoneMultiblocks.isFuel(stack)) { return stack; }
            ItemStack remaining = ItemHandlerHelper.insertItem(new ICInventoryHandler(1, still, FUEL_SLOT, true, false), stack, simulate);
            if (remaining.getCount() < stack.getCount() && !simulate) { still.requestClientSync(); }
            return remaining;
        }
    }
}
