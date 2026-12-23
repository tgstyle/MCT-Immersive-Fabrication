package mctmods.immersivefabrication.common.tileentities;

import mctmods.immersivefabrication.common.multiblocks.metal.types.ColloidalMixerType;
import mctmods.immersivefabrication.common.recipes.ColloidalMixerRecipe;
import mctmods.immersivefabrication.common.recipes.ColloidalMixerRecipes;

import com.immersiveconvergence.api.network.ITileSyncReceiver;
import com.immersiveconvergence.api.util.ICFluidTank;
import com.immersiveconvergence.api.util.ICInventoryHandler;
import com.immersiveconvergence.api.util.ICSpinAngle;
import com.immersiveconvergence.api.util.ICUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

public class TileEntityColloidalMixerMaster extends TileEntityColloidalMixerSlave implements ICFluidTank.TankListener, ITileSyncReceiver {
    public static final int INGREDIENT_SLOTS = 8;
    public static final int INPUT_TANK = 8000;
    public static final int VESSEL = 8000;
    public static final int BUCKET = 1000;
    public static final int BATCH_TICKS = 800;
    private static final int SYNC_INTERVAL = 8;
    private NonNullList<ItemStack> inventory = NonNullList.withSize(INGREDIENT_SLOTS, ItemStack.EMPTY);
    private final ICFluidTank tank1 = new ICFluidTank(INPUT_TANK, this);
    private final ICFluidTank tank2 = new ICFluidTank(INPUT_TANK, this);
    private final ICFluidTank vessel = new ICFluidTank(VESSEL, this);
    private final IFluidTank[] internalTanks = {tank1, tank2, vessel};
    private final IFluidTank[] inputView = {tank1, tank2};
    private final ICInventoryHandler itemInput = new ICInventoryHandler(INGREDIENT_SLOTS, this, 0, true, false);
    private final List<FluidStack> batchInputs = new ArrayList<>();
    @Nullable private FluidStack batchOutput;
    private int batchEnergy;
    private int progress;
    private ColloidalMixerType status = ColloidalMixerType.NO_KEY;
    private ItemStack statusItem = ItemStack.EMPTY;
    private String statusFluid = "";
    private String recipeId = "";
    private final ICSpinAngle arm = new ICSpinAngle(9.0D);
    private final ICSpinAngle swirl = new ICSpinAngle(3.0D);

    @Override public boolean isDummy() { return false; }

    @Override public TileEntityColloidalMixerMaster master() { return this; }

    @Override @Nonnull public IFluidTank[] getInternalTanks() { return internalTanks; }

    @Override @Nonnull protected IFluidTank[] getAccessibleFluidTanks(@Nullable EnumFacing side, BlockPos position) {
        if (!formed) { return NO_TANKS; }
        if (isPoI("fluid_input0", side, position)) { return inputView; }
        if (isPoI("fluid_output0", side, position)) { return tankView(0, vessel); }
        return NO_TANKS;
    }

    @Override protected boolean canFillTankFrom(int iTank, @Nonnull EnumFacing side, @Nonnull FluidStack resource, BlockPos position) {
        if (!isPoI("fluid_input0", side, position)) { return false; }
        ColloidalMixerRecipe recipe = getPickedRecipe();
        return recipe != null && recipe.usesFluid(resource.getFluid()) && iTank == targetTank(recipe, resource.getFluid());
    }

    @Override protected boolean canDrainTankFrom(int iTank, @Nonnull EnumFacing side, BlockPos position) { return iTank == 2 && isPoI("fluid_output0", side, position); }

    @Override public void update() {
        if (!formed) { return; }
        super.update();
        if (world.isRemote) { return; }
        if (batchOutput != null) { mix(); }
        else {
            pushFluid("fluid_output0", vessel);
            start();
        }
    }

    private void start() {
        ColloidalMixerRecipe recipe = getPickedRecipe();
        if (vessel.getFluidAmount() > 0) {
            report(ColloidalMixerType.WAITING_DRAIN);
            return;
        }
        if (recipe == null) {
            report(ColloidalMixerType.NO_KEY);
            return;
        }
        int wrong = wrongTank(recipe);
        if (wrong > 0) {
            report(wrong == 1 ? ColloidalMixerType.WRONG_FLUID_1 : ColloidalMixerType.WRONG_FLUID_2);
            return;
        }
        List<ItemStack> stock = inventory;
        int[] take = new int[INGREDIENT_SLOTS];
        int missing = recipe.allot(stock, 1, take);
        if (missing >= 0) {
            report(ColloidalMixerType.MISSING_ITEM, recipe.getExample(missing), "");
            return;
        }
        int buckets = VESSEL / BUCKET;
        for (FluidStack fluid : recipe.getFluids()) {
            int held = held(fluid.getFluid()) / fluid.amount;
            if (held == 0) {
                report(ColloidalMixerType.MISSING_FLUID, ItemStack.EMPTY, fluid.getFluid().getName());
                return;
            }
            buckets = Math.min(buckets, held);
        }
        Arrays.fill(take, 0);
        while (recipe.allot(stock, buckets, take) >= 0) {
            buckets--;
            Arrays.fill(take, 0);
        }
        int energy = recipe.getEnergy() * buckets;
        if (isRSDisabled()) {
            report(ColloidalMixerType.REDSTONE);
            return;
        }
        if (energyStorage.getEnergyStored() < energy / BATCH_TICKS) {
            report(ColloidalMixerType.NO_POWER);
            return;
        }
        for (int slot = 0; slot < INGREDIENT_SLOTS; slot++) {
            if (take[slot] > 0) { ICUtils.modifyInvStackSize(inventory, slot, -take[slot]); }
        }
        batchInputs.clear();
        for (FluidStack fluid : recipe.getFluids()) {
            ICFluidTank tank = tankOf(fluid.getFluid());
            if (tank != null) { batchInputs.add(tank.drain(fluid.amount * buckets, true)); }
        }
        batchOutput = new FluidStack(recipe.getOutput(), BUCKET * buckets);
        batchEnergy = energy;
        progress = 0;
        report(ColloidalMixerType.RUNNING);
        doGraphicalUpdates(0);
    }

    private void mix() {
        if (isRSDisabled()) {
            report(ColloidalMixerType.REDSTONE);
            return;
        }
        int need = energyDue(progress + 1) - energyDue(progress);
        if (energyStorage.getEnergyStored() < need) {
            report(ColloidalMixerType.NO_POWER);
            return;
        }
        energyStorage.extractEnergy(need, false);
        progress++;
        report(ColloidalMixerType.RUNNING);
        if (progress >= BATCH_TICKS) {
            vessel.fill(batchOutput, true);
            clearBatch();
            requestClientSync();
        }
        else if (progress % SYNC_INTERVAL == 0) { requestClientSync(); }
        efficientMarkDirty();
    }

    private int energyDue(int ticks) { return (int)((long)batchEnergy * ticks / BATCH_TICKS); }

    private void clearBatch() {
        batchOutput = null;
        batchInputs.clear();
        batchEnergy = 0;
        progress = 0;
    }

    private void report(ColloidalMixerType reason) { report(reason, ItemStack.EMPTY, ""); }

    private void report(ColloidalMixerType reason, ItemStack item, String fluid) {
        if (status == reason && statusFluid.equals(fluid) && ItemStack.areItemStacksEqual(statusItem, item)) { return; }
        status = reason;
        statusItem = item.copy();
        statusFluid = fluid;
        efficientMarkDirty();
        requestClientSync();
    }

    @Nullable public ColloidalMixerRecipe getPickedRecipe() { return ColloidalMixerRecipes.byId(recipeId); }

    private static boolean holds(ICFluidTank tank, Fluid fluid) {
        FluidStack stack = tank.getFluid();
        return stack != null && stack.getFluid() == fluid;
    }

    private static boolean foreign(@Nullable ColloidalMixerRecipe recipe, ICFluidTank tank) {
        FluidStack stack = tank.getFluid();
        return stack != null && (recipe == null || !recipe.usesFluid(stack.getFluid()));
    }

    @Nullable private ICFluidTank tankOf(Fluid fluid) {
        if (holds(tank1, fluid)) { return tank1; }
        return holds(tank2, fluid) ? tank2 : null;
    }

    private int held(Fluid fluid) {
        ICFluidTank tank = tankOf(fluid);
        return tank == null ? 0 : tank.getFluidAmount();
    }

    private int targetTank(ColloidalMixerRecipe recipe, Fluid fluid) {
        if (holds(tank1, fluid)) { return 0; }
        if (holds(tank2, fluid)) { return 1; }
        if (tank1.getFluid() == null) { return 0; }
        return recipe.getFluids().size() > 1 && tank2.getFluid() == null ? 1 : -1;
    }

    private int wrongTank(ColloidalMixerRecipe recipe) {
        boolean lacking = false;
        for (FluidStack fluid : recipe.getFluids()) {
            if (held(fluid.getFluid()) < fluid.amount) { lacking = true; }
        }
        if (!lacking) { return 0; }
        if (recipe.getFluids().size() == 1) { return tankOf(recipe.getFluids().get(0).getFluid()) == null && tank1.getFluid() != null ? 1 : 0; }
        if (foreign(recipe, tank1)) { return 1; }
        return foreign(recipe, tank2) ? 2 : 0;
    }

    @Override protected int clearInputTanks() {
        ColloidalMixerRecipe recipe = getPickedRecipe();
        boolean unused = foreign(recipe, tank1) || foreign(recipe, tank2);
        int cleared = 0;
        for (ICFluidTank tank : new ICFluidTank[]{tank1, tank2}) {
            if (tank.getFluid() == null || unused && !foreign(recipe, tank)) { continue; }
            tank.drain(Integer.MAX_VALUE, true);
            cleared++;
        }
        return cleared;
    }

    @Override public void TankContentsChanged() {
        if (world == null || world.isRemote) { return; }
        efficientMarkDirty();
        requestClientSync();
    }

    @Override public void doGraphicalUpdates(int slot) {
        if (world == null || world.isRemote) { return; }
        efficientMarkDirty();
        requestClientSync();
        notifyComparators();
    }

    @Override public NonNullList<ItemStack> getInventory() { return inventory; }

    @Override public void receiveMessageFromClient(NBTTagCompound message) {
        if (!message.hasKey("recipe", 8)) { return; }
        String id = message.getString("recipe");
        if (id.equals(recipeId) || !id.isEmpty() && ColloidalMixerRecipes.byId(id) == null) { return; }
        recipeId = id;
        doGraphicalUpdates(0);
    }

    @Override public void receiveMessageFromServer(NBTTagCompound message) {}

    @Override public boolean isStackValid(int slot, ItemStack stack) {
        ColloidalMixerRecipe recipe = getPickedRecipe();
        if (recipe == null || slot < 0 || slot >= INGREDIENT_SLOTS) { return false; }
        if (ItemHandlerHelper.canItemStacksStack(stack, inventory.get(slot))) { return recipe.accepts(stack, Collections.emptyList()); }
        List<ItemStack> others = new ArrayList<>(inventory);
        others.set(slot, ItemStack.EMPTY);
        return recipe.accepts(stack, others);
    }

    @Override public int getSlotLimit(int slot) { return 64; }

    @Override public void writeCustomNBT(@Nonnull NBTTagCompound nbt, boolean descPacket) {
        super.writeCustomNBT(nbt, descPacket);
        nbt.setTag("inventory", ICUtils.writeInventory(inventory));
        nbt.setTag("tank1", tank1.writeToNBT(new NBTTagCompound()));
        nbt.setTag("tank2", tank2.writeToNBT(new NBTTagCompound()));
        nbt.setTag("vessel", vessel.writeToNBT(new NBTTagCompound()));
        nbt.setInteger("status", status.ordinal());
        if (!statusItem.isEmpty()) { nbt.setTag("statusItem", statusItem.writeToNBT(new NBTTagCompound())); }
        nbt.setString("statusFluid", statusFluid);
        if (!recipeId.isEmpty()) { nbt.setString("recipe", recipeId); }
        if (batchOutput == null) { return; }
        nbt.setTag("batchOutput", batchOutput.writeToNBT(new NBTTagCompound()));
        for (int i = 0; i < batchInputs.size(); i++) { nbt.setTag("batchInput" + i, batchInputs.get(i).writeToNBT(new NBTTagCompound())); }
        nbt.setInteger("batchEnergy", batchEnergy);
        nbt.setInteger("progress", progress);
    }

    @Override public void readCustomNBT(@Nonnull NBTTagCompound nbt, boolean descPacket) {
        super.readCustomNBT(nbt, descPacket);
        inventory = ICUtils.readInventory(nbt.getTagList("inventory", 10), INGREDIENT_SLOTS);
        readTank(tank1, nbt.getCompoundTag("tank1"));
        readTank(tank2, nbt.getCompoundTag("tank2"));
        readTank(vessel, nbt.getCompoundTag("vessel"));
        status = ColloidalMixerType.byIndex(nbt.getInteger("status"));
        statusItem = nbt.hasKey("statusItem", 10) ? new ItemStack(nbt.getCompoundTag("statusItem")) : ItemStack.EMPTY;
        statusFluid = nbt.getString("statusFluid");
        recipeId = nbt.getString("recipe");
        clearBatch();
        FluidStack output = FluidStack.loadFluidStackFromNBT(nbt.getCompoundTag("batchOutput"));
        if (output == null || output.amount <= 0) { return; }
        output.amount = Math.min(output.amount, VESSEL);
        batchOutput = output;
        for (int i = 0; i < ColloidalMixerRecipe.MAX_FLUIDS; i++) {
            FluidStack input = FluidStack.loadFluidStackFromNBT(nbt.getCompoundTag("batchInput" + i));
            if (input == null || input.amount <= 0) { continue; }
            input.amount = Math.min(input.amount, INPUT_TANK);
            batchInputs.add(input);
        }
        batchEnergy = MathHelper.clamp(nbt.getInteger("batchEnergy"), 0, ColloidalMixerRecipe.MAX_ENERGY * (VESSEL / BUCKET));
        progress = MathHelper.clamp(nbt.getInteger("progress"), 0, BATCH_TICKS - 1);
    }

    private static void readTank(ICFluidTank tank, NBTTagCompound nbt) {
        tank.readFromNBT(nbt);
        FluidStack stack = tank.getFluid();
        if (stack == null) { return; }
        if (stack.amount <= 0) { tank.setFluid(null); }
        else { stack.amount = Math.min(stack.amount, tank.getCapacity()); }
    }

    public IItemHandler getItemInput() { return itemInput; }

    public ICFluidTank getTank1() { return tank1; }

    public ICFluidTank getTank2() { return tank2; }

    public ICFluidTank getVessel() { return vessel; }

    public boolean isMixing() { return batchOutput != null && status == ColloidalMixerType.RUNNING; }

    public float armAngle(double time) { return arm.advance(time, isMixing()); }

    public float swirlAngle(double time) { return swirl.advance(time, isMixing()); }

    @SideOnly(Side.CLIENT) @Override @Nonnull public AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(getBlockPosForPos(0)).union(new AxisAlignedBB(getBlockPosForPos(structureDimensions[0] * structureDimensions[1] * structureDimensions[2] - 1))); }

    public int getProgress() { return progress; }

    @Nullable public FluidStack getBatchOutput() { return batchOutput; }

    public List<FluidStack> getBatchInputs() { return Collections.unmodifiableList(batchInputs); }

    public ColloidalMixerType getStatus() { return status; }

    public ItemStack getStatusItem() { return statusItem; }

    public String getStatusFluid() { return statusFluid; }

    public boolean isSecondTankLocked() {
        ColloidalMixerRecipe recipe = getPickedRecipe();
        return recipe != null && recipe.getFluids().size() == 1 && !holds(tank2, recipe.getFluids().get(0).getFluid());
    }
}
