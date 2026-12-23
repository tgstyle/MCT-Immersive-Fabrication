package mctmods.immersivefabrication.common.blocks.fittings;

import mctmods.immersivefabrication.common.blocks.fittings.logic.AnchorBlockEntity;

import com.immersiveconvergence.api.wires.fittings.ICFittingBlock;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class AnchorBlock extends ICFittingBlock<AnchorBlockEntity> {
    public AnchorBlock(BiFunction<BlockPos, BlockState, AnchorBlockEntity> makeEntity) { super(makeEntity); }
}
