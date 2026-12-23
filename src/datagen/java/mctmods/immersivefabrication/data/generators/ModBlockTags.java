package mctmods.immersivefabrication.data.generators;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.blocks.metal.types.CladdingType;
import mctmods.immersivefabrication.common.blocks.metal.types.MetalDecorationType;
import mctmods.immersivefabrication.common.blocks.metal.types.MetalFenceType;
import mctmods.immersivefabrication.common.blocks.metal.types.OreType;
import mctmods.immersivefabrication.common.blocks.metal.types.ScaffoldingType;
import mctmods.immersivefabrication.common.blocks.metal.types.StorageType;
import mctmods.immersivefabrication.common.blocks.stone.types.ConcreteType;
import mctmods.immersivefabrication.common.blocks.stone.types.StoneDecorationType;
import mctmods.immersivefabrication.common.blocks.wooden.types.TreatedWoodType;
import mctmods.immersivefabrication.common.util.IFabBlockType;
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
    private static final OreType[] NEEDS_IRON_ORES = {OreType.LEAD, OreType.SILVER, OreType.NICKEL, OreType.URANIUM};
    private static final StorageType[] NEEDS_IRON_STORAGE = {StorageType.LEAD, StorageType.SILVER, StorageType.NICKEL, StorageType.URANIUM, StorageType.CONSTANTAN, StorageType.STEEL};
    private static final String[] MACHINES = {"fluid_pipe", "fluid_placer", "heating_element", "industrial_pump", "steel_ladder"};

    public ModBlockTags(PackOutput output, CompletableFuture<Provider> lookupProvider, ExistingFileHelper existingFileHelper) { super(output, lookupProvider, ImmersiveFabrication.MODID, existingFileHelper); }

    private static TagKey<Block> key(String namespace, String path) { return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(namespace, path)); }

    private static String[] join(String[]... parts) { return Arrays.stream(parts).flatMap(Arrays::stream).toArray(String[]::new); }

    private static String[] map(String[] ids, Function<String, String> mapper) { return Arrays.stream(ids).map(mapper).toArray(String[]::new); }

    private static String[] flat(String[] ids, Function<String, Stream<String>> mapper) { return Arrays.stream(ids).flatMap(mapper).toArray(String[]::new); }

    private static String[] suffixed(String[] ids, String suffix) { return map(ids, id -> id + suffix); }

    private static String[] withVariants(String[] ids) { return flat(ids, id -> Stream.of(id, id + "_slab", id + "_stairs")); }

    private static String[] scaffoldingIds(MetalFenceType metal) { return BlockTypes.ids(BlockTypes.scaffoldings(metal)); }

    private static String[] scaffoldingIds() { return BlockTypes.ids(ScaffoldingType.values()); }

    private static String[] frame(MetalFenceType metal) { return join(new String[]{metal.id()}, withVariants(scaffoldingIds(metal))); }

    private static String[] treatedWood() { return BlockTypes.ids(TreatedWoodType.values()); }

    private static String[] claddings() { return BlockTypes.ids(CladdingType.values()); }

    private static String[] oreBlocks(OreType... ores) { return Arrays.stream(ores).flatMap(ore -> Stream.of(ore.id(), ore.deepslateId(), ore.rawBlockId())).toArray(String[]::new); }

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

    private void child(IntrinsicTagAppender<Block> parent, String path, String... ids) {
        blocks(key("forge", path), ids);
        parent.addTag(key("forge", path));
    }

    private void parent(String path, String[] children, Function<String, String[]> blocksOf) {
        IntrinsicTagAppender<Block> parent = tag(key("forge", path));
        for (String child : children) { child(parent, path + "/" + child, blocksOf.apply(child)); }
    }

    private <T extends IFabBlockType> void parent(String path, T[] types, Function<T, String[]> blocksOf) {
        IntrinsicTagAppender<Block> parent = tag(key("forge", path));
        for (T type : types) { child(parent, path + "/" + BlockTypes.bare(type), blocksOf.apply(type)); }
    }

    private void addForge() {
        parent("fences", new String[]{"steel", "aluminum", "wooden"}, name -> new String[]{(name.equals("wooden") ? "treated_wood" : name) + "_fence"});
        parent("ores", OreType.values(), ore -> new String[]{ore.id(), ore.deepslateId()});
        parent("sheetmetals", CladdingType.values(), cladding -> new String[]{cladding.id()});
        String[] storage = join(BlockTypes.bare(StorageType.values()), map(BlockTypes.bare(OreType.values()), metal -> "raw_" + metal), new String[]{"coal_coke"});
        parent("storage_blocks", storage, name -> new String[]{name + "_block"});
        blocks(key("forge", "treated_wood"), treatedWood());
        blocks(key("forge", "treated_wood_slab"), suffixed(treatedWood(), "_slab"));
    }

    private void addImmersiveEngineering() {
        for (MetalFenceType metal : MetalFenceType.values()) { blocks(key("immersiveengineering", "scaffoldings/" + BlockTypes.bare(metal)), scaffoldingIds(metal)); }
    }

    private void addMinecraft() {
        String[] concretes = BlockTypes.ids(ConcreteType.values());
        String[] bricks = BlockTypes.ids(BlockTypes.bricks());
        blocks(BlockTags.CLIMBABLE, join(scaffoldingIds(), new String[]{"steel_ladder"}));
        blocks(BlockTags.FENCES, "steel_fence", "aluminum_fence", "treated_wood_fence");
        blocks(BlockTags.LOGS, "treated_log");
        blocks(BlockTags.WOODEN_FENCES, "treated_wood_fence");
        blocks(BlockTags.WOODEN_SLABS, suffixed(treatedWood(), "_slab"));
        blocks(BlockTags.WOODEN_STAIRS, suffixed(treatedWood(), "_stairs"));
        blocks(BlockTags.SLABS, join(suffixed(claddings(), "_slab"), suffixed(scaffoldingIds(), "_slab"), suffixed(concretes, "_slab"), suffixed(bricks, "_slab"), suffixed(treatedWood(), "_slab")));
        blocks(BlockTags.STAIRS, join(suffixed(scaffoldingIds(), "_stairs"), suffixed(concretes, "_stairs"), suffixed(treatedWood(), "_stairs")));
        blocks(BlockTags.MINEABLE_WITH_AXE, join(withVariants(treatedWood()), new String[]{"treated_wood_fence", "treated_log"}));
        blocks(BlockTags.NEEDS_STONE_TOOL, join(new String[]{StorageType.ALUMINUM.id()}, oreBlocks(OreType.ALUMINUM)));
        blocks(BlockTags.NEEDS_IRON_TOOL, join(BlockTypes.ids(NEEDS_IRON_STORAGE), oreBlocks(NEEDS_IRON_ORES)));
        String[] cladding = flat(claddings(), id -> Stream.of(id, id + "_slab"));
        String[] pickaxe = join(BlockTypes.ids(StorageType.values()), oreBlocks(OreType.values()), cladding, BlockTypes.ids(MetalDecorationType.values()), frame(MetalFenceType.STEEL), frame(MetalFenceType.ALUMINUM), withVariants(concretes), BlockTypes.ids(StoneDecorationType.values()), suffixed(bricks, "_slab"), MACHINES);
        IntrinsicTagAppender<Block> appender = blocks(BlockTags.MINEABLE_WITH_PICKAXE, pickaxe);
        appender.add(IFabMultiblocks.COKE_OVEN.block().get());
        appender.add(IFabMultiblocks.TAR_STILL.block().get());
        appender.add(IFabMultiblocks.REVERBERATORY.block().get());
        appender.add(IFabMultiblocks.COLLOIDAL_MIXER.block().get());
        for (String id : IFabBlocks.WIRES.keySet()) { appender.addOptional(ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, id)); }
    }
}
