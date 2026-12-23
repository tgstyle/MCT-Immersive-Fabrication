package mctmods.immersivefabrication.common.blocks.fittings;

import mctmods.immersivefabrication.common.blocks.fittings.logic.InsulatorBlockEntity;

import com.immersiveconvergence.api.wires.fittings.ICPlatedFittingBlock;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class InsulatorBlock extends ICPlatedFittingBlock<InsulatorBlockEntity> {
    public InsulatorBlock(BiFunction<BlockPos, BlockState, InsulatorBlockEntity> makeEntity) { super(makeEntity); }
}
