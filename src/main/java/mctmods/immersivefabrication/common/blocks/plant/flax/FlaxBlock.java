package mctmods.immersivefabrication.common.blocks.plant.flax;

import mctmods.immersivefabrication.core.registration.IFabItems;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nonnull;
import java.util.Locale;

public final class FlaxBlock extends BushBlock implements BonemealableBlock {
    public static final MapCodec<FlaxBlock> CODEC = simpleCodec(FlaxBlock::new);
    public static final EnumProperty<FlaxStage> TYPE = EnumProperty.create("type", FlaxStage.class);
    private static final FlaxStage[] STAGES = FlaxStage.values();
    private static final int RIPE_STAGE = FlaxStage.RIPE.ordinal();
    private static final double[] HEIGHTS = {6.0D, 8.0D, 10.0D, 12.0D, 14.0D, 16.0D};
    private static final VoxelShape[] SHAPES = new VoxelShape[HEIGHTS.length];
    private static final int MIN_LIGHT = 9;
    private static final int MAX_LIGHT = 15;
    private static final int BASE_PERIOD = 4;
    private static final int LIGHT_PERIOD = 3;

    static { for (int i = 0; i < SHAPES.length; i++) { SHAPES[i] = Block.box(0.0D, 0.0D, 0.0D, 16.0D, HEIGHTS[i], 16.0D); } }

    public FlaxBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(TYPE, FlaxStage.STAGE0));
    }

    @Override @Nonnull protected MapCodec<? extends BushBlock> codec() { return CODEC; }

    @Override protected void createBlockStateDefinition(@Nonnull StateDefinition.Builder<Block, BlockState> builder) { builder.add(TYPE); }

    @Override @Nonnull protected VoxelShape getShape(@Nonnull BlockState state, @Nonnull BlockGetter level, @Nonnull BlockPos pos, @Nonnull CollisionContext context) { return SHAPES[state.getValue(TYPE).ordinal()]; }

    @Override protected boolean mayPlaceOn(@Nonnull BlockState state, @Nonnull BlockGetter level, @Nonnull BlockPos pos) { return state.is(Blocks.FARMLAND); }

    @Override protected boolean canSurvive(@Nonnull BlockState state, @Nonnull LevelReader level, @Nonnull BlockPos pos) {
        BlockPos belowPos = pos.below();
        return mayPlaceOn(level.getBlockState(belowPos), level, belowPos);
    }

    @Override @Nonnull public ItemStack getCloneItemStack(@Nonnull BlockState state, @Nonnull HitResult target, @Nonnull LevelReader level, @Nonnull BlockPos pos, @Nonnull Player player) { return new ItemStack(IFabItems.SEED_FLAX.get()); }

    @Override protected void randomTick(@Nonnull BlockState state, @Nonnull ServerLevel level, @Nonnull BlockPos pos, @Nonnull RandomSource random) {
        int stage = state.getValue(TYPE).ordinal();
        if (stage >= RIPE_STAGE) { return; }
        int light = level.getRawBrightness(pos.above(), 0);
        if (light < MIN_LIGHT) { return; }
        int period = BASE_PERIOD + (MAX_LIGHT - light) * LIGHT_PERIOD;
        if (isFertile(level.getBlockState(pos.below()))) { period = Math.max(1, period / 2); }
        if (random.nextInt(period) == 0) { setStage(level, pos, stage + 1); }
    }

    private static boolean isFertile(BlockState below) { return below.is(Blocks.FARMLAND) && below.getValue(FarmBlock.MOISTURE) > 0; }

    private void setStage(Level level, BlockPos pos, int stage) {
        level.setBlock(pos, defaultBlockState().setValue(TYPE, STAGES[Math.min(stage, RIPE_STAGE)]), Block.UPDATE_ALL);
    }

    @Override public boolean isValidBonemealTarget(@Nonnull LevelReader level, @Nonnull BlockPos pos, @Nonnull BlockState state) { return state.getValue(TYPE) != FlaxStage.RIPE; }

    @Override public boolean isBonemealSuccess(@Nonnull Level level, @Nonnull RandomSource random, @Nonnull BlockPos pos, @Nonnull BlockState state) { return true; }

    @Override public void performBonemeal(@Nonnull ServerLevel level, @Nonnull RandomSource random, @Nonnull BlockPos pos, @Nonnull BlockState state) {
        int stage = state.getValue(TYPE).ordinal();
        setStage(level, pos, stage + 1 + random.nextInt(Math.max(1, RIPE_STAGE - stage)));
    }

    public enum FlaxStage implements StringRepresentable {
        STAGE0, STAGE1, STAGE2, STAGE3, STAGE4, STAGE5;

        public static final FlaxStage RIPE = STAGE5;

        @Override @Nonnull public String getSerializedName() { return name().toLowerCase(Locale.ROOT); }
    }
}
