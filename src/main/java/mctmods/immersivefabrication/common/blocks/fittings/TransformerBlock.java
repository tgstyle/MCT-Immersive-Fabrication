package mctmods.immersivefabrication.common.blocks.fittings;

import mctmods.immersivefabrication.core.util.IFabContext;

import com.immersiveconvergence.api.wires.fittings.ICBlockTransformer;
import com.immersiveconvergence.api.wires.fittings.ICTileEntityTransformer;
import com.immersiveconvergence.api.wires.fittings.ICTransformerLayout;
import java.util.function.Supplier;

public class TransformerBlock extends ICBlockTransformer {
    public TransformerBlock(String name, Supplier<? extends ICTileEntityTransformer> tile, ICTransformerLayout layout) { super(IFabContext.CONTEXT, name, tile, layout); }
}
