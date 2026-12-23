package mctmods.immersivefabrication.common.blocks.fittings;

import mctmods.immersivefabrication.core.util.IFabContext;

import com.immersiveconvergence.api.wires.fittings.ICBlockPlatedFitting;
import com.immersiveconvergence.api.wires.fittings.ICTileEntityFitting;
import java.util.function.Supplier;

public class InsulatorBlock extends ICBlockPlatedFitting {
    public InsulatorBlock(String name, Supplier<? extends ICTileEntityFitting> tile) { super(IFabContext.CONTEXT, name, tile); }
}
