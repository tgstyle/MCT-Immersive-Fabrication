package mctmods.immersivefabrication.core.config;

import com.immersiveconvergence.api.ICMods;

import mctmods.immersivefabrication.ImmersiveFabrication;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public final class IFabCommonConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue WIRES_WITH_IE;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> PUMP_SOURCES;
    public static final ForgeConfigSpec.IntValue PUMP_KEEP_MIN_SOURCES;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> ORE_DIMENSIONS;
    public static final ForgeConfigSpec.BooleanValue ORE_RETROGEN;
    public static final ForgeConfigSpec.ConfigValue<String> ORE_RETROGEN_KEY;
    public static final ForgeConfigSpec.IntValue ORE_RETROGEN_PER_TICK;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> REVERBERATORY_FURNACE_ALLOW;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> REVERBERATORY_FURNACE_DENY;
    private static final String FILE = ImmersiveFabrication.MODID + "-common.toml";
    private static final String WIRES_PATH = "wires.enable_with_immersive_engineering";

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("wires");
        WIRES_WITH_IE = builder.comment("Add the wires, terminals, insulators, anchors and transformers when Immersive Engineering is installed. Without Immersive Engineering they are always added. Requires a restart.").define("enable_with_immersive_engineering", false);
        builder.pop();
        builder.push("pump");
        PUMP_SOURCES = builder.comment("What the Industrial Pump does with each fluid source it pumps: the block id of the fluid, then = and either keep or a block id. keep leaves the source, a block id replaces it (minecraft:air removes it), * covers fluids not listed, and a fluid with no entry and no * is not pumped.").defineListAllowEmpty("pump_sources", List.of("minecraft:water=keep", "minecraft:lava=minecraft:cobblestone"), entry -> entry instanceof String);
        PUMP_KEEP_MIN_SOURCES = builder.comment("How many of its four horizontal neighbors must be sources of the same fluid before the Industrial Pump draws from a kept source.").defineInRange("pump_keep_min_sources", 1, 0, 4);
        builder.pop();
        builder.push("ores");
        ORE_DIMENSIONS = builder.comment("Dimension ids the Immersive Fabrication ores generate and retrogenerate in.").defineListAllowEmpty("ore_dimensions", List.of("minecraft:overworld"), entry -> entry instanceof String);
        ORE_RETROGEN = builder.comment("Chunks that were saved without the retrogeneration key get the ores added when they load.").define("ore_retrogen", false);
        ORE_RETROGEN_KEY = builder.comment("The retrogeneration key saved in each chunk. Change it to retrogenerate every chunk again.").define("ore_retrogen_key", "DEFAULT");
        ORE_RETROGEN_PER_TICK = builder.comment("How many chunks are retrogenerated per world tick in each dimension.").defineInRange("ore_retrogen_per_tick", 2, 1, 64);
        builder.pop();
        builder.push("reverberatory");
        REVERBERATORY_FURNACE_ALLOW = builder.comment("Game furnace recipes the Reverberatory Furnace also smelts in Furnace mode. A recipe is taken when its input or its result matches an entry here and neither matches an entry of furnace_deny. Entries: #namespace:tag or namespace:item.").defineListAllowEmpty("furnace_allow", List.of("#forge:glass"), entry -> entry instanceof String);
        REVERBERATORY_FURNACE_DENY = builder.comment("Game furnace recipes left out of Furnace mode, even when furnace_allow takes them. Same entries as furnace_allow.").defineListAllowEmpty("furnace_deny", List.of("#forge:nuggets"), entry -> entry instanceof String);
        builder.pop();
        SPEC = builder.build();
    }

    private IFabCommonConfig() {}

    public static boolean wires() { return !ICMods.immersiveEngineering() || ICMods.earlyBoolean(FILE, WIRES_PATH, false); }
}
