package mctmods.immersivefabrication.common.multiblocks.stone;

import mctmods.immersivefabrication.common.blocks.stone.types.StoneMultiblockType;
import mctmods.immersivefabrication.common.tileentities.TileEntityReverberatoryFurnaceSlave;

public class ReverberatoryFurnace extends StoneMultiblock<TileEntityReverberatoryFurnaceSlave> {
    public static final ReverberatoryFurnace instance = new ReverberatoryFurnace();

    public ReverberatoryFurnace() { super("IFab:ReverberatoryFurnace", "reverberatory_furnace", StoneMultiblockType.REVERBERATORY_FURNACE, StoneMultiblockType.REVERBERATORY_FURNACE_SLAVE, 0.5, 2.0, 2.0, 2.5); }
}
