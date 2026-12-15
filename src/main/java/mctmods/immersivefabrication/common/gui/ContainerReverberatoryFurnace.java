package mctmods.immersivefabrication.common.gui;

import mctmods.immersivefabrication.common.multiblocks.stone.logic.TileEntityReverberatoryFurnaceMaster;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.TileEntityReverberatoryFurnaceSlave;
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
        addSlotToContainer(new FuelSlot(TileEntityReverberatoryFurnaceMaster.FUEL_SLOT, 44, 53));
        addSlotToContainer(new InputSlot(TileEntityReverberatoryFurnaceMaster.INPUT_A, 30, 17));
        addSlotToContainer(new InputSlot(TileEntityReverberatoryFurnaceMaster.INPUT_B, 58, 17));
        addSlotToContainer(new ICSlot.Output(this, inv, TileEntityReverberatoryFurnaceSlave.SLAG_SLOT, 114, 53));
        addSlotToContainer(new ICSlot.Output(this, inv, TileEntityReverberatoryFurnaceSlave.PRODUCT_SLOT, 100, 17));
        addSlotToContainer(new ICSlot.Output(this, inv, TileEntityReverberatoryFurnaceSlave.LEFTOVER_SLOT, 128, 17));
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
