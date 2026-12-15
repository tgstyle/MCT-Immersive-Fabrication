package mctmods.immersivefabrication.common.multiblocks.stone;

import com.immersiveconvergence.api.block.ModProperties;
import com.immersiveconvergence.api.multiblock.MultiblockPartBlockNonMirror;
import com.immersiveconvergence.api.multiblock.blocks.MultiblockRegistration;
import com.immersiveconvergence.api.multiblock.blocks.env.IMultiblockContext;
import com.immersiveconvergence.api.multiblock.blocks.logic.IMultiblockState;
import javax.annotation.Nonnull;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.function.BiFunction;

public class StoneActivePartBlock<S extends IMultiblockState> extends MultiblockPartBlockNonMirror<S> {
    private final BiFunction<BlockEntity, VoxelShape, VoxelShape> selection;

    public StoneActivePartBlock(BlockBehaviour.Properties properties, MultiblockRegistration<S> registration, BiFunction<BlockEntity, VoxelShape, VoxelShape> selection) {
        super(properties, registration);
        this.selection = selection;
        registerDefaultState(defaultBlockState().setValue(ModProperties.ACTIVE, false));
    }

    public static void show(IMultiblockContext<?> ctx, BlockPos cell, boolean active) {
        Level level = ctx.getLevel().getRawLevel();
        BlockPos master = ctx.getLevel().toAbsolute(cell);
        BlockState shown = level.getBlockState(master);
        if (shown.hasProperty(ModProperties.ACTIVE) && shown.getValue(ModProperties.ACTIVE) != active) { level.setBlock(master, shown.setValue(ModProperties.ACTIVE, active), 3); }
    }

    @Override protected void createBlockStateDefinition(@Nonnull StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ModProperties.ACTIVE);
    }

    @Nonnull @Override public VoxelShape getShape(@Nonnull BlockState state, @Nonnull BlockGetter level, @Nonnull BlockPos pos, @Nonnull CollisionContext context) { return selection.apply(level.getBlockEntity(pos), super.getShape(state, level, pos, context)); }
}
