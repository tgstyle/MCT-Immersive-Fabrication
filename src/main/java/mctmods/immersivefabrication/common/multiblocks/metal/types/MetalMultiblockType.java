package mctmods.immersivefabrication.common.multiblocks.metal.types;

import com.immersiveconvergence.api.block.ICBlockBase.IBlockEnum;

public enum MetalMultiblockType implements IBlockEnum {
    COLLOIDAL_MIXER,
    COLLOIDAL_MIXER_SLAVE;

    @Override public boolean listForCreative() { return false; }
}
