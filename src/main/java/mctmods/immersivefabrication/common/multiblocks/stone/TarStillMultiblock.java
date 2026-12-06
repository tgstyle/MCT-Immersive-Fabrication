package mctmods.immersivefabrication.common.multiblocks.stone;

import mctmods.immersivefabrication.common.multiblocks.stone.logic.TileEntityTarStillSlave;

public class TarStillMultiblock extends StoneMultiblock<TileEntityTarStillSlave> {
    public static final TarStillMultiblock instance = new TarStillMultiblock();

    public TarStillMultiblock() { super("IFab:TarStill", "tar_still", StoneMultiblockType.TAR_STILL, StoneMultiblockType.TAR_STILL_SLAVE, 0.5, 1.5, 1.5, 4); }
}
