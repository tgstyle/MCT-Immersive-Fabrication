package mctmods.immersivefabrication.common.gui;

import mctmods.immersivefabrication.common.multiblocks.stone.logic.TileEntityReverberatoryFurnaceMaster;
import mctmods.immersivefabrication.common.recipes.ReverberatoryRecipes;

import com.immersiveconvergence.api.gui.ICContainerBase;
import com.immersiveconvergence.api.gui.ICContainerSlots;
import com.immersiveconvergence.api.gui.ICSlot;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import javax.annotation.Nonnull;

public class ContainerReverberatoryFurnace extends ICContainerBase<TileEntityReverberatoryFurnaceMaster> {

    public ContainerReverberatoryFurnace(InventoryPlayer inventoryPlayer, TileEntityReverberatoryFurnaceMaster tile) {
        super(inventoryPlayer, tile);
        slotCount = TileEntityReverberatoryFurnaceMaster.SLOTS;
        addSlotToContainer(new FuelSlot(TileEntityReverberatoryFurnaceMaster.FUEL_SLOT, 52, 53));
        addSlotToContainer(new InputSlot(TileEntityReverberatoryFurnaceMaster.INPUT_A, 38, 17));
        addSlotToContainer(new InputSlot(TileEntityReverberatoryFurnaceMaster.INPUT_B, 66, 17));
        addSlotToContainer(new ICSlot.Output(this, inv, 3, 120, 57));
        addSlotToContainer(new ICSlot.Output(this, inv, 4, 120, 35));
        for (Slot slot : ICContainerSlots.playerInventorySlots(inventoryPlayer, 84)) { addSlotToContainer(slot); }
    }

    private class FuelSlot extends ICSlot {
        FuelSlot(int id, int x, int y) { super(ContainerReverberatoryFurnace.this, inv, id, x, y); }

        @Override public boolean isItemValid(@Nonnull ItemStack stack) { return TileEntityReverberatoryFurnaceMaster.isFuel(stack); }
    }

    private class InputSlot extends ICSlot {
        InputSlot(int id, int x, int y) { super(ContainerReverberatoryFurnace.this, inv, id, x, y); }

        @Override public boolean isItemValid(@Nonnull ItemStack stack) { return ReverberatoryRecipes.isInput(stack); }
    }
}
