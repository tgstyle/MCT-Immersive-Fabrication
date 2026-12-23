package mctmods.immersivefabrication.common.blocks.metal.types;

import mctmods.immersivefabrication.common.util.IFabBlockType;

public enum OreType implements IFabBlockType {
    ALUMINUM,
    LEAD,
    SILVER,
    NICKEL,
    URANIUM;

    @Override public String id() { return IFabBlockType.super.id() + "_ore"; }

    public String deepslateId() { return "deepslate_" + id(); }

    public String rawBlockId() { return "raw_" + IFabBlockType.super.id() + "_block"; }
}
