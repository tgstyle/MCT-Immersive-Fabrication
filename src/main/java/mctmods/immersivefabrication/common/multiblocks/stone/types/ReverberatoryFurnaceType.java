package mctmods.immersivefabrication.common.multiblocks.stone.types;

public enum ReverberatoryFurnaceType {
    FURNACE, ALLOY, AUTOMATIC;

    private static final ReverberatoryFurnaceType[] VALUES = values();

    public ReverberatoryFurnaceType next() { return VALUES[(ordinal() + 1) % VALUES.length]; }

    public static ReverberatoryFurnaceType fromOrdinal(int ordinal) { return VALUES[Math.max(0, Math.min(VALUES.length - 1, ordinal))]; }
}
