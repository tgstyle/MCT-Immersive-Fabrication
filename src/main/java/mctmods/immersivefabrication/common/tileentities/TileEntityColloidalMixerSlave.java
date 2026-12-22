package mctmods.immersivefabrication.common.tileentities;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.gui.IFabGuiIds;
import mctmods.immersivefabrication.common.multiblocks.metal.ColloidalMixer;

import com.immersiveconvergence.api.crafting.ICMultiblockRecipe;
import com.immersiveconvergence.api.multiblock.GenericShape;
import com.immersiveconvergence.api.multiblock.ICBlockInterfaces.IBlockBounds;
import com.immersiveconvergence.api.multiblock.ICBlockInterfaces.ICollisionBounds;
import com.immersiveconvergence.api.multiblock.ICBlockInterfaces.IGuiTile;
import com.immersiveconvergence.api.multiblock.ICBlockInterfaces.ISelectionBounds;
import com.immersiveconvergence.api.multiblock.ICTickingRegistry;
import com.immersiveconvergence.api.multiblock.ShapeData;
import com.immersiveconvergence.api.multiblock.TileEntityTemplateMultiblock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;
import net.minecraftforge.items.CapabilityItemHandler;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class TileEntityColloidalMixerSlave extends TileEntityTemplateMultiblock<TileEntityColloidalMixerSlave, ICMultiblockRecipe, TileEntityColloidalMixerMaster> implements IBlockBounds, ICollisionBounds, ISelectionBounds, IGuiTile {
    public static final int ENERGY_CAPACITY = 16000;
    protected static final IFluidTank[] NO_TANKS = new IFluidTank[0];
    private static final int[] NO_OUTPUT_TANKS = new int[0];

    public TileEntityColloidalMixerSlave() { super(ColloidalMixer.instance, ENERGY_CAPACITY, true); }

    @Override public void update() {
        if (!formed) { return; }
        if (isDummy()) { ICTickingRegistry.removeFromTicking(this); }
        super.update();
    }

    @Override public boolean isDummy() { return true; }

    @Override public TileEntityColloidalMixerMaster master() { return resolveMaster(TileEntityColloidalMixerMaster.class); }

    @Override public int getGuiID() { return IFabGuiIds.COLLOIDAL_MIXER; }

    @Override public boolean canOpenGui() { return formed; }

    @Override @Nullable public TileEntity getGuiMaster() { return master(); }

    @Override protected GenericShape getShapeGetter() { return ShapeData.get(ImmersiveFabrication.MODID, "colloidal_mixer"); }

    @Override protected boolean useMirroredShape() { return false; }

    @Override public NonNullList<ItemStack> getInventory() { return NonNullList.create(); }

    @Override public boolean isStackValid(int slot, ItemStack stack) { return false; }

    @Override public int getSlotLimit(int slot) { return 0; }

    @Override @Nonnull public IFluidTank[] getInternalTanks() { return NO_TANKS; }

    @Override @Nullable protected ICMultiblockRecipe readRecipeFromNBT(@Nonnull NBTTagCompound tag) { return null; }

    @Override @Nonnull public int[] getOutputTanks() { return NO_OUTPUT_TANKS; }

    @Override protected @Nonnull IFluidTank[] getAccessibleFluidTanks(@Nullable EnumFacing side, BlockPos position) {
        TileEntityColloidalMixerMaster m = master();
        return m != null && m != this ? m.getAccessibleFluidTanks(side, position) : NO_TANKS;
    }

    @Override protected boolean canFillTankFrom(int iTank, @Nonnull EnumFacing side, @Nonnull FluidStack resource, BlockPos position) {
        TileEntityColloidalMixerMaster m = master();
        return m != null && m != this && m.canFillTankFrom(iTank, side, resource, position);
    }

    @Override protected boolean canDrainTankFrom(int iTank, @Nonnull EnumFacing side, BlockPos position) {
        TileEntityColloidalMixerMaster m = master();
        return m != null && m != this && m.canDrainTankFrom(iTank, side, position);
    }

    @Override public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing facing) {
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY && itemPort(facing) != null) { return true; }
        return super.hasCapability(capability, facing);
    }

    @SuppressWarnings("unchecked") @Override @Nullable public <C> C getCapability(@Nonnull Capability<C> capability, @Nullable EnumFacing facing) {
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) {
            TileEntityColloidalMixerMaster port = itemPort(facing);
            if (port != null) { return (C)port.getItemInput(); }
        }
        return super.getCapability(capability, facing);
    }

    @Nullable private TileEntityColloidalMixerMaster itemPort(@Nullable EnumFacing side) {
        TileEntityColloidalMixerMaster m = formed && side != null ? master() : null;
        return m != null && m.isPoI("item_input0", side, posInMultiblock()) ? m : null;
    }
}
