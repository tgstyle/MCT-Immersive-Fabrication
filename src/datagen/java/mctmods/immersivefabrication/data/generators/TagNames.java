package mctmods.immersivefabrication.data.generators;

import mctmods.immersivefabrication.common.blocks.metal.types.CladdingType;
import mctmods.immersivefabrication.common.blocks.metal.types.OreType;
import mctmods.immersivefabrication.common.blocks.metal.types.StorageType;
import mctmods.immersivefabrication.common.blocks.wooden.types.TreatedWoodType;
import mctmods.immersivefabrication.common.util.IFabBlockType;
import mctmods.immersivefabrication.common.util.IFabItemNames;

import java.util.Arrays;
import java.util.Locale;

public final class TagNames {
    public static final String[] STORAGE_METALS = names(StorageType.values());
    public static final String[] ORE_METALS = names(OreType.values());
    public static final String[] CLADDING_METALS = names(CladdingType.values());
    public static final String[] FRAME_METALS = {"steel", "aluminum"};
    public static final String[] SCAFFOLDING_TYPES = {"standard", "grate_top", "wooden_top"};
    public static final String[] CONCRETES = {"concrete", "flaxcrete"};
    public static final String[] TREATED_WOOD = Arrays.stream(TreatedWoodType.values()).map(type -> type.name().toLowerCase(Locale.ROOT)).toArray(String[]::new);
    public static final String[] ENGINEERING = {"coil_acsr", "generator", "radiator", "heavy_fabrication", "light_fabrication", "redstone_fabrication"};
    public static final String[] INGOTS = IFabItemNames.INGOTS;
    public static final String[] NUGGETS = IFabItemNames.NUGGETS;
    public static final String[] DUSTS = IFabItemNames.DUSTS;
    public static final String[] PLATES = IFabItemNames.PLATES;
    public static final String[] RODS = Arrays.stream(IFabItemNames.RODS).filter(metal -> !metal.equals("treated")).toArray(String[]::new);
    public static final String[] GEARS = IFabItemNames.GEARS;
    public static final String[] RAW_ORES = Arrays.stream(ORE_METALS).map(metal -> "raw_" + metal).toArray(String[]::new);

    private TagNames() {}

    private static String[] names(IFabBlockType[] types) { return Arrays.stream(types).map(type -> type.name().toLowerCase(Locale.ROOT)).toArray(String[]::new); }
}
