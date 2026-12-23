package mctmods.immersivefabrication.common.multiblocks.stone;

import mctmods.immersivefabrication.common.multiblocks.IFabMultiblockBlock;
import mctmods.immersivefabrication.common.multiblocks.stone.types.StoneMultiblockType;
import mctmods.immersivefabrication.common.tileentities.TileEntityCokeOvenMaster;
import mctmods.immersivefabrication.common.tileentities.TileEntityCokeOvenSlave;
import mctmods.immersivefabrication.common.tileentities.TileEntityReverberatoryFurnaceMaster;
import mctmods.immersivefabrication.common.tileentities.TileEntityReverberatoryFurnaceSlave;
import mctmods.immersivefabrication.common.tileentities.TileEntityTarStillMaster;
import mctmods.immersivefabrication.common.tileentities.TileEntityTarStillSlave;

import com.immersiveconvergence.api.block.ICProperties;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.property.Properties;

import javax.annotation.Nonnull;

public class StoneMultiblockBlock extends IFabMultiblockBlock<StoneMultiblockType> {
    public StoneMultiblockBlock() { super("stone_multiblock", Material.ROCK, PropertyEnum.create("type", StoneMultiblockType.class), 2.0F, 20.0F, ICProperties.DYNAMICRENDER, ICProperties.BOOLEANS[0], ICProperties.BOOLEANS[1], Properties.AnimationProperty, ICProperties.OBJ_TEXTURE_REMAP); }

    @Override @SuppressWarnings("deprecation") public boolean isSideSolid(@Nonnull IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos, @Nonnull EnumFacing side) { return true; }

    @Override public TileEntity createBasicTE(World world, StoneMultiblockType type) {
        switch (type) {
            case COKE_OVEN: return new TileEntityCokeOvenMaster();
            case COKE_OVEN_SLAVE: return new TileEntityCokeOvenSlave();
            case TAR_STILL: return new TileEntityTarStillMaster();
            case TAR_STILL_SLAVE: return new TileEntityTarStillSlave();
            case REVERBERATORY_FURNACE: return new TileEntityReverberatoryFurnaceMaster();
            case REVERBERATORY_FURNACE_SLAVE: return new TileEntityReverberatoryFurnaceSlave();
        }
        return null;
    }
}
