package mctmods.immersivefabrication.common.blocks.fittings.logic;

import com.immersiveconvergence.api.wires.fittings.ICEnergyFittingBlockEntity;
import com.immersiveconvergence.api.wires.fittings.ICFittingTier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TerminalBlockEntity extends ICEnergyFittingBlockEntity {
    public TerminalBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ICFittingTier tier) { super(type, pos, state, tier); }
}
