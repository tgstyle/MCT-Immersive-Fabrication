package mctmods.immersivefabrication.common.multiblocks.metal.types;

public enum ColloidalMixerType {
    RUNNING, WAITING_DRAIN, NO_KEY, WRONG_FLUID_1, WRONG_FLUID_2, MISSING_ITEM, MISSING_FLUID, REDSTONE, NO_POWER;

    private static final ColloidalMixerType[] VALUES = values();

    public static ColloidalMixerType byIndex(int index) { return index >= 0 && index < VALUES.length ? VALUES[index] : NO_KEY; }
}
