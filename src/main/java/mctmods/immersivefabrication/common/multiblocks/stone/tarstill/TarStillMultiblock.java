package mctmods.immersivefabrication.common.multiblocks.stone.tarstill;

import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblock;
import mctmods.immersivefabrication.core.registration.IFabMultiblocks;

public class TarStillMultiblock extends StoneMultiblock {
    public static final TarStillMultiblock INSTANCE = new TarStillMultiblock();

    public TarStillMultiblock() { super("tar_still", "tar_still", IFabMultiblocks.TAR_STILL); }
}
