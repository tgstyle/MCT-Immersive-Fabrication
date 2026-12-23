package mctmods.immersivefabrication.common.multiblocks.stone;

import mctmods.immersivefabrication.common.multiblocks.IFabMultiblock;
import mctmods.immersivefabrication.common.multiblocks.stone.types.StoneMultiblockType;
import mctmods.immersivefabrication.common.tileentities.TileEntityTarStillSlave;
import mctmods.immersivefabrication.core.registration.IFabBlocks;

public class TarStill extends IFabMultiblock<TileEntityTarStillSlave> {
    public static final TarStill instance = new TarStill();

    public TarStill() { super("IFab:TarStill", "tar_still", IFabBlocks.stoneMultiblock, StoneMultiblockType.TAR_STILL, StoneMultiblockType.TAR_STILL_SLAVE, 0.5, 1.5, 1.5, 4); }
}
