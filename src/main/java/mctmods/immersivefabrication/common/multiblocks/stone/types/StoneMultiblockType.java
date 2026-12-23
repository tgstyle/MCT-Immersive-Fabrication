package mctmods.immersivefabrication.common.multiblocks.stone.types;

import com.immersiveconvergence.api.block.ICBlockBase.IBlockEnum;

public enum StoneMultiblockType implements IBlockEnum {
    COKE_OVEN,
    COKE_OVEN_SLAVE,
    TAR_STILL,
    TAR_STILL_SLAVE,
    REVERBERATORY_FURNACE,
    REVERBERATORY_FURNACE_SLAVE;

    @Override public boolean listForCreative() { return false; }
}
