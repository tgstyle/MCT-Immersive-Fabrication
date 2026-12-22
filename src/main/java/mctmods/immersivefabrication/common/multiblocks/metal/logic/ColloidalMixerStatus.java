package mctmods.immersivefabrication.common.multiblocks.metal.logic;

public enum ColloidalMixerStatus {
    RUNNING, WAITING_DRAIN, NO_KEY, WRONG_FLUID_1, WRONG_FLUID_2, MISSING_ITEM, MISSING_FLUID, REDSTONE, NO_POWER;

    private static final ColloidalMixerStatus[] VALUES = values();

    public static ColloidalMixerStatus byIndex(int index) { return index >= 0 && index < VALUES.length ? VALUES[index] : NO_KEY; }
}
