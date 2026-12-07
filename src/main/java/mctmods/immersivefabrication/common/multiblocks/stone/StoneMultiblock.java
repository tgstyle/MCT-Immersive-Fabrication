package mctmods.immersivefabrication.common.multiblocks.stone;

import mctmods.immersivefabrication.ImmersiveFabrication;

import com.immersiveconvergence.api.multiblock.FormationCandidate;
import com.immersiveconvergence.api.multiblock.MachineTemplateMultiblock;
import com.immersiveconvergence.api.multiblock.ShapeData;
import com.immersiveconvergence.api.multiblock.blocks.MultiblockRegistration;
import com.immersiveconvergence.api.multiblock.util.DirectionUtils;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;

public abstract class StoneMultiblock extends MachineTemplateMultiblock {

    protected StoneMultiblock(String name, MultiblockRegistration<?> registration) { super(ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "multiblocks/" + name), () -> ShapeData.get(ImmersiveFabrication.class, ImmersiveFabrication.MODID, name), registration); }

    @Nullable protected BlockPos absolute(BlockPos trigger, Direction side, BlockPos relative) {
        Rotation rotation = DirectionUtils.getRotationBetweenFacings(Direction.NORTH, side.getOpposite());
        if (rotation == null) { return null; }
        return FormationCandidate.atTrigger(trigger, getTriggerOffset(), rotation, Mirror.NONE).toAbsolute(relative);
    }
}
