package mctmods.immersivefabrication.common.multiblocks.stone;

import mctmods.immersivefabrication.common.blocks.stone.types.StoneMultiblockType;
import mctmods.immersivefabrication.common.multiblocks.IFabMultiblock;
import mctmods.immersivefabrication.core.registration.IFabBlocks;

import com.immersiveconvergence.api.multiblock.ICTileEntityMultiblockPart;

public abstract class StoneMultiblock<T extends ICTileEntityMultiblockPart<T>> extends IFabMultiblock<T> {

    protected StoneMultiblock(String name, String shape, StoneMultiblockType master, StoneMultiblockType slave, double rx, double ry, double rz, double scale) { super(name, shape, IFabBlocks.stoneMultiblock, master, slave, rx, ry, rz, scale); }
}
