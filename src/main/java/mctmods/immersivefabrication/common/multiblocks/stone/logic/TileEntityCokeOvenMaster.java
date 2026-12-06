package mctmods.immersivefabrication.common.multiblocks.stone.logic;

import mctmods.immersivefabrication.common.blocks.stone.StoneDecorationType;
import mctmods.immersivefabrication.common.multiblocks.stone.CokeOvenMultiblock;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneItemInput;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneItemInputHolder;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblocks;
import mctmods.immersivefabrication.common.util.FluidTanks;
import mctmods.immersivefabrication.core.registration.IFabBlocks;
import mctmods.immersivefabrication.core.registration.IFabFluids;

import com.immersiveconvergence.api.multiblock.ICBlockInterfaces;
import com.immersiveconvergence.api.multiblock.PoICache;
import com.immersiveconvergence.api.network.ITileSyncReceiver;
import com.immersiveconvergence.api.util.ICFluidTank;
import com.immersiveconvergence.api.util.ICUtils;
import com.immersiveconvergence.api.util.IICInventory;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.oredict.OreDictionary;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class TileEntityCokeOvenMaster extends TileEntityCokeOvenSlave implements IICInventory, ITileSyncReceiver, ICBlockInterfaces.IActiveState, ICFluidTank.TankListener, StoneItemInputHolder {
    public static final int COOK_UNITS = 19200;
    public static final int GAS_PER_BLOCK = 2000;
    public static final int FLUE_BURN_TICKS_PER_MB = 4;
    public static final int TANK = 8000;
    public static final int FIRE_TICKS = 60;
    public static final int DOOR_TICKS = 10;
    public static final float DOOR_ANGLE = -90f;
    private NonNullList<ItemStack> inventory = NonNullList.withSize(3, ItemStack.EMPTY);
    private final ICFluidTank rcog = new ICFluidTank(TANK, this);
    private final ICFluidTank flue = new ICFluidTank(TANK, this);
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
    private final Input input = new Input(this);
    private final IFluidTank[] internalTanks = {rcog, flue};

    @Override public boolean isDummy() { return false; }

    @Override @Nonnull public IFluidTank[] getInternalTanks() { return internalTanks; }

    @Override @Nonnull protected IFluidTank[] getAccessibleFluidTanks(@Nullable EnumFacing side, BlockPos position) {
        if (!formed) { return NO_TANKS; }
        if (isPoI("fluid_output0", side, position)) { return tankView(0, rcog); }
        if (isPoI("fluid_output1", side, position)) { return tankView(1, flue); }
        return NO_TANKS;
    }

    @Override protected boolean canDrainTankFrom(int iTank, @Nonnull EnumFacing side, BlockPos position) {
        return iTank == 0 && isPoI("fluid_output0", side, position) || iTank == 1 && isPoI("fluid_output1", side, position);
    }

    @Override protected boolean canFillTankFrom(int iTank, @Nonnull EnumFacing side, @Nonnull FluidStack resource, BlockPos position) { return false; }

    @Override public StoneItemInput getInput() { return input; }

    @Override public TileEntityCokeOvenMaster master() { return this; }

    @Override public void update() {
        if (!formed) { return; }
        super.update();
        if (world.isRemote) {
            if (fire > 0 && world.getTotalWorldTime() % 3 == 0) {
                BlockPos chamberPos = getPos().offset(getFacing());
                world.spawnParticle(EnumParticleTypes.FLAME, chamberPos.getX() + 0.3 + world.rand.nextDouble() * 0.4, chamberPos.getY() + 0.2 + world.rand.nextDouble() * 0.4, chamberPos.getZ() + 0.3 + world.rand.nextDouble() * 0.4, 0.0, 0.02, 0.0);
            }
            return;
        }
        boolean wasActive = getIsActive();
        boolean wasPaused = paused;
        boolean wanted = isCoalBlock(getChamber()) && !doorOpen;
        int[] burnTimes = new int[2];
        for (int i = 0; i < 2; i++) { burnTimes[i] = StoneMultiblocks.burnTime(inventory.get(i + 1)); }
        Fluid flueFluid = flueGas();
        Result result = tick(wanted, burnTimes, rcog.getFluidAmount(), flue.getFluidAmount(), flueFluid != null);
        boolean changed = result.finished;
        for (int i = 0; i < 2; i++) {
            if (result.consume[i]) {
                StoneMultiblocks.consumeOne(inventory, i + 1);
                changed = true;
            }
        }
        if (result.gas > 0) { rcog.fill(new FluidStack(rawGas(), result.gas), true); }
        if (result.flue > 0 && flueFluid != null) { flue.fill(new FluidStack(flueFluid, result.flue), true); }
        if (result.finished) { setChamber(cokeBlock()); }
        boolean pushed = world.getTotalWorldTime() % 8 == 0 && pushCoke();
        changed |= pushed;
        StoneMultiblocks.pushFluid(this, "fluid_output0", rcog);
        StoneMultiblocks.pushFluid(this, "fluid_output1", flue);
        if (fire > 0) {
            fire--;
            changed = true;
        }
        boolean active = getIsActive();
        if (active != wasActive || paused != wasPaused) {
            markContainingBlockForUpdate(null);
            notifyNearbyClients();
        }
        else if (result.finished || pushed || active && world.getTotalWorldTime() % 8 == 0) { notifyNearbyClients(); }
        if (changed || active) { world.getChunk(getPos()).markDirty(); }
    }

    private boolean pushCoke() {
        if (!isCokeBlock(getChamber())) { return false; }
        PoICache port = poi("item_output0");
        int portIndex = toFlatIndex(port.position);
        if (tryInsert(poiFrontPos(port))) { return true; }
        CokeOvenMultiblock layout = CokeOvenMultiblock.instance;
        int bottomCells = layout.length * layout.width;
        for (int i = 0; i < bottomCells; i++) {
            if (i != portIndex && tryInsert(getBlockPosForPos(i).down())) { return true; }
        }
        return false;
    }

    private boolean tryInsert(BlockPos target) {
        TileEntity tile = world.getTileEntity(target);
        if (tile == null || !tile.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, EnumFacing.UP)) { return false; }
        IItemHandler handler = tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, EnumFacing.UP);
        if (handler == null || !ItemHandlerHelper.insertItemStacked(handler, ItemHandlerHelper.copyStackWithSize(getChamber(), 1), false).isEmpty()) { return false; }
        setChamber(ItemStack.EMPTY);
        return true;
    }

    private void writeOwn(NBTTagCompound nbt) {
        nbt.setTag("inventory", ICUtils.writeInventory(inventory));
        nbt.setInteger("processTimeRemaining", progress == 0 ? 0 : COOK_UNITS - progress);
        nbt.setInteger("flueRemainder", flueRemainder);
        nbt.setIntArray("burnRemaining", burn.clone());
        nbt.setIntArray("totalBurnTime", burnMax.clone());
        nbt.setBoolean("paused", paused);
        nbt.setInteger("fuelNext", fuelNext);
        nbt.setBoolean("doorOpen", doorOpen);
        nbt.setLong("doorTime", doorTime);
        nbt.setInteger("fire", fire);
        nbt.setTag("tank0", rcog.writeToNBT(new NBTTagCompound()));
        nbt.setTag("tank1", flue.writeToNBT(new NBTTagCompound()));
    }

    private void readOwn(NBTTagCompound nbt) {
        inventory = ICUtils.readInventory(nbt.getTagList("inventory", 10), 3);
        int remaining = nbt.getInteger("processTimeRemaining");
        progress = remaining <= 0 ? 0 : COOK_UNITS - Math.min(remaining, COOK_UNITS);
        flueRemainder = nbt.getInteger("flueRemainder");
        readArray(nbt.getIntArray("burnRemaining"), burn);
        readArray(nbt.getIntArray("totalBurnTime"), burnMax);
        paused = nbt.getBoolean("paused");
        stepped = false;
        fuelNext = nbt.getInteger("fuelNext");
        doorOpen = nbt.getBoolean("doorOpen");
        doorTime = nbt.getLong("doorTime");
        fire = nbt.getInteger("fire");
        FluidTanks.read(rcog, nbt.getCompoundTag("tank0"));
        FluidTanks.read(flue, nbt.getCompoundTag("tank1"));
    }

    @Override public void writeCustomNBT(@Nonnull NBTTagCompound nbt, boolean descPacket) {
        super.writeCustomNBT(nbt, descPacket);
        writeOwn(nbt);
    }

    @Override public void readCustomNBT(@Nonnull NBTTagCompound nbt, boolean descPacket) {
        super.readCustomNBT(nbt, descPacket);
        readOwn(nbt);
    }

    private NBTTagCompound ownTag() {
        NBTTagCompound tag = new NBTTagCompound();
        writeOwn(tag);
        return tag;
    }

    private void notifyNearbyClients() { StoneMultiblocks.notifyNearby(this, ownTag()); }

    @Override public void receiveMessageFromServer(NBTTagCompound message) { readOwn(message); }

    @Override public void TankContentsChanged() {
        if (world == null || world.isRemote) { return; }
        world.getChunk(getPos()).markDirty();
        requestClientSync();
    }

    @Override public void disassemble() {
        if (!world.isRemote) {
            StoneMultiblocks.dropAll(world, getPos(), inventory);
            inventory.clear();
        }
        super.disassemble();
    }

    @Override public NonNullList<ItemStack> getInventory() { return inventory; }

    @Override public boolean isStackValid(int slot, ItemStack stack) { return slot == 0 ? isCoalBlock(stack) : StoneMultiblocks.isFuel(stack); }

    @Override public void doGraphicalUpdates(int slot) { StoneMultiblocks.saveAndSync(this, null); }

    @Override public boolean getIsActive() { return stepped && !paused; }

    public ItemStack getChamber() { return inventory.get(0); }

    public void setChamber(ItemStack stack) { inventory.set(0, stack); }

    public boolean isDoorOpen() { return doorOpen; }

    public long getDoorTime() { return doorTime; }

    public void setDoor(boolean open, long time) {
        doorOpen = open;
        doorTime = time;
    }

    public int getFire() { return fire; }

    public void setFire(int ticks) { fire = ticks; }

    public void sync() { StoneMultiblocks.saveAndSync(this, ownTag()); }

    public int getFuelNext() { return fuelNext; }

    public void setFuelNext(int slot) { fuelNext = slot; }

    public ICFluidTank getRcog() { return rcog; }

    public ICFluidTank getFlue() { return flue; }

    public int getProgress() { return progress; }

    public int getBurn(int side) { return burn[side]; }

    public boolean isLit() { return burn[0] > 0 || burn[1] > 0; }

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

    private static void readArray(int[] source, int[] target) {
        for (int i = 0; i < target.length; i++) {
            target[i] = source.length == target.length ? source[i] : 0;
        }
    }

    @Nullable private static Fluid flueGas() { return FluidRegistry.getFluid("fluegas"); }

    private static Fluid rawGas() { return IFabFluids.cokeOvenGas; }

    public static ItemStack cokeBlock() {
        if (Loader.isModLoaded("immersiveengineering")) {
            Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("immersiveengineering", "stone_decoration"));
            if (block != null && block != Blocks.AIR) { return new ItemStack(block, 1, 3); }
        }
        return new ItemStack(IFabBlocks.stoneDecoration, 1, StoneDecorationType.COAL_COKE.getMeta());
    }

    public static boolean isCoalBlock(ItemStack stack) { return hasOre(stack, "blockCoal"); }

    public static boolean isCokeBlock(ItemStack stack) { return hasOre(stack, "blockFuelCoke"); }

    private static boolean hasOre(ItemStack stack, String name) {
        if (stack.isEmpty()) { return false; }
        for (int id : OreDictionary.getOreIDs(stack)) {
            if (name.equals(OreDictionary.getOreName(id))) { return true; }
        }
        return false;
    }

    private static final class Result {
        public final boolean[] consume = new boolean[2];
        public int gas;
        public int flue;
        public boolean finished;
    }

    private static final class Input extends StoneItemInput {
        private final TileEntityCokeOvenMaster oven;

        private Input(TileEntityCokeOvenMaster oven) {
            super(oven);
            this.oven = oven;
        }

        @Override public int getSlots() { return 3; }

        @Override @Nonnull public ItemStack getStackInSlot(int slot) {
            if (slot >= 0 && slot < 3) { return oven.getInventory().get(slot); }
            return ItemStack.EMPTY;
        }

        @Override @Nonnull public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
            if (stack.isEmpty()) { return stack; }
            if (isCoalBlock(stack)) { return insertChamber(stack, simulate); }
            if (!StoneMultiblocks.isFuel(stack)) { return stack; }
            return insertFuel(stack, simulate);
        }

        private ItemStack insertChamber(ItemStack stack, boolean simulate) {
            if (!oven.getChamber().isEmpty()) { return stack; }
            if (!simulate) {
                oven.setChamber(ItemHandlerHelper.copyStackWithSize(stack, 1));
                sync(0);
            }
            return stack.getCount() > 1 ? ItemHandlerHelper.copyStackWithSize(stack, stack.getCount() - 1) : ItemStack.EMPTY;
        }

        private ItemStack insertFuel(ItemStack stack, boolean simulate) {
            int first = oven.getFuelNext() == 0 ? 0 : 1;
            ItemStack remaining = insertStacked(oven.getInventory().subList(1, 3), first, stack, simulate);
            if (remaining.getCount() < stack.getCount() && !simulate) {
                oven.setFuelNext(1 - first);
                sync(1);
            }
            return remaining;
        }
    }
}
