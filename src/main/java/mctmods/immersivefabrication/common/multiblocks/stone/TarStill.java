package mctmods.immersivefabrication.common.multiblocks.stone;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.core.registration.IFabMultiblocks;

import com.immersiveconvergence.api.multiblock.MachineTemplateMultiblock;
import com.immersiveconvergence.api.multiblock.ShapeData;
import net.minecraft.resources.ResourceLocation;

public class TarStill extends MachineTemplateMultiblock {
    public static final TarStill INSTANCE = new TarStill();

    public TarStill() { super(ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "multiblocks/tar_still"), () -> ShapeData.get(ImmersiveFabrication.class, ImmersiveFabrication.MODID, "tar_still"), IFabMultiblocks.TAR_STILL); }
}
