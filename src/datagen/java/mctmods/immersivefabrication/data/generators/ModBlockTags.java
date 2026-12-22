package mctmods.immersivefabrication.data.generators;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.util.IFabBlockNames;
import mctmods.immersivefabrication.core.registration.IFabBlocks;
import mctmods.immersivefabrication.core.registration.IFabMultiblocks;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import javax.annotation.Nonnull;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Stream;

public class ModBlockTags extends BlockTagsProvider {
    private static final String[] ALUMINUM = {"aluminum"};
    private static final String[] NEEDS_IRON_METALS = {"lead", "silver", "nickel", "uranium"};
    private static final String[] NEEDS_IRON_STORAGE = {"lead", "silver", "nickel", "uranium", "constantan", "steel"};
    private static final String[] MACHINES = {"fluid_pipe", "fluid_placer", "heating_element", "industrial_pump", "steel_ladder"};
    private static final String[] BRICKS = {"coke_brick", "blast_brick", "blast_brick_reinforced", "alloy_brick", "alloy_brick_reinforced", "coal_coke_block"};

    public ModBlockTags(PackOutput output, CompletableFuture<Provider> lookupProvider, ExistingFileHelper existingFileHelper) { super(output, lookupProvider, ImmersiveFabrication.MODID, existingFileHelper); }

    private static TagKey<Block> key(String namespace, String path) { return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(namespace, path)); }

    private static String[] join(String[]... parts) { return Arrays.stream(parts).flatMap(Arrays::stream).toArray(String[]::new); }

    private static String[] map(String[] ids, Function<String, String> mapper) { return Arrays.stream(ids).map(mapper).toArray(String[]::new); }

    private static String[] flat(String[] ids, Function<String, Stream<String>> mapper) { return Arrays.stream(ids).flatMap(mapper).toArray(String[]::new); }

    private static String[] suffixed(String[] ids, String suffix) { return map(ids, id -> id + suffix); }

    private static String[] withVariants(String[] ids) { return flat(ids, id -> Stream.of(id, id + "_slab", id + "_stairs")); }

    private static String[] scaffoldings(String metal) { return map(IFabBlockNames.SCAFFOLDING_TYPES, type -> metal + "_scaffolding_" + type); }

    private static String[] scaffoldings() { return join(scaffoldings("steel"), scaffoldings("aluminum")); }

    private static String[] frame(String metal) { return join(new String[]{metal + "_fence"}, withVariants(scaffoldings(metal))); }

    private static String[] treatedWood() { return map(IFabBlockNames.TREATED_WOOD, style -> "treated_wood_" + style); }

    private static String[] claddings() { return suffixed(IFabBlockNames.CLADDING_METALS, "_cladding"); }

    private static String[] oreBlocks(String[] metals) { return flat(metals, metal -> Stream.of(metal + "_ore", "deepslate_" + metal + "_ore", "raw_" + metal + "_block")); }

    private IntrinsicTagAppender<Block> blocks(TagKey<Block> tag, String... ids) {
        IntrinsicTagAppender<Block> appender = tag(tag);
        for (String id : ids) { appender.add(Objects.requireNonNull(IFabBlocks.ENTRIES.get(id), id).get()); }
        return appender;
    }

    @Override protected void addTags(@Nonnull Provider provider) {
        addForge();
        addImmersiveEngineering();
        addMinecraft();
    }

    private void parent(String path, String[] children, Function<String, String[]> blocksOf) {
        IntrinsicTagAppender<Block> parent = tag(key("forge", path));
        for (String child : children) {
            blocks(key("forge", path + "/" + child), blocksOf.apply(child));
            parent.addTag(key("forge", path + "/" + child));
        }
    }

    private void addForge() {
        parent("fences", new String[]{"steel", "aluminum", "wooden"}, name -> new String[]{(name.equals("wooden") ? "treated_wood" : name) + "_fence"});
        parent("ores", IFabBlockNames.ORE_METALS, metal -> new String[]{metal + "_ore", "deepslate_" + metal + "_ore"});
        parent("sheetmetals", IFabBlockNames.CLADDING_METALS, metal -> new String[]{metal + "_cladding"});
        String[] storage = join(IFabBlockNames.STORAGE_METALS, map(IFabBlockNames.ORE_METALS, metal -> "raw_" + metal), new String[]{"coal_coke"});
        parent("storage_blocks", storage, name -> new String[]{name + "_block"});
        blocks(key("forge", "treated_wood"), treatedWood());
        blocks(key("forge", "treated_wood_slab"), suffixed(treatedWood(), "_slab"));
    }

    private void addImmersiveEngineering() {
        for (String metal : IFabBlockNames.FRAME_METALS) { blocks(key("immersiveengineering", "scaffoldings/" + metal), scaffoldings(metal)); }
    }

    private void addMinecraft() {
        blocks(BlockTags.CLIMBABLE, join(scaffoldings(), new String[]{"steel_ladder"}));
        blocks(BlockTags.FENCES, "steel_fence", "aluminum_fence", "treated_wood_fence");
        blocks(BlockTags.LOGS, "treated_log");
        blocks(BlockTags.WOODEN_FENCES, "treated_wood_fence");
        blocks(BlockTags.WOODEN_SLABS, suffixed(treatedWood(), "_slab"));
        blocks(BlockTags.WOODEN_STAIRS, suffixed(treatedWood(), "_stairs"));
        blocks(BlockTags.SLABS, join(suffixed(claddings(), "_slab"), suffixed(scaffoldings(), "_slab"), suffixed(IFabBlockNames.CONCRETES, "_slab"), suffixed(IFabBlockNames.BRICKS, "_slab"), suffixed(treatedWood(), "_slab")));
        blocks(BlockTags.STAIRS, join(suffixed(scaffoldings(), "_stairs"), suffixed(IFabBlockNames.CONCRETES, "_stairs"), suffixed(treatedWood(), "_stairs")));
        blocks(BlockTags.MINEABLE_WITH_AXE, join(withVariants(treatedWood()), new String[]{"treated_wood_fence", "treated_log"}));
        blocks(BlockTags.NEEDS_STONE_TOOL, join(new String[]{"aluminum_block"}, oreBlocks(ALUMINUM)));
        blocks(BlockTags.NEEDS_IRON_TOOL, join(suffixed(NEEDS_IRON_STORAGE, "_block"), oreBlocks(NEEDS_IRON_METALS)));
        String[] cladding = flat(claddings(), id -> Stream.of(id, id + "_slab"));
        String[] pickaxe = join(suffixed(IFabBlockNames.STORAGE_METALS, "_block"), oreBlocks(IFabBlockNames.ORE_METALS), cladding, IFabBlockNames.ENGINEERING, frame("steel"), frame("aluminum"), withVariants(IFabBlockNames.CONCRETES), BRICKS, suffixed(IFabBlockNames.BRICKS, "_slab"), MACHINES);
        IntrinsicTagAppender<Block> appender = blocks(BlockTags.MINEABLE_WITH_PICKAXE, pickaxe);
        appender.add(IFabMultiblocks.COKE_OVEN.block().get());
        appender.add(IFabMultiblocks.TAR_STILL.block().get());
        appender.add(IFabMultiblocks.REVERBERATORY.block().get());
        appender.add(IFabMultiblocks.COLLOIDAL_MIXER.block().get());
        for (String id : IFabBlocks.WIRES.keySet()) { appender.addOptional(ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, id)); }
    }
}
