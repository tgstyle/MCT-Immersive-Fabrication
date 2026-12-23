package mctmods.immersivefabrication.data.generators;

import com.immersiveconvergence.api.block.ModProperties;
import com.immersiveconvergence.api.wires.fittings.ICPlatedFittingBlock;

import com.immersiveconvergence.api.fluid.FluidEntry;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.blocks.metal.structure.HeatingElementBlock;
import mctmods.immersivefabrication.common.blocks.metal.structure.IndustrialPumpBlock;
import mctmods.immersivefabrication.common.blocks.plant.flax.FlaxBlock;
import mctmods.immersivefabrication.common.blocks.plant.flax.FlaxBlock.FlaxStage;
import mctmods.immersivefabrication.common.blocks.metal.types.CladdingType;
import mctmods.immersivefabrication.common.blocks.metal.types.MetalDecorationType;
import mctmods.immersivefabrication.common.blocks.metal.types.MetalFenceType;
import mctmods.immersivefabrication.common.blocks.metal.types.OreType;
import mctmods.immersivefabrication.common.blocks.metal.types.ScaffoldingType;
import mctmods.immersivefabrication.common.blocks.metal.types.StorageType;
import mctmods.immersivefabrication.common.blocks.stone.types.ConcreteType;
import mctmods.immersivefabrication.common.blocks.wooden.types.TreatedWoodType;
import mctmods.immersivefabrication.core.registration.IFabBlocks;
import mctmods.immersivefabrication.core.registration.IFabFluids;
import mctmods.immersivefabrication.core.registration.IFabMultiblocks;

import java.util.Objects;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraftforge.client.model.generators.BlockModelBuilder;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ConfiguredModel;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.client.model.generators.MultiPartBlockStateBuilder;
import net.minecraftforge.client.model.generators.VariantBlockStateBuilder.PartialBlockstate;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;

public class ModBlockState extends BlockStateProvider {
    public ModBlockState(PackOutput output, ExistingFileHelper helper) { super(output, ImmersiveFabrication.MODID, helper); }

    private static Block block(String id) { return Objects.requireNonNull(IFabBlocks.ENTRIES.containsKey(id) ? IFabBlocks.ENTRIES.get(id) : IFabBlocks.WIRES.get(id), id).get(); }

    private ResourceLocation tex(String path) { return modLoc("block/" + path); }

    private ModelFile existing(String name) { return models().getExistingFile(modLoc("block/" + name)); }

    private static int[] fitting(Direction direction) { return switch (direction) { case DOWN -> new int[]{0, 0}; case UP -> new int[]{180, 0}; case NORTH -> new int[]{90, 180}; case SOUTH -> new int[]{90, 0}; case WEST -> new int[]{90, 90}; case EAST -> new int[]{90, 270}; }; }

    private static int[] heater(Direction direction) { return switch (direction) { case NORTH -> new int[]{0, 0}; case EAST -> new int[]{0, 90}; case SOUTH -> new int[]{0, 180}; case WEST -> new int[]{0, 270}; case UP -> new int[]{270, 0}; case DOWN -> new int[]{90, 0}; }; }

    private static int[] transformer(Direction direction) { return switch (direction) { case WEST -> new int[]{0, 90}; case NORTH -> new int[]{0, 180}; case EAST -> new int[]{0, 270}; default -> new int[]{0, 0}; }; }

    private static void place(PartialBlockstate state, ModelFile model, int[] rotation) { state.modelForState().modelFile(model).rotationX(rotation[0]).rotationY(rotation[1]).addModel(); }

    private static BlockModelBuilder cutout(BlockModelBuilder model) { return model.renderType("minecraft:cutout"); }

    private void cube(String id, String texture) { simpleBlock(block(id), models().cubeAll(id, tex(texture))); }

    private void column(String id, String side, String end) { simpleBlock(block(id), models().cubeColumn(id, tex(side), tex(end))); }

    private void slabs(String id, ModelFile base, ResourceLocation side, ResourceLocation end) {
        ModelFile bottom = models().slab(id + "_slab", side, side, end);
        ModelFile top = models().slabTop(id + "_slab_top", side, side, end);
        slabBlock((SlabBlock) block(id + "_slab"), bottom, top, base);
    }

    private void stairs(String id, ResourceLocation side, ResourceLocation end) {
        ModelFile straight = models().stairs(id + "_stairs", side, side, end);
        ModelFile inner = models().stairsInner(id + "_stairs_inner", side, side, end);
        ModelFile outer = models().stairsOuter(id + "_stairs_outer", side, side, end);
        stairsBlock((StairBlock) block(id + "_stairs"), straight, inner, outer);
    }

    private void family(String id, String texture, boolean withStairs) {
        ModelFile base = models().cubeAll(id, tex(texture));
        simpleBlock(block(id), base);
        slabs(id, base, tex(texture), tex(texture));
        if (withStairs) { stairs(id, tex(texture), tex(texture)); }
    }

    private ModelFile scaffoldingModel(String name, String parent, String metal, String infix, String shape) {
        String prefix = "metal/scaffolding_" + metal + infix;
        BlockModelBuilder model = models().withExistingParent(name, modLoc("block/" + parent));
        model.texture("side", tex("metal/scaffolding_" + metal)).texture("particle", tex("metal/scaffolding_" + metal));
        model.texture("top", tex(prefix + "_top")).texture("bottom", tex(prefix + "_bottom"));
        if (shape != null) { model.texture("step", tex(prefix + "_stairs" + shape + "_top")).texture("step_bottom", tex(prefix + "_stairs" + shape + "_bottom")); }
        return cutout(model);
    }

    private void scaffolding(String metal, ScaffoldingType scaffolding) {
        String id = scaffolding.id();
        String type = BlockTypes.bare(scaffolding).substring(metal.length() + 1);
        String infix = type.equals("standard") ? "" : "_" + type.substring(0, type.indexOf('_'));
        ModelFile base = scaffoldingModel(id, "scaffolding", metal, infix, null);
        simpleBlock(block(id), base);
        slabBlock((SlabBlock) block(id + "_slab"), scaffoldingModel(id + "_slab", "scaffolding_slab", metal, infix, null), scaffoldingModel(id + "_slab_top", "scaffolding_slab_top", metal, infix, null), base);
        ModelFile straight = scaffoldingModel(id + "_stairs", "scaffolding_stairs", metal, infix, "");
        ModelFile inner = scaffoldingModel(id + "_stairs_inner", "scaffolding_stairs_inner", metal, infix, "_inner");
        ModelFile outer = scaffoldingModel(id + "_stairs_outer", "scaffolding_stairs_outer", metal, infix, "_outer");
        stairsBlock((StairBlock) block(id + "_stairs"), straight, inner, outer);
    }

    private void fence(String id, String texture) {
        ResourceLocation texturePath = tex(texture);
        ModelFile post = models().fencePost(id + "_post", texturePath);
        ModelFile side = models().withExistingParent(id + "_side", modLoc("block/fence_side")).texture("texture", texturePath);
        models().fenceInventory(id + "_inventory", texturePath);
        MultiPartBlockStateBuilder builder = getMultipartBuilder(block(id));
        builder.part().modelFile(post).addModel().end();
        BooleanProperty[] sides = {BlockStateProperties.NORTH, BlockStateProperties.EAST, BlockStateProperties.SOUTH, BlockStateProperties.WEST};
        for (int i = 0; i < sides.length; i++) { builder.part().modelFile(side).rotationY(i * 90).uvLock(true).addModel().condition(sides[i], true); }
    }

    private void fittings(String id) {
        ModelFile plated = existing(id);
        ModelFile bare = existing(id + "_noplate");
        for (Direction direction : Direction.values()) {
            place(getVariantBuilder(block(id)).partialState().with(BlockStateProperties.FACING, direction).with(ICPlatedFittingBlock.PLATE, true), plated, fitting(direction));
            place(getVariantBuilder(block(id)).partialState().with(BlockStateProperties.FACING, direction).with(ICPlatedFittingBlock.PLATE, false), bare, fitting(direction));
        }
    }

    private void anchor() {
        for (Direction direction : Direction.values()) { place(getVariantBuilder(block("anchor")).partialState().with(BlockStateProperties.FACING, direction), existing("anchor"), fitting(direction)); }
    }

    private void transformers() {
        for (String id : new String[]{"transformer", "transformer_hv"}) {
            for (Direction direction : Direction.values()) { place(getVariantBuilder(block(id)).partialState().with(BlockStateProperties.FACING, direction), existing(id), transformer(direction)); }
        }
    }

    private void heatingElement() {
        for (boolean active : new boolean[]{false, true}) {
            ModelFile model = existing(active ? "heating_element_active" : "heating_element");
            for (Direction direction : Direction.values()) { place(getVariantBuilder(block("heating_element")).partialState().with(HeatingElementBlock.ACTIVE, active).with(HeatingElementBlock.FACING, direction), model, heater(direction)); }
        }
    }

    private void industrialPump() {
        getVariantBuilder(block("industrial_pump")).partialState().with(IndustrialPumpBlock.HALF, DoubleBlockHalf.LOWER).modelForState().modelFile(existing("industrial_pump_lower")).addModel();
        for (boolean active : new boolean[]{false, true}) {
            ModelFile model = existing(active ? "industrial_pump_active" : "industrial_pump");
            for (Direction facing : Direction.Plane.HORIZONTAL) { getVariantBuilder(block("industrial_pump")).partialState().with(IndustrialPumpBlock.HALF, DoubleBlockHalf.UPPER).with(IndustrialPumpBlock.ACTIVE, active).with(IndustrialPumpBlock.FACING, facing).modelForState().modelFile(model).rotationY((int) ((facing.toYRot() + 180) % 360)).addModel(); }
        }
    }

    private void flax() {
        for (FlaxStage stage : FlaxStage.values()) {
            String name = "flax_" + stage.getSerializedName();
            ModelFile model = cutout(models().crop(name, tex("flax/" + stage.getSerializedName())));
            getVariantBuilder(IFabBlocks.FLAX.get()).partialState().with(FlaxBlock.TYPE, stage).modelForState().modelFile(model).addModel();
        }
    }

    private void treatedLog() {
        ResourceLocation side = tex("wooden/treated_log");
        ResourceLocation end = tex("wooden/treated_log_top");
        ModelFile upright = models().cubeColumn("treated_log", side, end);
        ModelFile lying = models().cubeColumnHorizontal("treated_log_horizontal", side, end);
        getVariantBuilder(block("treated_log")).partialState().with(BlockStateProperties.AXIS, Direction.Axis.Y).modelForState().modelFile(upright).addModel().partialState().with(BlockStateProperties.AXIS, Direction.Axis.X).modelForState().modelFile(lying).rotationX(90).rotationY(90).addModel().partialState().with(BlockStateProperties.AXIS, Direction.Axis.Z).modelForState().modelFile(lying).rotationX(90).addModel();
    }

    private void metals() {
        for (StorageType storage : StorageType.values()) {
            if (storage == StorageType.URANIUM) { column(storage.id(), "metal/uranium_side", "metal/uranium_top"); }
            else { cube(storage.id(), "metal/" + BlockTypes.bare(storage)); }
        }
        for (OreType ore : OreType.values()) {
            String metal = BlockTypes.bare(ore);
            cube(ore.id(), "metal/ore_" + metal);
            cube(ore.deepslateId(), "metal/deepslate_ore_" + metal);
            cube(ore.rawBlockId(), "metal/raw_block_" + metal);
        }
        for (CladdingType cladding : CladdingType.values()) { family(cladding.id(), "metal/cladding_" + BlockTypes.bare(cladding), false); }
    }

    private void machines() {
        for (MetalDecorationType type : MetalDecorationType.values()) {
            if (type == MetalDecorationType.COIL_ACSR) { column(type.id(), "metal/coil_acsr_side", "metal/coil_acsr_top"); }
            else { cube(type.id(), "metal/" + type.id()); }
        }
        cube("fluid_placer", "metal/fluid_placer_side_none");
        simpleBlock(block("fluid_pipe"), existing("fluid_pipe"));
        heatingElement();
        industrialPump();
        steelLadder();
    }

    private void steelLadder() {
        ModelFile model = cutout(models().withExistingParent("steel_ladder", mcLoc("block/ladder")).texture("particle", tex("metal/steel_ladder")).texture("texture", tex("metal/steel_ladder")));
        horizontalBlock(block("steel_ladder"), model);
    }

    private void stone() {
        for (ConcreteType concrete : ConcreteType.values()) { family(concrete.id(), "stone/" + concrete.id(), true); }
        family("coke_brick", "stone/cokebrick", false);
        family("blast_brick", "stone/blastbrick", false);
        family("blast_brick_reinforced", "stone/blastbrick_reinforced", false);
        family("alloy_brick", "stone/alloybrick", false);
        cube("alloy_brick_reinforced", "stone/alloybrick_reinforced");
        cube("coal_coke_block", "coke");
    }

    private void frames() {
        for (MetalFenceType fence : MetalFenceType.values()) {
            String metal = BlockTypes.bare(fence);
            fence(fence.id(), "metal/" + metal);
            for (ScaffoldingType type : BlockTypes.scaffoldings(fence)) { scaffolding(metal, type); }
        }
    }

    private void wood() {
        for (TreatedWoodType style : TreatedWoodType.values()) { family(style.id(), "wooden/" + style.id(), true); }
        fence("treated_wood_fence", "wooden/" + TreatedWoodType.HORIZONTAL.id());
        treatedLog();
    }

    private void wires() {
        for (String id : new String[]{"terminal_lv", "insulator_lv", "terminal_mv", "insulator_mv", "terminal_hv", "insulator_hv"}) { fittings(id); }
        anchor();
        transformers();
    }

    private void multiblock(Block block, String kind, String name) {
        ModelFile body = existing(name);
        ModelFile active = block.defaultBlockState().hasProperty(ModProperties.ACTIVE) ? existing(name + "_active") : body;
        ModelFile empty = models().getBuilder(name + "_empty").texture("particle", modLoc("multiblock/" + kind + "/" + name));
        getVariantBuilder(block).forAllStates(state -> {
            if (state.getValue(ModProperties.MULTIBLOCKSLAVE)) { return ConfiguredModel.builder().modelFile(empty).build(); }
            ModelFile shown = state.hasProperty(ModProperties.ACTIVE) && state.getValue(ModProperties.ACTIVE) ? active : body;
            return ConfiguredModel.builder().modelFile(shown).rotationY((int) ((state.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot() + 180) % 360)).build();
        });
    }

    private void fluids() {
        for (FluidEntry entry : IFabFluids.ENTRIES) { simpleBlock(entry.getBlock(), existing(Objects.requireNonNull(ForgeRegistries.BLOCKS.getKey(entry.getBlock())).getPath())); }
    }

    @Override protected void registerStatesAndModels() {
        metals();
        machines();
        stone();
        frames();
        wood();
        wires();
        flax();
        multiblock(IFabMultiblocks.COKE_OVEN.block().get(), "stone", "coke_oven");
        multiblock(IFabMultiblocks.TAR_STILL.block().get(), "stone", "tar_still");
        multiblock(IFabMultiblocks.REVERBERATORY.block().get(), "stone", "reverberatory_furnace");
        multiblock(IFabMultiblocks.COLLOIDAL_MIXER.block().get(), "metal", "colloidal_mixer");
        fluids();
    }
}
