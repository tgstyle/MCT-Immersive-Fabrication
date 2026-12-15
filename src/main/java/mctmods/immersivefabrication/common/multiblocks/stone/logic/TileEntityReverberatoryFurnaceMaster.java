package mctmods.immersivefabrication.common.multiblocks.stone.logic;

import mctmods.immersivefabrication.common.multiblocks.stone.ReverberatoryMode;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneItemInput;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneItemInputHolder;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblocks;
import mctmods.immersivefabrication.common.recipes.ReverberatoryRecipes;
import mctmods.immersivefabrication.common.util.StoneDoor;

import com.immersiveconvergence.ImmersiveConvergence;
import com.immersiveconvergence.api.particles.ICParticleKind;
import com.immersiveconvergence.api.multiblock.BlockMatcher;
import com.immersiveconvergence.api.multiblock.ICBlockInterfaces;
import com.immersiveconvergence.api.network.ITileSyncReceiver;
import com.immersiveconvergence.api.util.ICUtils;
import com.immersiveconvergence.api.util.IICInventory;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.items.ItemHandlerHelper;

import javax.annotation.Nonnull;

public class TileEntityReverberatoryFurnaceMaster extends TileEntityReverberatoryFurnaceSlave implements IICInventory, ICBlockInterfaces.IActiveState, StoneItemInputHolder, ITileSyncReceiver {
    public static final int CYCLE_TICKS = 80;
    public static final int SLOTS = 6;
    public static final int FUEL_SLOT = 0;
    public static final int INPUT_A = 1;
    public static final int INPUT_B = 2;
    private static final int BLOCK_INGOTS = 9;
    private static final String[] FUEL_ORES = {"coal", "charcoal", "fuelCoke", "blockCoal", "blockFuelCoke"};
    private static final BlockPos CHIMNEY = new BlockPos(1, 3, 1);
    private NonNullList<ItemStack> inventory = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    private ReverberatoryMode mode = ReverberatoryMode.AUTOMATIC;
    private ItemStack pendingOut = ItemStack.EMPTY;
    private boolean blockMode;
    private ReverberatoryMode requestedMode;
    private int requestedBlock = -1;
    private final StoneDoor door = new StoneDoor();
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
    private final Input input = new Input(this);

    @Override public boolean isDummy() { return false; }

    @Override public TileEntityReverberatoryFurnaceMaster master() { return this; }

    @Override public StoneItemInput getInput() { return input; }

    @Override public void update() {
        if (!formed) { return; }
        super.update();
        if (world.isRemote) {
            spawnSmoke();
            return;
        }
        serverTick();
    }

    @SideOnly(Side.CLIENT) private void spawnSmoke() {
        if (!active || world.getTotalWorldTime() % 4 != 0) { return; }
        BlockPos top = getBlockPosForPos(CHIMNEY);
        if (ImmersiveConvergence.proxy.skipParticles(world.rand, top, 64)) { return; }
        ImmersiveConvergence.proxy.addParticle(ICParticleKind.COLORED_SMOKE, world, top.getX() + 0.5, top.getY() + 1.0, top.getZ() + 0.5, 0, 0.125, 0, 0.2f, 0.2f, 0.2f);
    }

    private void serverTick() {
        boolean wasActive = active;
        boolean wasStreaming = streaming;
        boolean wasSlagging = slagging;
        boolean changed = false;
        boolean outputs = false;
        boolean blocked = false;
        ReverberatoryRecipes.Match match = startable();
        if (applyRequests(match == null)) {
            outputs = true;
            match = startable();
        }
        if (runLeft == 0 && pending > 0 && (!blockMode || match != null && !ItemHandlerHelper.canItemStacksStack(pendingOut, match.recipe.getIngot()))) {
            outputs |= flushPending();
            blocked = pending > 0;
        }
        active = false;
        if (runLeft == 0 && match == null) { progress = 0; }
        else if (!blocked && canOutput(ingotOf(match), slagOf(match))) {
            if (burn == 0 && isFuel(inventory.get(FUEL_SLOT))) {
                burn = StoneMultiblocks.burnTime(inventory.get(FUEL_SLOT));
                burnMax = burn;
                ICUtils.consumeOne(inventory, FUEL_SLOT);
                changed = true;
            }
            if (burn > 0) {
                if (match != null) { startRun(match); }
                active = true;
                burn--;
                progress++;
                if (progress >= CYCLE_TICKS) {
                    complete();
                    outputs = true;
                }
            }
        }
        streaming = active;
        slagging = active && !slagOf(match).isEmpty();
        fill = fillOf(ingotOf(match));
        if (active && world.getTotalWorldTime() % 8 == 0) { requestClientSync(); }
        if (active != wasActive || streaming != wasStreaming || slagging != wasSlagging || outputs) { sync(); }
        if (changed || outputs || active) { world.getChunk(getPos()).markDirty(); }
    }

    private ReverberatoryRecipes.Match startable() {
        if (runLeft > 0) { return null; }
        ReverberatoryRecipes.Match match = ReverberatoryRecipes.find(mode, inventory.get(INPUT_A), inventory.get(INPUT_B));
        if (match == null) { return null; }
        int cycles = cyclesOf(match.recipe.getIngot());
        boolean stocked = inventory.get(INPUT_A + match.first).getCount() >= cycles && (match.second < 0 || inventory.get(INPUT_A + match.second).getCount() >= cycles);
        return stocked ? match : null;
    }

    private int cyclesOf(ItemStack ingot) { return blockOf(ingot).isEmpty() ? 1 : (BLOCK_INGOTS + ingot.getCount() - 1) / ingot.getCount(); }

    private ItemStack blockOf(ItemStack ingot) { return blockMode ? ReverberatoryRecipes.blockOf(ingot) : ItemStack.EMPTY; }

    private ItemStack ingotOf(ReverberatoryRecipes.Match match) { return runLeft > 0 ? runIngot : match == null ? ItemStack.EMPTY : match.recipe.getIngot(); }

    private ItemStack slagOf(ReverberatoryRecipes.Match match) { return runLeft > 0 ? runSlag : match == null ? ItemStack.EMPTY : match.recipe.getSlag(); }

    private void startRun(ReverberatoryRecipes.Match match) {
        runIngot = match.recipe.getIngot().copy();
        runSlag = match.recipe.getSlag().copy();
        runLeft = cyclesOf(runIngot);
        for (int i = 0; i < runLeft; i++) {
            ICUtils.consumeOne(inventory, INPUT_A + match.first);
            if (match.second >= 0) { ICUtils.consumeOne(inventory, INPUT_A + match.second); }
        }
    }

    private int fillOf(ItemStack ingot) {
        if (ingot.isEmpty() || blockOf(ingot).isEmpty()) { return progress * 1000 / CYCLE_TICKS; }
        return Math.min(1000, (pending * CYCLE_TICKS + progress * ingot.getCount()) * 1000 / (BLOCK_INGOTS * CYCLE_TICKS));
    }

    private boolean flushPending() {
        int moved = Math.min(pending, room(inventory.get(LEFTOVER_SLOT), pendingOut));
        if (moved <= 0) { return false; }
        add(LEFTOVER_SLOT, ItemHandlerHelper.copyStackWithSize(pendingOut, moved));
        pending -= moved;
        if (pending == 0) { pendingOut = ItemStack.EMPTY; }
        return true;
    }

    private boolean canOutput(ItemStack ingot, ItemStack slag) {
        if (!slag.isEmpty() && room(inventory.get(SLAG_SLOT), slag) < slag.getCount()) { return false; }
        ItemStack block = blockOf(ingot);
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
        runLeft--;
        if (!slag.isEmpty()) { add(SLAG_SLOT, slag); }
        ItemStack block = blockOf(ingot);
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

    public static boolean isFuel(ItemStack stack) {
        if (!StoneMultiblocks.isFuel(stack)) { return false; }
        if (stack.getItem() == Items.COAL) { return true; }
        for (String ore : FUEL_ORES) { if (BlockMatcher.hasOreName(stack, ore)) { return true; } }
        return false;
    }

    @Override public void receiveMessageFromClient(NBTTagCompound message) {
        if (!message.hasKey("button")) { return; }
        int button = message.getInteger("button");
        if (button == 0) {
            requestedMode = getShownMode().next();
            if (requestedMode == mode) { requestedMode = null; }
        } else if (button == 1) {
            requestedBlock = isShownBlockMode() ? 0 : 1;
            if ((requestedBlock == 1) == blockMode) { requestedBlock = -1; }
        } else { return; }
        applyRequests(false);
        sync();
        markDirty();
    }

    @Override public void receiveMessageFromServer(NBTTagCompound message) {}

    @Override public void writeCustomNBT(@Nonnull NBTTagCompound nbt, boolean descPacket) {
        super.writeCustomNBT(nbt, descPacket);
        nbt.setTag("inventory", ICUtils.writeInventory(inventory));
        nbt.setInteger("burnRemaining", burn);
        nbt.setInteger("totalBurnTime", burnMax);
        nbt.setInteger("progress", progress);
        if (descPacket) { nbt.setInteger("fill", fill); }
        nbt.setInteger("mode", mode.ordinal());
        nbt.setBoolean("blockMode", blockMode);
        nbt.setInteger("requestedMode", requestedMode == null ? -1 : requestedMode.ordinal());
        nbt.setInteger("requestedBlock", requestedBlock);
        nbt.setInteger("pending", pending);
        if (pending > 0) { nbt.setTag("pendingOut", pendingOut.writeToNBT(new NBTTagCompound())); }
        nbt.setInteger("runLeft", runLeft);
        if (runLeft > 0) {
            nbt.setTag("runIngot", runIngot.writeToNBT(new NBTTagCompound()));
            nbt.setTag("runSlag", runSlag.writeToNBT(new NBTTagCompound()));
        }
        door.write(nbt);
        nbt.setBoolean("streaming", streaming);
        nbt.setBoolean("slagging", slagging);
        nbt.setBoolean("active", active);
    }

    @Override public void readCustomNBT(@Nonnull NBTTagCompound nbt, boolean descPacket) {
        super.readCustomNBT(nbt, descPacket);
        inventory = ICUtils.readInventory(nbt.getTagList("inventory", 10), SLOTS);
        burn = nbt.getInteger("burnRemaining");
        burnMax = nbt.getInteger("totalBurnTime");
        progress = nbt.getInteger("progress");
        if (descPacket) { fill = nbt.getInteger("fill"); }
        mode = nbt.hasKey("mode") ? ReverberatoryMode.fromOrdinal(nbt.getInteger("mode")) : ReverberatoryMode.AUTOMATIC;
        blockMode = nbt.getBoolean("blockMode");
        requestedMode = nbt.hasKey("requestedMode") && nbt.getInteger("requestedMode") >= 0 ? ReverberatoryMode.fromOrdinal(nbt.getInteger("requestedMode")) : null;
        requestedBlock = nbt.hasKey("requestedBlock") ? nbt.getInteger("requestedBlock") : -1;
        pending = Math.max(0, Math.min(BLOCK_INGOTS - 1, nbt.getInteger("pending")));
        pendingOut = pending > 0 ? new ItemStack(nbt.getCompoundTag("pendingOut")) : ItemStack.EMPTY;
        runLeft = Math.max(0, nbt.getInteger("runLeft"));
        runIngot = runLeft > 0 ? new ItemStack(nbt.getCompoundTag("runIngot")) : ItemStack.EMPTY;
        runSlag = runLeft > 0 ? new ItemStack(nbt.getCompoundTag("runSlag")) : ItemStack.EMPTY;
        door.read(nbt);
        streaming = nbt.getBoolean("streaming");
        slagging = nbt.getBoolean("slagging");
        boolean wasActive = active;
        active = nbt.getBoolean("active");
        if (active != wasActive && world != null && world.isRemote) { world.markBlockRangeForRenderUpdate(getPos().add(-4, -4, -4), getPos().add(4, 4, 4)); }
    }

    @Override public NonNullList<ItemStack> getInventory() { return inventory; }

    @Override public NonNullList<ItemStack> getDroppedItems() {
        NonNullList<ItemStack> drops = NonNullList.create();
        for (ItemStack stack : inventory) { drops.add(stack.copy()); }
        if (pending > 0) { drops.add(ItemHandlerHelper.copyStackWithSize(pendingOut, pending)); }
        return drops;
    }

    @Override public boolean isStackValid(int slot, ItemStack stack) {
        if (slot == FUEL_SLOT) { return isFuel(stack); }
        return (slot == INPUT_A || slot == INPUT_B) && ReverberatoryRecipes.isInput(stack);
    }

    @Override public boolean getIsActive() { return active; }

    @Override public int booleanPropertyIndex(boolean activeState) { return activeState ? 1 : 0; }

    public ReverberatoryMode getMode() { return mode; }

    public boolean isBlockMode() { return blockMode; }

    public ReverberatoryMode getShownMode() { return requestedMode != null ? requestedMode : mode; }

    public boolean isShownBlockMode() { return requestedBlock >= 0 ? requestedBlock == 1 : blockMode; }

    public int getFill() { return fill; }

    public int getBurn() { return burn; }

    public int getBurnMax() { return burnMax; }

    public boolean isStreaming() { return streaming; }

    public boolean isSlagging() { return slagging; }

    public StoneDoor getDoor() { return door; }

    public boolean isDoorOpen() { return door.isOpen(); }

    public int getPending() { return pending; }

    public void setDoor(boolean open, long time) { door.set(open, time); }

    private static final class Input extends StoneItemInput {
        private final TileEntityReverberatoryFurnaceMaster furnace;

        private Input(TileEntityReverberatoryFurnaceMaster furnace) {
            super(furnace);
            this.furnace = furnace;
        }

        @Override public int getSlots() { return 3; }

        @Override @Nonnull public ItemStack getStackInSlot(int slot) { return slot >= 0 && slot < 3 ? furnace.getInventory().get(slot) : ItemStack.EMPTY; }

        @Override @Nonnull public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
            if (stack.isEmpty()) { return stack; }
            boolean fuel = isFuel(stack);
            if (!fuel && !accepts(stack)) { return stack; }
            ItemStack remaining = fuel ? insertStacked(furnace.getInventory().subList(FUEL_SLOT, INPUT_A), 0, stack, simulate) : stack;
            if (!remaining.isEmpty() && accepts(remaining)) { remaining = insertInput(remaining, simulate); }
            if (!simulate && remaining.getCount() < stack.getCount()) {
                sync(0);
                furnace.markDirty();
            }
            return remaining;
        }

        private boolean accepts(ItemStack stack) { return ReverberatoryRecipes.accepts(furnace.getMode(), stack, furnace.getInventory().get(INPUT_A), furnace.getInventory().get(INPUT_B)); }

        private ItemStack insertInput(ItemStack stack, boolean simulate) {
            ItemStack remaining = insertStacked(furnace.getInventory().subList(INPUT_A, INPUT_B), 0, stack, simulate);
            return remaining.getCount() == stack.getCount() ? insertStacked(furnace.getInventory().subList(INPUT_B, INPUT_B + 1), 0, stack, simulate) : remaining;
        }
    }
}
