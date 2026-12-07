package mctmods.immersivefabrication.common.multiblocks.stone;

import mctmods.immersivefabrication.ImmersiveFabrication;

import com.immersiveconvergence.api.multiblock.FormationCandidate;
import com.immersiveconvergence.api.multiblock.MachineTemplateMultiblock;
import com.immersiveconvergence.api.multiblock.ShapeData;
import com.immersiveconvergence.api.multiblock.blocks.MultiblockRegistration;
import com.immersiveconvergence.api.multiblock.util.DirectionUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;

public abstract class StoneMultiblock extends MachineTemplateMultiblock {

    protected StoneMultiblock(String name, String shape, MultiblockRegistration<?> registration) { super(ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "multiblocks/" + name), () -> ShapeData.get(ImmersiveFabrication.class, ImmersiveFabrication.MODID, shape), registration); }

    protected boolean canForm(Level world, FormationCandidate candidate) { return true; }

    @Override public boolean createStructure(Level world, BlockPos pos, Direction side, Player player) {
        Rotation rotation = DirectionUtils.getRotationBetweenFacings(Direction.NORTH, side.getOpposite());
        if (rotation == null) { return false; }
        return canForm(world, FormationCandidate.atTrigger(pos, getTriggerOffset(), rotation, Mirror.NONE)) && super.createStructure(world, pos, side, player);
    }
}
