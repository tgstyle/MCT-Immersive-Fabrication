package mctmods.immersivefabrication.common.multiblocks.stone;

import mctmods.immersivefabrication.common.multiblocks.IFabMultiblock;
import mctmods.immersivefabrication.common.multiblocks.stone.types.StoneMultiblockType;
import mctmods.immersivefabrication.common.tileentities.TileEntityCokeOvenSlave;
import mctmods.immersivefabrication.core.registration.IFabBlocks;

import com.immersiveconvergence.api.multiblock.TemplateMultiblock;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class CokeOven extends IFabMultiblock<TileEntityCokeOvenSlave> {
    public static final CokeOven instance = new CokeOven();

    public CokeOven() { super("IFab:CokeOven", "coke_oven", IFabBlocks.stoneMultiblock, StoneMultiblockType.COKE_OVEN, StoneMultiblockType.COKE_OVEN_SLAVE, 0.5, 1.5, 1.5, 4); }

    @Override protected boolean isValid(World world, BlockPos pos, EnumFacing side, BlockPos trigger, boolean mirror) {
        if (!super.isValid(world, pos, side, trigger, mirror)) { return false; }
        BlockPos chamber = TemplateMultiblock.localToWorld(originFor(pos, side, trigger, mirror), localX(1, mirror), 1, 1, side);
        return world.isAirBlock(chamber);
    }
}
