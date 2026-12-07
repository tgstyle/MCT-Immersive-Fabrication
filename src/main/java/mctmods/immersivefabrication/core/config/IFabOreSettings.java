package mctmods.immersivefabrication.core.config;

import mctmods.immersivefabrication.core.IFabCommonConfig;

import com.immersiveconvergence.api.worldgen.ICOreSettings;

public final class IFabOreSettings implements ICOreSettings {
    @Override public int[] dimensions() { return IFabCommonConfig.ores.ore_dimensions; }

    @Override public boolean retrogen() { return IFabCommonConfig.ores.ore_retrogen; }

    @Override public String retrogenKey() { return IFabCommonConfig.ores.ore_retrogen_key; }

    @Override public int retrogenPerTick() { return IFabCommonConfig.ores.ore_retrogen_per_tick; }
}
