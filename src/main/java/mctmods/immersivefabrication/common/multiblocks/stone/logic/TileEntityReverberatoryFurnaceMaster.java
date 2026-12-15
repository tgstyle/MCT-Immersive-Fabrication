package mctmods.immersivefabrication.common.multiblocks.stone.logic;

import mctmods.immersivefabrication.common.multiblocks.stone.ReverberatoryMode;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneItemInput;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneItemInputHolder;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblocks;
import mctmods.immersivefabrication.common.recipes.ReverberatoryRecipes;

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
    public static final int DOOR_TICKS = 10;
    public static final float DOOR_ANGLE = -90f;
    public static final int SLOTS = 5;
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
    private boolean doorOpen;
    private boolean streaming;
    private boolean active;
    private long doorTime;
    private int burn;
    private int burnMax;
    private int progress;
    private int pending;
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
        ReverberatoryRecipes.Match match = ReverberatoryRecipes.find(mode, inventory.get(INPUT_A), inventory.get(INPUT_B));
        streaming = match != null;
        boolean changed = false;
        boolean outputs = false;
        boolean blocked = false;
        if (!blockMode && pending > 0) {
            outputs = flushPending();
            blocked = pending > 0;
        }
        active = false;
        if (match == null) { progress = 0; }
        else if (!blocked && canOutput(match)) {
            if (burn == 0 && isFuel(inventory.get(FUEL_SLOT))) {
                burn = StoneMultiblocks.burnTime(inventory.get(FUEL_SLOT));
                burnMax = burn;
                ICUtils.consumeOne(inventory, FUEL_SLOT);
                changed = true;
            }
            if (burn > 0) {
                active = true;
                burn--;
                progress++;
                if (progress >= CYCLE_TICKS) {
                    complete(match);
                    outputs = true;
                }
            }
        }
        if (active != wasActive || streaming != wasStreaming || outputs) { sync(); }
        if (changed || outputs || active) { world.getChunk(getPos()).markDirty(); }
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
        ItemStack slag = match.recipe.getSlag();
        if (!slag.isEmpty() && room(inventory.get(SLAG_SLOT), slag) < slag.getCount()) { return false; }
        ItemStack ingot = match.recipe.getIngot();
        ItemStack block = blockMode ? ReverberatoryRecipes.blockOf(ingot) : ItemStack.EMPTY;
        if (block.isEmpty()) { return room(inventory.get(PRODUCT_SLOT), ingot) >= ingot.getCount(); }
        if (pending > 0 && !ItemHandlerHelper.canItemStacksStack(pendingOut, ingot)) { return false; }
        return pending + ingot.getCount() < BLOCK_INGOTS || room(inventory.get(PRODUCT_SLOT), block) >= block.getCount();
    }

    private void complete(ReverberatoryRecipes.Match match) {
        ICUtils.consumeOne(inventory, INPUT_A + match.first);
        if (match.second >= 0) { ICUtils.consumeOne(inventory, INPUT_A + match.second); }
        ItemStack slag = match.recipe.getSlag();
        if (!slag.isEmpty()) { add(SLAG_SLOT, slag); }
        ItemStack ingot = match.recipe.getIngot();
        ItemStack block = blockMode ? ReverberatoryRecipes.blockOf(ingot) : ItemStack.EMPTY;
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

    public static boolean isFuel(ItemStack stack) {
        if (!StoneMultiblocks.isFuel(stack)) { return false; }
        if (stack.getItem() == Items.COAL) { return true; }
        for (String ore : FUEL_ORES) { if (BlockMatcher.hasOreName(stack, ore)) { return true; } }
        return false;
    }

    @Override public void receiveMessageFromClient(NBTTagCompound message) {
        if (!message.hasKey("button")) { return; }
        int button = message.getInteger("button");
        if (button == 0) { mode = mode.next(); }
        else if (button == 1) { blockMode = !blockMode; }
        else { return; }
        sync();
    }

    @Override public void receiveMessageFromServer(NBTTagCompound message) {}

    @Override public void writeCustomNBT(@Nonnull NBTTagCompound nbt, boolean descPacket) {
        super.writeCustomNBT(nbt, descPacket);
        nbt.setTag("inventory", ICUtils.writeInventory(inventory));
        nbt.setInteger("burnRemaining", burn);
        nbt.setInteger("totalBurnTime", burnMax);
        nbt.setInteger("progress", progress);
        nbt.setInteger("mode", mode.ordinal());
        nbt.setBoolean("blockMode", blockMode);
        nbt.setInteger("pending", pending);
        if (pending > 0) { nbt.setTag("pendingOut", pendingOut.writeToNBT(new NBTTagCompound())); }
        nbt.setBoolean("doorOpen", doorOpen);
        nbt.setLong("doorTime", doorTime);
        nbt.setBoolean("streaming", streaming);
        nbt.setBoolean("active", active);
    }

    @Override public void readCustomNBT(@Nonnull NBTTagCompound nbt, boolean descPacket) {
        super.readCustomNBT(nbt, descPacket);
        inventory = ICUtils.readInventory(nbt.getTagList("inventory", 10), SLOTS);
        burn = nbt.getInteger("burnRemaining");
        burnMax = nbt.getInteger("totalBurnTime");
        progress = nbt.getInteger("progress");
        mode = nbt.hasKey("mode") ? ReverberatoryMode.fromOrdinal(nbt.getInteger("mode")) : ReverberatoryMode.AUTOMATIC;
        blockMode = nbt.getBoolean("blockMode");
        pending = Math.max(0, Math.min(BLOCK_INGOTS - 1, nbt.getInteger("pending")));
        pendingOut = pending > 0 ? new ItemStack(nbt.getCompoundTag("pendingOut")) : ItemStack.EMPTY;
        doorOpen = nbt.getBoolean("doorOpen");
        doorTime = nbt.getLong("doorTime");
        streaming = nbt.getBoolean("streaming");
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

    public int getProgress() { return progress; }

    public int getBurn() { return burn; }

    public int getBurnMax() { return burnMax; }

    public boolean isStreaming() { return streaming; }

    public boolean isDoorOpen() { return doorOpen; }

    public long getDoorTime() { return doorTime; }

    public int getPending() { return pending; }

    public void setDoor(boolean open, long time) {
        doorOpen = open;
        doorTime = time;
    }

    public void sync() {
        markContainingBlockForUpdate(null);
        world.getChunk(getPos()).markDirty();
    }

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
