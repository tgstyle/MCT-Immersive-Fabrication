package mctmods.immersivefabrication.common.blocks.metal.ladder;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.core.util.IFabContext;

import net.minecraft.block.BlockLadder;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;

import javax.annotation.Nonnull;

public class SteelLadderBlock extends BlockLadder {
    public SteelLadderBlock() {
        setRegistryName(ImmersiveFabrication.MODID, "steel_ladder");
        setTranslationKey(ImmersiveFabrication.MODID + ".steel_ladder");
        setCreativeTab(IFabContext.CONTEXT.creativeTab);
        setSoundType(SoundType.METAL);
    }

    @SuppressWarnings("deprecation")
    @Override @Nonnull public Material getMaterial(@Nonnull IBlockState state) { return Material.IRON; }
}
