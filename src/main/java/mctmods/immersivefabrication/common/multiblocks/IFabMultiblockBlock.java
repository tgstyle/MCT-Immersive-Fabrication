package mctmods.immersivefabrication.common.multiblocks;

import mctmods.immersivefabrication.core.util.IFabContext;

import com.immersiveconvergence.api.block.ICBlockBase.IBlockEnum;
import com.immersiveconvergence.api.block.ICBlockMultiblock;
import com.immersiveconvergence.api.block.ICItemBlockBase;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import javax.annotation.Nonnull;

public abstract class IFabMultiblockBlock<E extends Enum<E> & IBlockEnum> extends ICBlockMultiblock<E> {

    protected IFabMultiblockBlock(String name, Material material, PropertyEnum<E> type, float hardness, float resistance, Object... properties) {
        super(IFabContext.CONTEXT, name, material, type, ICItemBlockBase.class, properties);
        setHardness(hardness);
        setResistance(resistance);
        setAllNotNormalBlock();
        lightOpacity = 0;
    }

    @Override public boolean useCustomStateMapper() { return true; }

    @Override @Nonnull public String getCustomStateMapping(int meta, boolean itemBlock) { return enumValues[meta].getName(); }
}
