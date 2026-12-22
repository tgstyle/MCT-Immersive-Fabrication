package mctmods.immersivefabrication.common.multiblocks;

import mctmods.immersivefabrication.ImmersiveFabrication;

import com.immersiveconvergence.api.block.ICBlockBase;
import com.immersiveconvergence.api.block.ICBlockBase.IBlockEnum;
import com.immersiveconvergence.api.multiblock.ICTileEntityMultiblockPart;
import com.immersiveconvergence.api.multiblock.MachineTemplateMultiblock;
import com.immersiveconvergence.api.multiblock.ShapeData;
import com.immersiveconvergence.api.util.ICUtils;

public abstract class IFabMultiblock<T extends ICTileEntityMultiblockPart<T>> extends MachineTemplateMultiblock<T> {

    protected IFabMultiblock(String name, String shape, ICBlockBase<?> block, IBlockEnum master, IBlockEnum slave, double rx, double ry, double rz, double scale) { super(name, ShapeData.get(ImmersiveFabrication.MODID, shape), ICUtils.stateOf(block, master), ICUtils.stateOf(block, slave), rx, ry, rz, scale); }

    @Override protected boolean canMirror() { return false; }
}
