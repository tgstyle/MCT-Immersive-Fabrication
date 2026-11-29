package mctmods.immersivefabrication.core.config;

import mctmods.immersivefabrication.core.IFabCommonConfig;

import com.immersiveconvergence.core.config.ICCommonConfig;

public class IFabManualConfig {

    public static Object value(String key) {
        return switch (key) {
            case "pumpKeepMinSources" -> IFabCommonConfig.PUMP_KEEP_MIN_SOURCES.get();
            case "wireLvRate" -> ICCommonConfig.lvRate;
            case "wireMvRate" -> ICCommonConfig.mvRate;
            case "wireHvRate" -> ICCommonConfig.hvRate;
            default -> null;
        };
    }
}
