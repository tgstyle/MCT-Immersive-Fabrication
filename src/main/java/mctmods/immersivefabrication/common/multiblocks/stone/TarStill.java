package mctmods.immersivefabrication.common.multiblocks.stone;

import mctmods.immersivefabrication.common.blocks.stone.types.StoneMultiblockType;
import mctmods.immersivefabrication.common.tileentities.TileEntityTarStillSlave;

public class TarStill extends StoneMultiblock<TileEntityTarStillSlave> {
    public static final TarStill instance = new TarStill();

    public TarStill() { super("IFab:TarStill", "tar_still", StoneMultiblockType.TAR_STILL, StoneMultiblockType.TAR_STILL_SLAVE, 0.5, 1.5, 1.5, 4); }
}
