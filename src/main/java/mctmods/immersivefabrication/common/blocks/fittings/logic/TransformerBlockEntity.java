package mctmods.immersivefabrication.common.blocks.fittings.logic;

import com.immersiveconvergence.api.wires.fittings.ICFittingTier;
import com.immersiveconvergence.api.wires.fittings.ICTransformerBlockEntity;
import com.immersiveconvergence.api.wires.fittings.ICTransformerLayout;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TransformerBlockEntity extends ICTransformerBlockEntity {
    public static final ICTransformerLayout LAYOUT = new ICTransformerLayout(1, 0.1875F, 0.8125F, ICTransformerLayout.terminal(0.25, 1.5), ICTransformerLayout.terminal(-0.25, 1.75));
    public static final ICTransformerLayout HV_LAYOUT = new ICTransformerLayout(2, 0.125F, 0.875F, ICTransformerLayout.terminal(0.25, 2.75), ICTransformerLayout.terminal(-0.25, 2.875));

    public TransformerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ICTransformerLayout layout, ICFittingTier first, ICFittingTier second) { super(type, pos, state, layout, first, second); }
}
