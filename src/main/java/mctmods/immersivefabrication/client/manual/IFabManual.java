package mctmods.immersivefabrication.client.manual;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.core.config.IFabCommonConfig;
import mctmods.immersivefabrication.core.config.IFabManualConfig;

import com.immersiveconvergence.api.manual.ICManualTokens;

public final class IFabManual {
    public static final String CAT_IFAB = "ifab";
    public static final String CAT_MACHINES = "ifab_machines";
    public static final String CAT_WIRES = "ifab_wires";

    private IFabManual() {}

    public static void register() {
        ICManualTokens.registerConfigGetter(ImmersiveFabrication.MODID, IFabManualConfig::value);
        IFabManualGeneral.register();
        IFabManualMachines.register();
        if (IFabCommonConfig.wires()) { IFabManualWires.register(); }
    }
}
