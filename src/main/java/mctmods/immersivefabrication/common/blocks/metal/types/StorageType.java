package mctmods.immersivefabrication.common.blocks.metal.types;

import mctmods.immersivefabrication.common.util.IFabBlockType;

public enum StorageType implements IFabBlockType {
    ALUMINUM,
    LEAD,
    SILVER,
    NICKEL,
    URANIUM,
    CONSTANTAN,
    STEEL;

    @Override public String id() { return IFabBlockType.super.id() + "_block"; }
}
