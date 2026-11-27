package mctmods.immersivefabrication.common.gui;

import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblocks;
import mctmods.immersivefabrication.common.multiblocks.stone.tarstill.TarStillRules;
import mctmods.immersivefabrication.common.multiblocks.stone.tarstill.logic.TileEntityTarStillMaster;

import com.immersiveconvergence.api.gui.ICContainerBase;
import com.immersiveconvergence.api.gui.ICSlot;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import javax.annotation.Nonnull;

public class ContainerTarStill extends ICContainerBase<TileEntityTarStillMaster> {

    public ContainerTarStill(InventoryPlayer inventoryPlayer, TileEntityTarStillMaster tile) {
        super(inventoryPlayer, tile);
        slotCount = TarStillRules.SLOTS;
        addSlotToContainer(new FuelSlot(TarStillRules.FUEL_SLOT, 39, 41));
        addSlotToContainer(new ICSlot.FluidContainer(this, inv, TarStillRules.BUCKET_IN, 151, 17, ICSlot.FluidContainer.ANY));
        addSlotToContainer(new ICSlot.Output(this, inv, TarStillRules.BUCKET_OUT, 151, 50));
        for (Slot slot : PlayerSlots.playerInventorySlots(inventoryPlayer, 84)) { addSlotToContainer(slot); }
    }

    private class FuelSlot extends ICSlot {
        FuelSlot(int id, int x, int y) { super(ContainerTarStill.this, inv, id, x, y); }

        @Override public boolean isItemValid(@Nonnull ItemStack stack) { return StoneMultiblocks.isFuel(stack); }
    }
}
