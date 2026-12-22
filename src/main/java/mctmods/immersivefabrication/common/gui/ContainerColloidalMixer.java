package mctmods.immersivefabrication.common.gui;

import mctmods.immersivefabrication.common.tileentities.TileEntityColloidalMixerMaster;

import com.immersiveconvergence.api.gui.ICContainerBase;
import com.immersiveconvergence.api.gui.ICContainerSlots;
import com.immersiveconvergence.api.gui.ICSlot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import javax.annotation.Nonnull;

public class ContainerColloidalMixer extends ICContainerBase<TileEntityColloidalMixerMaster> {
    private static final int ENERGY_PROPERTY = 0;
    private static final int INGREDIENT_X = 53;
    private static final int INGREDIENT_Y = 15;
    private static final int INGREDIENT_COLUMNS = 4;
    private static final int INGREDIENT_PITCH_X = 18;
    private static final int INGREDIENT_PITCH_Y = 23;
    private static final int PLAYER_Y = 140;
    private int sentEnergy;
    private boolean spreadOpen;

    public ContainerColloidalMixer(InventoryPlayer inventoryPlayer, TileEntityColloidalMixerMaster tile) {
        super(inventoryPlayer, tile);
        slotCount = TileEntityColloidalMixerMaster.INGREDIENT_SLOTS;
        for (int i = 0; i < TileEntityColloidalMixerMaster.INGREDIENT_SLOTS; i++) { addSlotToContainer(new MixerSlot(i, INGREDIENT_X + i % INGREDIENT_COLUMNS * INGREDIENT_PITCH_X, INGREDIENT_Y + i / INGREDIENT_COLUMNS * INGREDIENT_PITCH_Y)); }
        for (Slot slot : ICContainerSlots.playerInventorySlots(inventoryPlayer, PLAYER_Y)) { addSlotToContainer(slot); }
    }

    public boolean isSpreadOpen() { return spreadOpen; }

    public void setSpreadOpen(boolean open) { spreadOpen = open; }

    @Override @Nonnull public ItemStack transferStackInSlot(@Nonnull EntityPlayer player, int index) {
        if (index < slotCount) { return super.transferStackInSlot(player, index); }
        Slot source = inventorySlots.get(index);
        if (!source.getHasStack()) { return ItemStack.EMPTY; }
        ItemStack stack = source.getStack();
        ItemStack before = stack.copy();
        boolean moved = false;
        for (int i = 0; i < slotCount && !stack.isEmpty(); i++) {
            if (inventorySlots.get(i).isItemValid(stack)) { moved |= mergeItemStack(stack, i, i + 1, false); }
        }
        if (!moved) { return ItemStack.EMPTY; }
        if (stack.isEmpty()) { source.putStack(ItemStack.EMPTY); }
        else { source.onSlotChanged(); }
        return before;
    }

    @Override public boolean canDragIntoSlot(@Nonnull Slot slot) { return !(slot instanceof MixerSlot); }

    @Override public void addListener(@Nonnull IContainerListener listener) {
        super.addListener(listener);
        listener.sendWindowProperty(this, ENERGY_PROPERTY, tile.energyStorage.getEnergyStored());
    }

    @Override public void detectAndSendChanges() {
        super.detectAndSendChanges();
        int energy = tile.energyStorage.getEnergyStored();
        if (energy == sentEnergy) { return; }
        sentEnergy = energy;
        for (IContainerListener listener : listeners) { listener.sendWindowProperty(this, ENERGY_PROPERTY, energy); }
    }

    @SideOnly(Side.CLIENT) @Override public void updateProgressBar(int id, int data) {
        if (id == ENERGY_PROPERTY) { tile.energyStorage.modifyEnergyStored(data - tile.energyStorage.getEnergyStored()); }
    }

    private class MixerSlot extends ICSlot {
        MixerSlot(int id, int x, int y) { super(ContainerColloidalMixer.this, inv, id, x, y); }

        @Override public boolean isItemValid(@Nonnull ItemStack stack) { return tile.isStackValid(getSlotIndex(), stack); }

        @Override public int getSlotStackLimit() { return tile.getSlotLimit(getSlotIndex()); }

        @SideOnly(Side.CLIENT) @Override public boolean isEnabled() { return !spreadOpen; }
    }
}
