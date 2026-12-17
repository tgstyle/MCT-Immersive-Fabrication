package mctmods.immersivefabrication.common.multiblocks.stone;

import mctmods.immersivefabrication.core.registration.IFabMultiblocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class CokeOven extends StoneMultiblock {
    public static final CokeOven INSTANCE = new CokeOven();
    private static final BlockPos CHAMBER = new BlockPos(1, 1, 1);

    public CokeOven() { super("coke_oven", IFabMultiblocks.COKE_OVEN); }

    @Override public boolean createStructure(Level world, BlockPos pos, Direction side, Player player) {
        BlockPos chamber = absolute(pos, side, CHAMBER);
        return chamber != null && world.isEmptyBlock(chamber) && super.createStructure(world, pos, side, player);
    }
}
