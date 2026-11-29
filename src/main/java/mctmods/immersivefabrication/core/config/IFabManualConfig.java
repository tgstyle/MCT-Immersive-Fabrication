package mctmods.immersivefabrication.core.config;

import mctmods.immersivefabrication.core.IFabCommonConfig;

import com.immersiveconvergence.core.config.ICCommonConfig;

public class IFabManualConfig {

    public static Object value(String key) {
        switch (key) {
            case "pumpKeepMinSources": return IFabCommonConfig.pump.pump_keep_min_sources;
            case "wireLvRate": return ICCommonConfig.wires.lvRate;
            case "wireMvRate": return ICCommonConfig.wires.mvRate;
            case "wireHvRate": return ICCommonConfig.wires.hvRate;
            default: return null;
        }
    }
}
