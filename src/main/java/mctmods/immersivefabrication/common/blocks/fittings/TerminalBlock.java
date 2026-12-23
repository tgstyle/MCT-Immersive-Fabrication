package mctmods.immersivefabrication.common.blocks.fittings;

import mctmods.immersivefabrication.common.blocks.fittings.logic.TerminalBlockEntity;

import com.immersiveconvergence.api.wires.fittings.ICPlatedFittingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.BiFunction;

public class TerminalBlock extends ICPlatedFittingBlock<TerminalBlockEntity> {
    public TerminalBlock(BiFunction<BlockPos, BlockState, TerminalBlockEntity> makeEntity) { super(makeEntity); }
}
