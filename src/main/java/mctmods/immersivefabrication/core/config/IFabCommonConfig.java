package mctmods.immersivefabrication.core.config;

import com.immersiveconvergence.api.ICMods;

import mctmods.immersivefabrication.ImmersiveFabrication;

import net.minecraftforge.common.config.Config;

@Config(modid = ImmersiveFabrication.MODID, name = "mct_immersivefabrication")
public class IFabCommonConfig {
    public static Wires wires = new Wires();
    public static Pump pump = new Pump();
    public static Ores ores = new Ores();
    public static Reverberatory reverberatory = new Reverberatory();

    public static class Wires {
        @Config.Comment({"Add the wires, terminals, insulators, anchors and transformers when Immersive Engineering is installed [Default=false]. Without Immersive Engineering they are always added."})
        @Config.RequiresMcRestart
        public boolean enableWithImmersiveEngineering = false;
    }

    public static class Pump {
        @Config.Comment({"What the Industrial Pump does with each fluid source it pumps: the block id of the fluid, then = and either keep or a block id. keep leaves the source, a block id replaces it (minecraft:air removes it), * covers fluids not listed, and a fluid with no entry and no * is not pumped."})
        public String[] pump_sources = {"minecraft:water=keep", "minecraft:lava=minecraft:cobblestone"};
        @Config.Comment({"How many of its four horizontal neighbors must be sources of the same fluid before the Industrial Pump draws from a kept source [Default=1]"})
        @Config.RangeInt(min = 0, max = 4)
        public int pump_keep_min_sources = 1;
    }

    public static class Ores {
        @Config.Comment({"Dimension ids the Immersive Fabrication ores generate and retrogenerate in [Default=0, the overworld]"})
        public int[] ore_dimensions = {0};
        @Config.Comment({"Chunks that were saved without the retrogeneration key get the ores added when they load [Default=false]"})
        public boolean ore_retrogen = false;
        @Config.Comment({"The retrogeneration key saved in each chunk. Change it to retrogenerate every chunk again [Default=DEFAULT]"})
        public String ore_retrogen_key = "DEFAULT";
        @Config.Comment({"How many chunks are retrogenerated per world tick in each dimension [Default=2]"})
        @Config.RangeInt(min = 1, max = 64)
        public int ore_retrogen_per_tick = 2;
    }

    public static class Reverberatory {
        @Config.Comment({"Game furnace recipes the Reverberatory Furnace also smelts in Furnace mode. A recipe is taken when its input or its result matches an entry here and neither matches an entry of furnace_deny. Entries: ore:Name (one trailing * allowed, as in ore:ore*), modid:item or modid:item:meta [Default=ore:ore*, ore:dust*, ore:blockGlass*]"})
        public String[] furnace_allow = {"ore:ore*", "ore:dust*", "ore:blockGlass*"};
        @Config.Comment({"Game furnace recipes left out of Furnace mode, even when furnace_allow takes them. Same entries as furnace_allow [Default=ore:nugget*]"})
        public String[] furnace_deny = {"ore:nugget*"};
    }

    public static boolean wires() { return !ICMods.immersiveEngineering() || wires.enableWithImmersiveEngineering; }
}
