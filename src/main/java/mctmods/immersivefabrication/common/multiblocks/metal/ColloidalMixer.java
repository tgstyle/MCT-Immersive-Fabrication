package mctmods.immersivefabrication.common.multiblocks.metal;

import mctmods.immersivefabrication.common.multiblocks.IFabMultiblock;
import mctmods.immersivefabrication.common.multiblocks.metal.types.MetalMultiblockType;
import mctmods.immersivefabrication.common.tileentities.TileEntityColloidalMixerSlave;
import mctmods.immersivefabrication.core.registration.IFabBlocks;

public class ColloidalMixer extends IFabMultiblock<TileEntityColloidalMixerSlave> {
    public static final ColloidalMixer instance = new ColloidalMixer();

    public ColloidalMixer() { super("IFab:ColloidalMixer", "colloidal_mixer", IFabBlocks.metalMultiblock, MetalMultiblockType.COLLOIDAL_MIXER, MetalMultiblockType.COLLOIDAL_MIXER_SLAVE, 0.5, 1.5, 1.5, 4); }
}
