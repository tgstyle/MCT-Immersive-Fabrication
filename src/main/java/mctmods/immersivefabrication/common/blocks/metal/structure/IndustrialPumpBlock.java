package mctmods.immersivefabrication.common.blocks.metal.structure;

import mctmods.immersivefabrication.common.blocks.metal.structure.logic.IndustrialPumpBlockEntity;
import mctmods.immersivefabrication.core.registration.IFabBlockEntities;

import com.immersiveconvergence.api.block.IServerTickableBE;
import com.immersiveconvergence.api.block.ModProperties;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public final class IndustrialPumpBlock extends Block implements EntityBlock {
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty ACTIVE = ModProperties.ACTIVE;
    private static final VoxelShape[] UPPER_SHAPES = upperShapes();

    public IndustrialPumpBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(HALF, DoubleBlockHalf.LOWER).setValue(FACING, Direction.NORTH).setValue(ACTIVE, false));
    }

    private static VoxelShape[] upperShapes() {
        VoxelShape[] shapes = new VoxelShape[4];
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            Direction button = facing.getOpposite();
            double minX = button == Direction.WEST ? 0.0625 : 0.125;
            double maxX = button == Direction.EAST ? 0.9375 : 0.875;
            double minZ = button == Direction.NORTH ? 0.0625 : 0.125;
            double maxZ = button == Direction.SOUTH ? 0.9375 : 0.875;
            shapes[facing.get2DDataValue()] = Shapes.box(minX, 0, minZ, maxX, 1, maxZ);
        }
        return shapes;
    }

    @Override protected void createBlockStateDefinition(@Nonnull StateDefinition.Builder<Block, BlockState> builder) { builder.add(HALF, FACING, ACTIVE); }

    @Override @Nonnull protected VoxelShape getShape(@Nonnull BlockState state, @Nonnull BlockGetter level, @Nonnull BlockPos pos, @Nonnull CollisionContext context) { return state.getValue(HALF) == DoubleBlockHalf.UPPER ? UPPER_SHAPES[state.getValue(FACING).get2DDataValue()] : Shapes.block(); }

    @Override @Nullable public BlockState getStateForPlacement(@Nonnull BlockPlaceContext context) {
        BlockPos above = context.getClickedPos().above();
        return above.getY() < context.getLevel().getMaxBuildHeight() && context.getLevel().getBlockState(above).canBeReplaced(context) ? defaultBlockState().setValue(FACING, context.getHorizontalDirection()) : null;
    }

    @Override public void setPlacedBy(@Nonnull Level level, @Nonnull BlockPos pos, @Nonnull BlockState state, @Nullable LivingEntity placer, @Nonnull ItemStack stack) {
        if (level.getBlockEntity(pos) instanceof IndustrialPumpBlockEntity pump) { pump.placed(state.getValue(FACING)); }
        level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
    }

    @Override protected void onRemove(@Nonnull BlockState state, @Nonnull Level level, @Nonnull BlockPos pos, @Nonnull BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
                BlockPos below = pos.below();
                BlockState lower = level.getBlockState(below);
                if (lower.is(this) && lower.getValue(HALF) == DoubleBlockHalf.LOWER) { level.destroyBlock(below, true); }
            } else {
                BlockPos above = pos.above();
                BlockState upper = level.getBlockState(above);
                if (upper.is(this) && upper.getValue(HALF) == DoubleBlockHalf.UPPER) { level.setBlock(above, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL); }
            }
        }
        super.onRemove(state, level, pos, newState, moving);
    }

    @Override @Nonnull public BlockState playerWillDestroy(@Nonnull Level level, @Nonnull BlockPos pos, @Nonnull BlockState state, @Nonnull Player player) {
        BlockPos below = pos.below();
        BlockState lower = level.getBlockState(below);
        if (!level.isClientSide && player.isCreative() && state.getValue(HALF) == DoubleBlockHalf.UPPER && lower.is(this) && lower.getValue(HALF) == DoubleBlockHalf.LOWER) { level.destroyBlock(below, false, player); }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override protected void neighborChanged(@Nonnull BlockState state, @Nonnull Level level, @Nonnull BlockPos pos, @Nonnull Block block, @Nonnull BlockPos fromPos, boolean moving) {
        super.neighborChanged(state, level, pos, block, fromPos, moving);
        if (!level.isClientSide) { level.getBlockEntity(pos); }
    }

    @Override @Nonnull public BlockEntity newBlockEntity(@Nonnull BlockPos pos, @Nonnull BlockState state) { return new IndustrialPumpBlockEntity(pos, state); }

    @Override @Nullable public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@Nonnull Level level, @Nonnull BlockState state, @Nonnull BlockEntityType<T> type) { return level.isClientSide || type != IFabBlockEntities.INDUSTRIAL_PUMP.get() || state.getValue(HALF) == DoubleBlockHalf.UPPER ? null : IServerTickableBE.makeTicker(); }
}
