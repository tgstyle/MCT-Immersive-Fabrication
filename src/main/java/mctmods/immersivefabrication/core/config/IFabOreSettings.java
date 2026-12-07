package mctmods.immersivefabrication.core.config;

import mctmods.immersivefabrication.core.IFabCommonConfig;

import com.immersiveconvergence.api.worldgen.ICOreSettings;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Objects;

public final class IFabOreSettings implements ICOreSettings {
    @Override public List<ResourceLocation> dimensions() { return IFabCommonConfig.ORE_DIMENSIONS.get().stream().map(ResourceLocation::tryParse).filter(Objects::nonNull).toList(); }

    @Override public boolean retrogen() { return IFabCommonConfig.ORE_RETROGEN.get(); }

    @Override public String retrogenKey() { return IFabCommonConfig.ORE_RETROGEN_KEY.get(); }

    @Override public int retrogenPerTick() { return IFabCommonConfig.ORE_RETROGEN_PER_TICK.get(); }
}
