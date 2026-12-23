package mctmods.immersivefabrication.common.blocks.fittings;

import mctmods.immersivefabrication.core.util.IFabContext;

import com.immersiveconvergence.api.wires.fittings.ICBlockFitting;
import com.immersiveconvergence.api.wires.fittings.ICTileEntityConnectable;
import java.util.function.Supplier;

public class AnchorBlock extends ICBlockFitting {
    public AnchorBlock(String name, Supplier<? extends ICTileEntityConnectable> tile) { super(IFabContext.CONTEXT, name, tile); }
}
