package mctmods.immersivefabrication.common.multiblocks.stone;

import mctmods.immersivefabrication.common.multiblocks.IFabMultiblock;
import mctmods.immersivefabrication.common.multiblocks.stone.types.StoneMultiblockType;
import mctmods.immersivefabrication.common.tileentities.TileEntityReverberatoryFurnaceSlave;
import mctmods.immersivefabrication.core.registration.IFabBlocks;

public class ReverberatoryFurnace extends IFabMultiblock<TileEntityReverberatoryFurnaceSlave> {
    public static final ReverberatoryFurnace instance = new ReverberatoryFurnace();

    public ReverberatoryFurnace() { super("IFab:ReverberatoryFurnace", "reverberatory_furnace", IFabBlocks.stoneMultiblock, StoneMultiblockType.REVERBERATORY_FURNACE, StoneMultiblockType.REVERBERATORY_FURNACE_SLAVE, 0.5, 2.0, 2.0, 2.5); }
}
