package mctmods.immersivefabrication.common.multiblocks.stone.types;

public enum ReverberatoryFurnaceType {
    FURNACE, ALLOY, AUTOMATIC;

    private static final ReverberatoryFurnaceType[] VALUES = values();

    public ReverberatoryFurnaceType next() { return VALUES[(ordinal() + 1) % VALUES.length]; }

    public static ReverberatoryFurnaceType fromOrdinal(int ordinal) { return VALUES[Math.clamp(ordinal, 0, VALUES.length - 1)]; }
}
