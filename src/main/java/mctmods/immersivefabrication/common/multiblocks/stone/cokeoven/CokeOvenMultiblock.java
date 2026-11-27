package mctmods.immersivefabrication.common.multiblocks.stone.cokeoven;

import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblock;
import mctmods.immersivefabrication.core.registration.IFabMultiblocks;

import com.immersiveconvergence.api.multiblock.FormationCandidate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class CokeOvenMultiblock extends StoneMultiblock {
    public static final CokeOvenMultiblock INSTANCE = new CokeOvenMultiblock();
    private static final BlockPos CHAMBER = new BlockPos(1, 1, 1);

    public CokeOvenMultiblock() { super("coke_oven", "coke_oven", IFabMultiblocks.COKE_OVEN); }

    @Override protected boolean canForm(Level world, FormationCandidate candidate) { return world.getBlockState(candidate.toAbsolute(CHAMBER)).isAir(); }
}
