package mctmods.immersivefabrication.common.multiblocks.stone;

import mctmods.immersivefabrication.common.multiblocks.stone.logic.TileEntityReverberatoryFurnaceSlave;

public class ReverberatoryFurnaceMultiblock extends StoneMultiblock<TileEntityReverberatoryFurnaceSlave> {
    public static final ReverberatoryFurnaceMultiblock instance = new ReverberatoryFurnaceMultiblock();

    public ReverberatoryFurnaceMultiblock() { super("IFab:ReverberatoryFurnace", "reverberatory_furnace", StoneMultiblockType.REVERBERATORY_FURNACE, StoneMultiblockType.REVERBERATORY_FURNACE_SLAVE, 0.5, 2.0, 2.0, 2.5); }
}
