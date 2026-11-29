package mctmods.immersivefabrication.core.config;

import mctmods.immersivefabrication.core.IFabCommonConfig;

import com.immersiveconvergence.api.wires.fittings.ICFittingTier;

import javax.annotation.Nullable;

public final class IFabManualConfig {
    private IFabManualConfig() {}

    @Nullable public static Object value(String key) {
        return switch (key) {
            case "pumpKeepMinSources" -> IFabCommonConfig.PUMP_KEEP_MIN_SOURCES.get();
            case "wireLvRate" -> ICFittingTier.LV.getRate();
            case "wireMvRate" -> ICFittingTier.MV.getRate();
            case "wireHvRate" -> ICFittingTier.HV.getRate();
            default -> null;
        };
    }
}
