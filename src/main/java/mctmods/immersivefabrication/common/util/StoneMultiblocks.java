package mctmods.immersivefabrication.common.util;

import mctmods.immersivefabrication.common.multiblocks.IFabMultiblock;

import com.immersiveconvergence.api.multiblock.ICMultiblock;
import com.immersiveconvergence.api.multiblock.MultiblockRegistry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Arrays;
import java.util.Collection;

public final class StoneMultiblocks {
    private static final Collection<String> NAMES = Arrays.asList("IFab:CokeOven", "IFab:TarStill", "IFab:ReverberatoryFurnace", "IFab:ColloidalMixer");

    private StoneMultiblocks() {}

    public static boolean form(World world, BlockPos pos, EnumFacing side, EntityPlayer player, ItemStack held) { return MultiblockRegistry.formFirstMatching(world, pos, side, player, held, NAMES::contains); }

    public static boolean isTrigger(World world, BlockPos pos) {
        for (ICMultiblock multiblock : MultiblockRegistry.getMultiblocks()) {
            if (multiblock instanceof IFabMultiblock && multiblock.isBlockTrigger(world.getBlockState(pos))) { return true; }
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

    public static int burnTime(ItemStack stack) { return Math.max(TileEntityFurnace.getItemBurnTime(stack), 0); }

    public static boolean isFuel(ItemStack stack) { return !stack.isEmpty() && burnTime(stack) > 0; }
}
