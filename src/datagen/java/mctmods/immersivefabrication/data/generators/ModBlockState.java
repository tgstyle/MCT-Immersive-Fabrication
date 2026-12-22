package mctmods.immersivefabrication.data.generators;

import com.immersiveconvergence.api.fluid.FluidEntry;
import com.immersiveconvergence.api.multiblock.blocks.MultiblockRegistration;
import com.immersiveconvergence.api.wires.fittings.ICPlatedFittingBlock;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.blocks.metal.structure.HeatingElementBlock;
import mctmods.immersivefabrication.common.blocks.metal.structure.IndustrialPumpBlock;
import mctmods.immersivefabrication.common.blocks.plant.flax.FlaxBlock;
import mctmods.immersivefabrication.common.blocks.plant.flax.FlaxBlock.FlaxStage;
import mctmods.immersivefabrication.core.registration.IFabBlocks;
import mctmods.immersivefabrication.core.registration.IFabFluids;
import mctmods.immersivefabrication.core.registration.IFabMultiblocks;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import net.neoforged.neoforge.client.model.generators.VariantBlockStateBuilder.PartialBlockstate;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.Objects;

public class ModBlockState extends BlockStateProvider {
    public ModBlockState(PackOutput output, ExistingFileHelper helper) { super(output, ImmersiveFabrication.MODID, helper); }

    private static Block block(String id) { return Objects.requireNonNull(IFabBlocks.ALL.containsKey(id) ? IFabBlocks.ALL.get(id) : IFabBlocks.WIRES.get(id), id).get(); }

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

    private void brick(String id, String texture) {
        ModelFile base = models().cubeAll(id, tex(texture));
        simpleBlock(block(id), base);
        slabs(id, base, tex(texture), tex(texture));
    }

    private ModelFile scaffoldingModel(String name, String parent, String metal, String infix, String shape) {
        String prefix = "metal/scaffolding_" + metal + infix;
        BlockModelBuilder model = models().withExistingParent(name, modLoc("block/" + parent));
        model.texture("side", tex("metal/scaffolding_" + metal)).texture("particle", tex("metal/scaffolding_" + metal));
        model.texture("top", tex(prefix + "_top")).texture("bottom", tex(prefix + "_bottom"));
        if (shape != null) { model.texture("step", tex(prefix + "_stairs" + shape + "_top")).texture("step_bottom", tex(prefix + "_stairs" + shape + "_bottom")); }
        return cutout(model);
    }

    private void scaffolding(String metal, String type) {
        String id = metal + "_scaffolding_" + type;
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
            for (Direction facing : Direction.Plane.HORIZONTAL) { getVariantBuilder(block("industrial_pump")).partialState().with(IndustrialPumpBlock.HALF, DoubleBlockHalf.UPPER).with(IndustrialPumpBlock.ACTIVE, active).with(IndustrialPumpBlock.FACING, facing).modelForState().modelFile(model).rotationY((int) (facing.toYRot() + 180.0F) % 360).addModel(); }
        }
    }

    private void steelLadder() {
        ModelFile model = cutout(models().withExistingParent("steel_ladder", mcLoc("block/ladder")).texture("particle", tex("metal/steel_ladder")).texture("texture", tex("metal/steel_ladder")));
        getVariantBuilder(block("steel_ladder")).forAllStatesExcept(state -> ConfiguredModel.builder().modelFile(model).rotationY((int) (state.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot() + 180.0F) % 360).build(), BlockStateProperties.WATERLOGGED);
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
        for (String metal : TagNames.STORAGE_METALS) {
            if (metal.equals("uranium")) { column("uranium_block", "metal/uranium_side", "metal/uranium_top"); } else { cube(metal + "_block", "metal/" + metal); }
        }
        for (String metal : TagNames.ORE_METALS) {
            cube(metal + "_ore", "metal/ore_" + metal);
            cube("deepslate_" + metal + "_ore", "metal/deepslate_ore_" + metal);
            cube("raw_" + metal + "_block", "metal/raw_block_" + metal);
        }
        for (String metal : TagNames.CLADDING_METALS) { family(metal + "_cladding", "metal/cladding_" + metal, false); }
    }

    private void machines() {
        for (String name : TagNames.ENGINEERING) {
            if (name.equals("coil_acsr")) { column(name, "metal/coil_acsr_side", "metal/coil_acsr_top"); } else { cube(name, "metal/" + name); }
        }
        cube("fluid_placer", "metal/fluid_placer_side_none");
        simpleBlock(block("fluid_pipe"), existing("fluid_pipe"));
        heatingElement();
        industrialPump();
        steelLadder();
    }

    private void stone() {
        for (String name : TagNames.CONCRETES) { family(name, "stone/" + name, true); }
        brick("coke_brick", "stone/cokebrick");
        brick("blast_brick", "stone/blastbrick");
        brick("blast_brick_reinforced", "stone/blastbrick_reinforced");
        brick("alloy_brick", "stone/alloybrick");
        cube("alloy_brick_reinforced", "stone/alloybrick_reinforced");
        cube("coal_coke_block", "coke");
    }

    private void frames() {
        for (String metal : TagNames.FRAME_METALS) {
            fence(metal + "_fence", "metal/" + metal);
            for (String type : TagNames.SCAFFOLDING_TYPES) { scaffolding(metal, type); }
        }
    }

    private void wood() {
        for (String style : TagNames.TREATED_WOOD) { family("treated_wood_" + style, "wooden/treated_wood_" + style, true); }
        fence("treated_wood_fence", "wooden/treated_wood_horizontal");
        treatedLog();
    }

    private void wires() {
        for (String id : new String[]{"terminal_lv", "insulator_lv", "terminal_mv", "insulator_mv", "terminal_hv", "insulator_hv"}) { fittings(id); }
        anchor();
        transformers();
    }

    private void multiblock(MultiblockRegistration<?> registration, String kind, String name) {
        ModelFile body = existing(name);
        ModelFile empty = models().getBuilder(name + "_empty").texture("particle", modLoc("multiblock/" + kind + "/" + name));
        Block block = registration.block().get();
        BooleanProperty slave = (BooleanProperty) Objects.requireNonNull(block.getStateDefinition().getProperty("multiblockslave"));
        DirectionProperty facing = (DirectionProperty) Objects.requireNonNull(block.getStateDefinition().getProperty("facing"));
        BooleanProperty active = (BooleanProperty) block.getStateDefinition().getProperty("active");
        ModelFile lit = active == null ? body : existing(name + "_active");
        getVariantBuilder(block).forAllStates(state -> {
            if (state.getValue(slave)) { return ConfiguredModel.builder().modelFile(empty).build(); }
            return ConfiguredModel.builder().modelFile(active != null && state.getValue(active) ? lit : body).rotationY(((int) state.getValue(facing).toYRot() + 180) % 360).build();
        });
    }

    private void fluids() {
        for (FluidEntry entry : IFabFluids.ENTRIES) { simpleBlock(entry.getBlock(), existing(BuiltInRegistries.BLOCK.getKey(entry.getBlock()).getPath())); }
    }

    @Override protected void registerStatesAndModels() {
        metals();
        machines();
        stone();
        frames();
        wood();
        wires();
        flax();
        multiblock(IFabMultiblocks.COKE_OVEN, "stone", "coke_oven");
        multiblock(IFabMultiblocks.TAR_STILL, "stone", "tar_still");
        multiblock(IFabMultiblocks.REVERBERATORY, "stone", "reverberatory_furnace");
        multiblock(IFabMultiblocks.COLLOIDAL_MIXER, "metal", "colloidal_mixer");
        fluids();
    }
}
