package mctmods.immersivefabrication.common.multiblocks.stone.cokeoven;

import mctmods.immersivefabrication.common.multiblocks.stone.cokeoven.logic.CokeOvenLogic;

import com.immersiveconvergence.api.multiblock.MultiblockPartBlockNonMirror;
import com.immersiveconvergence.api.multiblock.blocks.MultiblockRegistration;
import net.minecraft.core.BlockPos;
import javax.annotation.Nonnull;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CokeOvenPartBlock extends MultiblockPartBlockNonMirror<CokeOvenLogic.State> {
    public CokeOvenPartBlock(BlockBehaviour.Properties properties, MultiblockRegistration<CokeOvenLogic.State> registration) { super(properties, registration); }

    @Nonnull @Override public VoxelShape getShape(@Nonnull BlockState state, @Nonnull BlockGetter level, @Nonnull BlockPos pos, @Nonnull CollisionContext context) { return CokeOvenDoor.selection(level.getBlockEntity(pos), super.getShape(state, level, pos, context)); }
}
