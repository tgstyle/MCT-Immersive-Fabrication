package mctmods.immersivefabrication.common.blocks.fittings;

import mctmods.immersivefabrication.common.blocks.fittings.logic.TransformerBlockEntity;

import com.immersiveconvergence.api.wires.fittings.ICTransformerBlock;
import com.immersiveconvergence.api.wires.fittings.ICTransformerLayout;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.BiFunction;

public class TransformerBlock extends ICTransformerBlock<TransformerBlockEntity> {
    public TransformerBlock(BiFunction<BlockPos, BlockState, TransformerBlockEntity> makeEntity, ICTransformerLayout layout) { super(makeEntity, layout); }
}
