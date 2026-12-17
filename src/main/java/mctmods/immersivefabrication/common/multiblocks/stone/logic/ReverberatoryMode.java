package mctmods.immersivefabrication.common.multiblocks.stone.logic;

public enum ReverberatoryMode {
    FURNACE, ALLOY, AUTOMATIC;

    private static final ReverberatoryMode[] VALUES = values();

    public ReverberatoryMode next() { return VALUES[(ordinal() + 1) % VALUES.length]; }

    public static ReverberatoryMode fromOrdinal(int ordinal) { return VALUES[Math.max(0, Math.min(VALUES.length - 1, ordinal))]; }
}
