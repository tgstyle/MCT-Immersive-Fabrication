package mctmods.immersivefabrication.common.blocks.fittings;

import mctmods.immersivefabrication.common.blocks.fittings.logic.TransformerBlockEntity;

import com.immersiveconvergence.api.wires.fittings.ICTransformerBlock;
import com.immersiveconvergence.api.wires.fittings.ICTransformerLayout;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class TransformerBlock extends ICTransformerBlock<TransformerBlockEntity> {
    public TransformerBlock(BiFunction<BlockPos, BlockState, TransformerBlockEntity> makeEntity, ICTransformerLayout layout) { super(makeEntity, layout); }
}
