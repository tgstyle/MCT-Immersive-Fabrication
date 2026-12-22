package mctmods.immersivefabrication.common.multiblocks.metal;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.core.registration.IFabMultiblocks;

import com.immersiveconvergence.api.multiblock.BlockMatcher;
import com.immersiveconvergence.api.multiblock.MachineTemplateMultiblock;
import com.immersiveconvergence.api.multiblock.ShapeData;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public class ColloidalMixer extends MachineTemplateMultiblock {
    public static final ColloidalMixer INSTANCE = new ColloidalMixer();

    public ColloidalMixer() { super(ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "multiblocks/colloidal_mixer"), () -> ShapeData.get(ImmersiveFabrication.class, ImmersiveFabrication.MODID, "colloidal_mixer"), List.of(ColloidalMixer::anyBarrelBottom), IFabMultiblocks.COLLOIDAL_MIXER); }

    private static BlockMatcher.Result anyBarrelBottom(BlockState expected, BlockState found, @Nullable Level world, @Nullable BlockPos pos) {
        Property<?> bottom = expected.getBlock().getStateDefinition().getProperty("bottom_config");
        boolean matches = bottom != null && expected.getBlock() == found.getBlock() && aligned(found, expected, bottom) == expected;
        return matches ? BlockMatcher.Result.allow(2) : BlockMatcher.Result.DEFAULT;
    }

    private static <T extends Comparable<T>> BlockState aligned(BlockState found, BlockState expected, Property<T> property) { return found.setValue(property, expected.getValue(property)); }
}
