package mctmods.immersivefabrication.common.multiblocks.stone.cokeoven;

import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblock;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblockType;
import mctmods.immersivefabrication.common.multiblocks.stone.cokeoven.logic.TileEntityCokeOvenSlave;

import com.immersiveconvergence.api.multiblock.TemplateMultiblock;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class CokeOvenMultiblock extends StoneMultiblock<TileEntityCokeOvenSlave> {
    public static final CokeOvenMultiblock instance = new CokeOvenMultiblock();

    public CokeOvenMultiblock() { super("IFab:CokeOven", "coke_oven", StoneMultiblockType.COKE_OVEN, StoneMultiblockType.COKE_OVEN_SLAVE, 0.5, 1.5, 1.5, 4); }

    @Override protected boolean isValid(World world, BlockPos pos, EnumFacing side, BlockPos trigger, boolean mirror) {
        if (!super.isValid(world, pos, side, trigger, mirror)) { return false; }
        BlockPos chamber = TemplateMultiblock.localToWorld(originFor(pos, side, trigger, mirror), localX(1, mirror), 1, 1, side);
        return world.isAirBlock(chamber);
    }
}
