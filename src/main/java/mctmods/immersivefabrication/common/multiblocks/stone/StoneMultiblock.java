package mctmods.immersivefabrication.common.multiblocks.stone;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.blocks.stone.types.StoneMultiblockType;
import mctmods.immersivefabrication.core.registration.IFabBlocks;

import com.immersiveconvergence.api.multiblock.ICTileEntityMultiblockPart;
import com.immersiveconvergence.api.multiblock.MachineTemplateMultiblock;
import com.immersiveconvergence.api.multiblock.ShapeData;
import com.immersiveconvergence.api.util.ICUtils;

public abstract class StoneMultiblock<T extends ICTileEntityMultiblockPart<T>> extends MachineTemplateMultiblock<T> {

    protected StoneMultiblock(String name, String shape, StoneMultiblockType master, StoneMultiblockType slave, double rx, double ry, double rz, double scale) { super(name, ShapeData.get(ImmersiveFabrication.MODID, shape), ICUtils.stateOf(IFabBlocks.stoneMultiblock, master), ICUtils.stateOf(IFabBlocks.stoneMultiblock, slave), rx, ry, rz, scale); }

    @Override protected boolean canMirror() { return false; }
}
