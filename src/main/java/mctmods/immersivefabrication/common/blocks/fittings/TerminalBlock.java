package mctmods.immersivefabrication.common.blocks.fittings;

import mctmods.immersivefabrication.common.blocks.fittings.logic.TerminalBlockEntity;

import com.immersiveconvergence.api.wires.fittings.ICPlatedFittingBlock;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class TerminalBlock extends ICPlatedFittingBlock<TerminalBlockEntity> {
    public TerminalBlock(BiFunction<BlockPos, BlockState, TerminalBlockEntity> makeEntity) { super(makeEntity); }
}
