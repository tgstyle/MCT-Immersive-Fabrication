package mctmods.immersivefabrication.common.blocks.metal.structure;

import mctmods.immersivefabrication.common.blocks.metal.MetalProperties;

import net.minecraft.world.level.block.LadderBlock;

public class SteelLadderBlock extends LadderBlock {
    public SteelLadderBlock() { super(MetalProperties.ladder()); }
}
