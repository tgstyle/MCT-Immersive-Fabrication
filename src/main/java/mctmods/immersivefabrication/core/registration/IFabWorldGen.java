package mctmods.immersivefabrication.core.registration;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.core.config.IFabOreSettings;

import com.immersiveconvergence.api.worldgen.ICOreVein;
import com.immersiveconvergence.api.worldgen.ICOres;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.Arrays;

public final class IFabWorldGen {
    private static final String[] VEINS = {"aluminum_ore", "lead_ore", "silver_ore", "nickel_ore", "nickel_ore_deep", "uranium_ore"};

    private IFabWorldGen() {}

    public static void register() {
        ICOreVein[] veins = Arrays.stream(VEINS).map(name -> new ICOreVein(name, ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, name)))).toArray(ICOreVein[]::new);
        ICOres.register(ImmersiveFabrication.MODID, new IFabOreSettings(), veins);
    }
}
