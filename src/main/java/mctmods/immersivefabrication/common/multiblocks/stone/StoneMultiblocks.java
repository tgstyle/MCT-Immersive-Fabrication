package mctmods.immersivefabrication.common.multiblocks.stone;

import com.immersiveconvergence.ImmersiveConvergence;
import com.immersiveconvergence.api.multiblock.ICMultiblock;
import com.immersiveconvergence.api.multiblock.MultiblockRegistry;
import com.immersiveconvergence.api.multiblock.TileEntityTemplateMultiblock;
import com.immersiveconvergence.api.network.ITileSyncReceiver;
import com.immersiveconvergence.api.network.TileSyncMessage;
import com.immersiveconvergence.api.util.ICFluidTank;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;

import java.util.Arrays;
import java.util.Collection;

public final class StoneMultiblocks {
    private static final Collection<String> NAMES = Arrays.asList("IFab:CokeOven", "IFab:TarStill");

    private StoneMultiblocks() {}

    public static boolean form(World world, BlockPos pos, EnumFacing side, EntityPlayer player, ItemStack held) { return MultiblockRegistry.formFirstMatching(world, pos, side, player, held, NAMES::contains); }

    public static boolean isTrigger(World world, BlockPos pos) {
        for (ICMultiblock multiblock : MultiblockRegistry.getMultiblocks()) {
            if (multiblock instanceof StoneMultiblock && multiblock.isBlockTrigger(world.getBlockState(pos))) { return true; }
        }
        return false;
    }

    public static float yRotation(EnumFacing facing) {
        switch (facing) {
            case SOUTH: return 180.0F;
            case WEST: return 90.0F;
            case EAST: return -90.0F;
            default: return 0.0F;
        }
    }

    public static void pushFluid(TileEntityTemplateMultiblock<?, ?, ?> master, String poi, ICFluidTank tank) {
        if (tank.getFluidAmount() <= 0) { return; }
        IFluidHandler handler = FluidUtil.getFluidHandler(master.getWorld(), master.poiFrontPos(poi), master.poi(poi).facing.getOpposite());
        if (handler == null) { return; }
        FluidStack offer = tank.drain(tank.getFluidAmount(), false);
        if (offer == null) { return; }
        int accepted = handler.fill(offer, false);
        if (accepted <= 0) { return; }
        FluidStack taken = tank.drain(accepted, true);
        if (taken != null) { handler.fill(taken, true); }
    }

    public static int burnTime(ItemStack stack) { return Math.max(TileEntityFurnace.getItemBurnTime(stack), 0); }

    public static boolean isFuel(ItemStack stack) { return !stack.isEmpty() && burnTime(stack) > 0; }

    public static void consumeOne(NonNullList<ItemStack> slots, int slot) {
        ItemStack stack = slots.get(slot);
        ItemStack container = stack.getItem().hasContainerItem(stack) ? stack.getItem().getContainerItem(stack) : ItemStack.EMPTY;
        stack.shrink(1);
        if (stack.isEmpty()) { slots.set(slot, container); }
    }

    public static <T extends TileEntity & ITileSyncReceiver> void notifyNearby(T tile, NBTTagCompound tag) {
        BlockPos center = tile.getPos();
        ImmersiveConvergence.packetHandler.sendToAllTracking(new TileSyncMessage(tile, tag), new NetworkRegistry.TargetPoint(tile.getWorld().provider.getDimension(), center.getX(), center.getY(), center.getZ(), 0));
    }

    public static <T extends TileEntityTemplateMultiblock<?, ?, ?> & ITileSyncReceiver> void saveAndSync(T tile, NBTTagCompound packet) {
        tile.getWorld().getChunk(tile.getPos()).markDirty();
        tile.markContainingBlockForUpdate(null);
        if (packet != null) { notifyNearby(tile, packet); }
    }

    public static void dropAll(World world, BlockPos pos, Iterable<ItemStack> stacks) {
        for (ItemStack stack : stacks) {
            if (stack == null || stack.isEmpty()) { continue; }
            world.spawnEntity(new EntityItem(world, pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, stack.copy()));
        }
    }
}
