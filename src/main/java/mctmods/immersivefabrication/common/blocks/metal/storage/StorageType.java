package mctmods.immersivefabrication.common.blocks.metal.storage;

import com.immersiveconvergence.api.block.ICBlockBase.IBlockEnum;

public enum StorageType implements IBlockEnum {
    COPPER(1),
    ALUMINUM(1),
    LEAD(2),
    SILVER(2),
    NICKEL(2),
    URANIUM(2),
    CONSTANTAN(2),
    STEEL(2);

    public final int harvestLevel;

    StorageType(int harvestLevel) { this.harvestLevel = harvestLevel; }
}
