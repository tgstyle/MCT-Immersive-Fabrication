package mctmods.immersivefabrication.common.multiblocks.stone.cokeoven;

import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblock;
import mctmods.immersivefabrication.core.registration.IFabMultiblocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class CokeOvenMultiblock extends StoneMultiblock {
    public static final CokeOvenMultiblock INSTANCE = new CokeOvenMultiblock();
    private static final BlockPos CHAMBER = new BlockPos(1, 1, 1);

    public CokeOvenMultiblock() { super("coke_oven", IFabMultiblocks.COKE_OVEN); }

    @Override public boolean createStructure(Level world, BlockPos pos, Direction side, Player player) {
        BlockPos chamber = absolute(pos, side, CHAMBER);
        return chamber != null && world.isEmptyBlock(chamber) && super.createStructure(world, pos, side, player);
    }
}
