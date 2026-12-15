package mctmods.immersivefabrication.common.multiblocks.stone.logic;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneItemInput;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneItemInputHolder;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblock;

import com.immersiveconvergence.api.crafting.ICMultiblockRecipe;
import com.immersiveconvergence.api.multiblock.GenericShape;
import com.immersiveconvergence.api.multiblock.ICBlockInterfaces.IGuiTile;
import com.immersiveconvergence.api.multiblock.ShapeData;
import com.immersiveconvergence.api.multiblock.TileEntityTemplateMultiblock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public abstract class StoneSlaveBase<T extends StoneSlaveBase<T, M>, M extends T> extends TileEntityTemplateMultiblock<T, ICMultiblockRecipe, M> implements IGuiTile {
    protected static final IFluidTank[] NO_TANKS = new IFluidTank[0];
    private static final int[] NO_OUTPUT_TANKS = new int[0];

    protected StoneSlaveBase(StoneMultiblock<?> multiblock) { super(multiblock, 0, false); }

    protected abstract Class<M> masterType();

    protected abstract String shapeName();

    protected abstract int guiId();

    protected abstract boolean guiCell();

    protected abstract boolean useDoor(EntityPlayer player, EnumHand hand, ItemStack heldItem, EnumFacing side);

    protected static boolean heldRefused(StoneItemInput input, EntityPlayer player, ItemStack held) {
        ItemStack remaining = input.insertItem(0, held, false);
        int accepted = held.getCount() - remaining.getCount();
        if (accepted > 0 && !player.capabilities.isCreativeMode) { held.shrink(accepted); }
        return accepted <= 0;
    }

    protected static void giveBack(EntityPlayer player, EnumHand hand, ItemStack stack) { ItemHandlerHelper.giveItemToPlayer(player, stack, hand == EnumHand.MAIN_HAND ? player.inventory.currentItem : -1); }

    public void TankContentsChanged() {
        if (world == null || world.isRemote) { return; }
        world.getChunk(getPos()).markDirty();
        requestClientSync();
    }

    @Override public boolean interact(@Nonnull EnumFacing side, @Nonnull EntityPlayer player, @Nonnull EnumHand hand, @Nonnull ItemStack heldItem, float hitX, float hitY, float hitZ) {
        if (formed && master() != null && useDoor(player, hand, heldItem, side)) { return true; }
        return super.interact(side, player, hand, heldItem, hitX, hitY, hitZ);
    }

    public void sync() {
        doGraphicalUpdates(0);
        requestClientSync();
    }

    @Override public boolean isDummy() { return true; }

    @Override public int getGuiID() { return guiId(); }

    @Override public boolean canOpenGui() { return formed && guiCell(); }

    @Override @Nullable public TileEntity getGuiMaster() { return master(); }

    @Override public M master() { return resolveMaster(masterType()); }

    @Override protected GenericShape getShapeGetter() { return ShapeData.get(ImmersiveFabrication.MODID, shapeName()); }

    @Override protected boolean useMirroredShape() { return false; }

    @Override public NonNullList<ItemStack> getInventory() { return NonNullList.create(); }

    @Override public boolean isStackValid(int slot, ItemStack stack) { return false; }

    @Override public int getSlotLimit(int slot) { return 64; }

    @Override @Nonnull public IFluidTank[] getInternalTanks() { return NO_TANKS; }

    @Override protected @Nonnull ICMultiblockRecipe readRecipeFromNBT(@Nonnull NBTTagCompound tag) { return new StoneMultiblockRecipe(); }

    @Override @Nonnull public int[] getOutputTanks() { return NO_OUTPUT_TANKS; }

    @Override public boolean additionalCanProcessCheck(@Nonnull MultiblockProcess<ICMultiblockRecipe> process) { return true; }

    @Override public int getMaxProcessPerTick() { return 1; }

    @Override public int getProcessQueueMaxLength() { return 1; }

    @Override protected @Nonnull IFluidTank[] getAccessibleFluidTanks(@Nullable EnumFacing side, BlockPos position) {
        M m = master();
        return m != null && m != this ? m.getAccessibleFluidTanks(side, position) : NO_TANKS;
    }

    @Override protected boolean canFillTankFrom(int iTank, @Nonnull EnumFacing side, @Nonnull FluidStack resource, BlockPos position) {
        M m = master();
        return m != null && m != this && m.canFillTankFrom(iTank, side, resource, position);
    }

    @Override protected boolean canDrainTankFrom(int iTank, @Nonnull EnumFacing side, BlockPos position) {
        M m = master();
        return m != null && m != this && m.canDrainTankFrom(iTank, side, position);
    }

    @Override public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing facing) {
        M m = master();
        if (m != null && facing != null && capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) { return m.isPoI("item_input0", facing, posInMultiblock()); }
        return super.hasCapability(capability, facing);
    }

    @SuppressWarnings("unchecked") @Override @Nullable public <C> C getCapability(@Nonnull Capability<C> capability, @Nullable EnumFacing facing) {
        M m = master();
        if (m instanceof StoneItemInputHolder && facing != null && capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY && m.isPoI("item_input0", facing, posInMultiblock())) { return (C)((StoneItemInputHolder)m).getInput(); }
        return super.getCapability(capability, facing);
    }

    private static final class StoneMultiblockRecipe implements ICMultiblockRecipe {
        @Override public List<FluidStack> getFluidInputs() { return Collections.emptyList(); }

        @Override public NonNullList<ItemStack> getItemOutputs() { return NonNullList.create(); }

        @Override public List<FluidStack> getFluidOutputs() { return Collections.emptyList(); }

        @Override public NonNullList<ItemStack> getActualItemOutputs(TileEntity te) { return NonNullList.create(); }

        @Override public List<FluidStack> getActualFluidOutputs(TileEntity te) { return Collections.emptyList(); }

        @Override public int getTotalProcessTime() { return 0; }

        @Override public int getTotalProcessEnergy() { return 0; }

        @Override public int getMultipleProcessTicks() { return 1; }

        @Override public NBTTagCompound writeToNBT(NBTTagCompound nbt) { return nbt; }
    }
}
