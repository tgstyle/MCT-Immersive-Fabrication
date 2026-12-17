package mctmods.immersivefabrication.core.registration;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.blocks.metal.types.OreType;
import mctmods.immersivefabrication.core.config.IFabOreSettings;

import com.immersiveconvergence.api.worldgen.ICOreVein;
import com.immersiveconvergence.api.worldgen.ICOres;

public final class IFabWorldGen {

    private IFabWorldGen() {}

    public static void register() {
        OreType[] types = OreType.values();
        ICOreVein[] veins = new ICOreVein[types.length];
        for (OreType type : types) { veins[type.ordinal()] = new ICOreVein(type.name(), IFabBlocks.ore.getStateFromMeta(type.getMeta()), type.veinSize, type.minY, type.maxY, type.veinsPerChunk, type.chance); }
        ICOres.register(ImmersiveFabrication.MODID, new IFabOreSettings(), veins);
    }
}
