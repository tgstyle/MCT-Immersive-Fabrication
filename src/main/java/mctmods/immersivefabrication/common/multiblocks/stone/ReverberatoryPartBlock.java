package mctmods.immersivefabrication.common.multiblocks.stone;

import mctmods.immersivefabrication.common.multiblocks.stone.logic.ReverberatoryLogic;

import com.immersiveconvergence.api.block.ModProperties;
import com.immersiveconvergence.api.multiblock.MultiblockPartBlockNonMirror;
import com.immersiveconvergence.api.multiblock.blocks.MultiblockRegistration;
import javax.annotation.Nonnull;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ReverberatoryPartBlock extends MultiblockPartBlockNonMirror<ReverberatoryLogic.State> {
    public ReverberatoryPartBlock(BlockBehaviour.Properties properties, MultiblockRegistration<ReverberatoryLogic.State> registration) {
        super(properties, registration);
        registerDefaultState(defaultBlockState().setValue(ModProperties.ACTIVE, false));
    }

    @Override protected void createBlockStateDefinition(@Nonnull StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ModProperties.ACTIVE);
    }

    @Nonnull @Override public VoxelShape getShape(@Nonnull BlockState state, @Nonnull BlockGetter level, @Nonnull BlockPos pos, @Nonnull CollisionContext context) { return ReverberatoryLogic.selection(level.getBlockEntity(pos), super.getShape(state, level, pos, context)); }
}
