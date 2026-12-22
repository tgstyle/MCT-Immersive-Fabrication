package mctmods.immersivefabrication.common.multiblocks.stone;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.core.registration.IFabMultiblocks;

import com.immersiveconvergence.api.multiblock.MachineTemplateMultiblock;
import com.immersiveconvergence.api.multiblock.ShapeData;
import net.minecraft.resources.ResourceLocation;

public class ReverberatoryFurnace extends MachineTemplateMultiblock {
    public static final ReverberatoryFurnace INSTANCE = new ReverberatoryFurnace();

    public ReverberatoryFurnace() { super(ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "multiblocks/reverberatory_furnace"), () -> ShapeData.get(ImmersiveFabrication.class, ImmersiveFabrication.MODID, "reverberatory_furnace"), IFabMultiblocks.REVERBERATORY); }
}
