package mctmods.immersivefabrication.common.blocks.stone;

import mctmods.immersivefabrication.common.blocks.stone.types.ConcreteType;
import mctmods.immersivefabrication.core.registration.IFabBlocks;

import com.immersiveconvergence.api.fluid.BaseFluid;
import com.immersiveconvergence.api.fluid.FluidEntry;
import javax.annotation.Nonnull;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

public class ConcreteFluid extends BaseFluid {
    public static final IntegerProperty TIMER = IntegerProperty.create("timer", 0, 15);
    private static final int SET_TIME = 14;
    private static final int SLAB_AMOUNT = 3;

    public ConcreteFluid(FluidEntry entry) { super(entry); }

    @Override public void tick(@Nonnull Level level, @Nonnull BlockPos pos, @Nonnull FluidState state) {
        int timer = state.getValue(TIMER);
        int amount = state.getAmount();
        if (timer >= Math.min(SET_TIME, amount * 2)) {
            Block set = amount <= SLAB_AMOUNT ? IFabBlocks.CONCRETE_SLABS.get(ConcreteType.CONCRETE).get() : IFabBlocks.CONCRETE.get(ConcreteType.CONCRETE).get();
            level.setBlockAndUpdate(pos, set.defaultBlockState());
            return;
        }
        FluidState aged = state.setValue(TIMER, Math.min(15, timer + 1));
        level.setBlock(pos, aged.createLegacyBlock(), 3);
        super.tick(level, pos, aged);
    }

    @Override @Nonnull protected FluidState getNewLiquid(@Nonnull Level level, @Nonnull BlockPos pos, @Nonnull BlockState state) {
        FluidState result = super.getNewLiquid(level, pos, state);
        if (result.isEmpty()) { return result; }
        FluidState current = state.getFluidState();
        return result.setValue(TIMER, isSame(current.getType()) ? current.getValue(TIMER) : inheritedTimer(level, pos));
    }

    private int inheritedTimer(Level level, BlockPos pos) {
        int timer = timerAt(level, pos.above());
        for (Direction side : Direction.Plane.HORIZONTAL) { timer = Math.max(timer, timerAt(level, pos.relative(side))); }
        return Math.max(0, timer - 1);
    }

    private int timerAt(Level level, BlockPos pos) {
        FluidState state = level.getFluidState(pos);
        return isSame(state.getType()) ? state.getValue(TIMER) : 0;
    }

    @Override protected void spreadTo(@Nonnull LevelAccessor level, @Nonnull BlockPos pos, @Nonnull BlockState state, @Nonnull Direction direction, @Nonnull FluidState fluid) {
        boolean fresh = !isSame(state.getFluidState().getType());
        super.spreadTo(level, pos, state, direction, fluid);
        if (!fresh) { return; }
        BlockPos origin = pos.relative(direction.getOpposite());
        FluidState from = level.getFluidState(origin);
        Fluid source = getSource();
        if (from.getType() == source) { level.setBlock(origin, from.setValue(TIMER, 0).createLegacyBlock(), 3); }
    }

    public static class Flowing extends ConcreteFluid {
        public Flowing(FluidEntry entry) { super(entry); }

        @Override protected void createFluidStateDefinition(@Nonnull StateDefinition.Builder<Fluid, FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL);
        }
    }
}
