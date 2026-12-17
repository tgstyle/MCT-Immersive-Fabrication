package mctmods.immersivefabrication.common.multiblocks.stone;

import mctmods.immersivefabrication.core.registration.IFabMultiblocks;

import com.immersiveconvergence.api.multiblock.FormationCandidate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class CokeOven extends StoneMultiblock {
    public static final CokeOven INSTANCE = new CokeOven();
    private static final BlockPos CHAMBER = new BlockPos(1, 1, 1);

    public CokeOven() { super("coke_oven", "coke_oven", IFabMultiblocks.COKE_OVEN); }

    @Override protected boolean canForm(Level world, FormationCandidate candidate) { return world.getBlockState(candidate.toAbsolute(CHAMBER)).isAir(); }
}
