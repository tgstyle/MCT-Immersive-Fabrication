package mctmods.immersivefabrication.data.generators;

import mctmods.immersivefabrication.common.blocks.metal.types.MetalFenceType;
import mctmods.immersivefabrication.common.blocks.metal.types.ScaffoldingType;
import mctmods.immersivefabrication.common.blocks.stone.types.StoneDecorationType;
import mctmods.immersivefabrication.common.util.IFabBlockType;

import java.util.Arrays;
import java.util.Locale;

public final class BlockTypes {
    private BlockTypes() {}

    public static String bare(IFabBlockType type) { return type.name().toLowerCase(Locale.ROOT); }

    public static String[] bare(IFabBlockType[] types) { return Arrays.stream(types).map(BlockTypes::bare).toArray(String[]::new); }

    public static String[] ids(IFabBlockType[] types) { return Arrays.stream(types).map(IFabBlockType::id).toArray(String[]::new); }

    public static StoneDecorationType[] bricks() { return new StoneDecorationType[]{StoneDecorationType.COKE_BRICK, StoneDecorationType.BLAST_BRICK, StoneDecorationType.BLAST_BRICK_REINFORCED, StoneDecorationType.ALLOY_BRICK}; }

    public static ScaffoldingType[] scaffoldings(MetalFenceType metal) { return Arrays.stream(ScaffoldingType.values()).filter(type -> bare(type).startsWith(bare(metal) + "_")).toArray(ScaffoldingType[]::new); }
}
