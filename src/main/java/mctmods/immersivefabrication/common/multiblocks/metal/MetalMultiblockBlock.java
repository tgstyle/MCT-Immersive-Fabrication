package mctmods.immersivefabrication.common.multiblocks.metal;

import mctmods.immersivefabrication.common.blocks.metal.types.MetalMultiblockType;
import mctmods.immersivefabrication.common.multiblocks.IFabMultiblockBlock;
import mctmods.immersivefabrication.common.tileentities.TileEntityColloidalMixerMaster;
import mctmods.immersivefabrication.common.tileentities.TileEntityColloidalMixerSlave;
import mctmods.immersivefabrication.common.util.ToggleUse;

import com.immersiveconvergence.api.block.ICProperties;
import com.immersiveconvergence.api.multiblock.ICBlockInterfaces.IHammerInteraction;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.property.Properties;
import javax.annotation.Nonnull;

public class MetalMultiblockBlock extends IFabMultiblockBlock<MetalMultiblockType> {
    public MetalMultiblockBlock() {
        super("metal_multiblock", Material.IRON, PropertyEnum.create("type", MetalMultiblockType.class), 3.0F, 15.0F, ICProperties.DYNAMICRENDER, ICProperties.BOOLEANS[0], Properties.AnimationProperty, ICProperties.OBJ_TEXTURE_REMAP);
        setMetaBlockLayer(MetalMultiblockType.COLLOIDAL_MIXER.getMeta(), BlockRenderLayer.CUTOUT);
        setMetaBlockLayer(MetalMultiblockType.COLLOIDAL_MIXER_SLAVE.getMeta(), BlockRenderLayer.CUTOUT);
    }

    @Override public boolean allowHammerHarvest(IBlockState state) { return true; }

    @Override public boolean onBlockActivated(@Nonnull World world, @Nonnull BlockPos pos, @Nonnull IBlockState state, @Nonnull EntityPlayer player, @Nonnull EnumHand hand, @Nonnull EnumFacing side, float hitX, float hitY, float hitZ) {
        if (ToggleUse.use(world, pos, player.getHeldItem(hand), IHammerInteraction.class, tile -> tile.hammerUseSide(side, player, hitX, hitY, hitZ))) { return true; }
        return super.onBlockActivated(world, pos, state, player, hand, side, hitX, hitY, hitZ);
    }

    @Override public TileEntity createBasicTE(World world, MetalMultiblockType type) {
        switch (type) {
            case COLLOIDAL_MIXER: return new TileEntityColloidalMixerMaster();
            case COLLOIDAL_MIXER_SLAVE: return new TileEntityColloidalMixerSlave();
        }
        return null;
    }
}
