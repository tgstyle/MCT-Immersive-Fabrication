package mctmods.immersivefabrication.client.models;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.immersiveconvergence.api.block.ICBlockFence;
import com.immersiveconvergence.api.block.ICBlockStairs;
import com.immersiveconvergence.api.block.ICItemBase;
import com.immersiveconvergence.api.client.ICFluidStateMapper;
import com.immersiveconvergence.api.client.ICModels;
import com.immersiveconvergence.api.client.ICObjParts;
import com.immersiveconvergence.api.client.split.SplitModelHandler;
import com.immersiveconvergence.api.fluid.ICBlockFluid;
import com.immersiveconvergence.api.wires.fittings.ICBlockFitting;
import com.immersiveconvergence.client.ICModelSupport;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.blocks.metal.structure.StructureBlock;
import mctmods.immersivefabrication.common.tileentities.TileEntityFluidPipe;
import mctmods.immersivefabrication.common.util.StoneMultiblocks;
import mctmods.immersivefabrication.core.registration.IFabBlocks;
import mctmods.immersivefabrication.core.registration.IFabFluids;
import mctmods.immersivefabrication.core.util.IFabContext;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.IRegistry;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.model.ForgeBlockStateV1;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.client.model.obj.OBJLoader;
import net.minecraftforge.common.model.IModelState;
import net.minecraftforge.common.model.TRSRTransformation;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import javax.annotation.Nullable;
import javax.vecmath.Vector3f;

@EventBusSubscriber(modid = ImmersiveFabrication.MODID, value = Side.CLIENT)
public final class IFabModels {

    static final int IRON_TINT = 0xFF9EA2A6;
    private static final String PUMP_ACTIVE_TEXTURE = ImmersiveFabrication.MODID + ":blocks/industrial_pump_active";
    private static final String REVERBERATORY_ACTIVE_TEXTURE = ImmersiveFabrication.MODID + ":multiblock/stone/reverberatory_furnace_active";
    private static final String TAR_STILL_ACTIVE_TEXTURE = ImmersiveFabrication.MODID + ":multiblock/stone/tar_still_active";
    private static final String TAR_STILL_DOOR = ICObjParts.part("door");
    private static final String COLLOIDAL_MIXER_ARM = ICObjParts.part("arm");
    private static final String CUBE_ACTIVE = ICObjParts.part("active");
    private static final String COKE_OVEN_BODY = ICObjParts.part("body");
    private static final String COKE_OVEN_DOOR = ICObjParts.BODY;
    private static final String COKE_OVEN_MATERIAL = "#m_a6288e9a-453c-caf4-fa9b-7895b1409db1";
    private static final String COKE_OVEN_ACTIVE_TEXTURE = ImmersiveFabrication.MODID + ":multiblock/stone/coke_oven_active";
    private static final String REVERBERATORY_DOOR = ICObjParts.part("door");
    private static final String REVERBERATORY_DOOR_ACTIVE = ICObjParts.part("door_active");
    private static final ImmutableSet<String> PUMP_SHAFT = ImmutableSet.of(ICObjParts.part("shaft"));
    private static final ImmutableSet<String> PUMP_MOTOR = ImmutableSet.of(ICObjParts.part("motor"), CUBE_ACTIVE);

    private IFabModels() {}

    @SubscribeEvent public static void registerModels(ModelRegistryEvent event) {
        OBJLoader.INSTANCE.addDomain(ImmersiveFabrication.MODID);
        for (Block block : IFabContext.BLOCKS) {
            if (block instanceof ICBlockFence) { ICModelSupport.registerFence((ICBlockFence<?>)block); }
            else if (block instanceof ICBlockFitting) { registerFitting(block); }
            else if (block instanceof ICBlockStairs) { ModelLoader.setCustomModelResourceLocation(Item.getItemFromBlock(block), 0, new ModelResourceLocation(new ResourceLocation(ImmersiveFabrication.MODID, IFabBlocks.registryNameOf(block)), "inventory")); }
            else { ICModelSupport.registerMetaBlock(block, block.getRegistryName(), Item.getItemFromBlock(block)); }
        }
        for (Item item : IFabContext.ITEMS) { if (item instanceof ICItemBase) { ICModelSupport.registerSubItemModels((ICItemBase)item, ImmersiveFabrication.MODID); } }
        IFabMetalTint.registerModels();
        for (ICBlockFluid fluid : IFabFluids.BLOCKS) { ICFluidStateMapper.register(ImmersiveFabrication.MODID, fluid, fluid.getFluid()); }
        ModelLoader.setCustomModelResourceLocation(Item.getItemFromBlock(IFabBlocks.treatedLog), 0, new ModelResourceLocation(Objects.requireNonNull(IFabBlocks.treatedLog.getRegistryName()), "inventory"));
        ModelLoader.setCustomModelResourceLocation(Item.getItemFromBlock(IFabBlocks.steelLadder), 0, new ModelResourceLocation(Objects.requireNonNull(IFabBlocks.steelLadder.getRegistryName()), "inventory"));
    }

    private static void registerFitting(Block block) {
        String name = Objects.requireNonNull(block.getRegistryName()).getPath();
        ICModels.registerConnectorForRender(name, new ResourceLocation(ImmersiveFabrication.MODID, "block/fitting/" + name + ".obj"));
        if (name.equals("transformer_hv")) { ICModels.registerConnectorForRender(name + "_slave", new ResourceLocation(ImmersiveFabrication.MODID, "block/empty")); }
        ICModelSupport.registerMetaBlock(block, block.getRegistryName(), Item.getItemFromBlock(block));
    }

    @SubscribeEvent public static void bakePipe(ModelBakeEvent event) {
        IModelState transforms = ForgeBlockStateV1.Transforms.get("forge:default-block").orElse(TRSRTransformation.identity());
        IModel model = ICObjParts.obj(new ResourceLocation(ImmersiveFabrication.MODID, "block/metal_device/fluid_pipe.obj"));
        FluidPipeShapes shapes = new FluidPipeShapes();
        List<List<BakedQuad>> quads = new ArrayList<>();
        IBakedModel item = null;
        for (int i = 0; i < shapes.parts.size(); i++) {
            Set<String> visible = shapes.parts.get(i);
            TRSRTransformation rotation = shapes.transforms.get(i);
            IModelState state = part -> !part.isPresent() ? Optional.of(rotation) : part.get() instanceof ItemCameraTransforms.TransformType ? transforms.apply(part) : ICObjParts.hidden(part.get(), visible);
            IBakedModel baked = model.bake(state, DefaultVertexFormats.ITEM, ModelLoader.defaultTextureGetter());
            if (i == shapes.bake[TileEntityFluidPipe.DEFAULT_SHAPE]) { item = baked; }
            for (EnumFacing side : EnumFacing.VALUES) { quads.add(tinted(baked.getQuads(null, side, 0))); }
            quads.add(tinted(baked.getQuads(null, null, 0)));
        }
        IBakedModel pipe = new FluidPipeBakedModel(Objects.requireNonNull(item), quads, shapes.bake);
        ResourceLocation name = Objects.requireNonNull(IFabBlocks.structure.getRegistryName());
        event.getModelRegistry().putObject(new ModelResourceLocation(name, "boolean0=false,facing=north,type=fluid_pipe"), pipe);
        event.getModelRegistry().putObject(new ModelResourceLocation(name, "inventory,type=fluid_pipe"), pipe);
    }

    @SubscribeEvent(priority = EventPriority.HIGH) public static void bakeCokeOven(ModelBakeEvent event) {
        IModel model = bakeMultiblock(event, IFabBlocks.stoneMultiblock, "block/multiblock/stone/coke_oven/coke_oven.obj", "stone_multiblock_coke_oven", ImmutableSet.of(COKE_OVEN_BODY), ImmutableMap.of(COKE_OVEN_MATERIAL, COKE_OVEN_ACTIVE_TEXTURE));
        event.getModelRegistry().putObject(cokeOvenDoor(false), ICObjParts.bake(model, COKE_OVEN_DOOR, part -> Optional.empty()));
        event.getModelRegistry().putObject(cokeOvenDoor(true), ICObjParts.bake(model.retexture(ImmutableMap.of(COKE_OVEN_MATERIAL, COKE_OVEN_ACTIVE_TEXTURE)), COKE_OVEN_DOOR, part -> Optional.empty()));
    }

    @SubscribeEvent(priority = EventPriority.HIGH) public static void bakeTarStill(ModelBakeEvent event) {
        IModel model = bakeMultiblock(event, IFabBlocks.stoneMultiblock, "block/multiblock/stone/tar_still/tar_still.obj", "stone_multiblock_tar_still", ImmutableSet.of(ICObjParts.BODY, CUBE_ACTIVE), ImmutableMap.of("#cube_active", TAR_STILL_ACTIVE_TEXTURE));
        event.getModelRegistry().putObject(tarStillDoor(), ICObjParts.bake(model, TAR_STILL_DOOR, part -> Optional.empty()));
    }

    @SubscribeEvent(priority = EventPriority.HIGH) public static void bakeReverberatoryFurnace(ModelBakeEvent event) {
        IModel model = bakeMultiblock(event, IFabBlocks.stoneMultiblock, "block/multiblock/stone/reverberatory_furnace/reverberatory_furnace.obj", "stone_multiblock_reverberatory_furnace", ImmutableSet.of(ICObjParts.BODY, CUBE_ACTIVE), ImmutableMap.of("#cube_active", REVERBERATORY_ACTIVE_TEXTURE));
        Set<String> door = ImmutableSet.of(REVERBERATORY_DOOR, REVERBERATORY_DOOR_ACTIVE);
        event.getModelRegistry().putObject(reverberatoryDoor(false), bakeParts(model, door, part -> Optional.empty()));
        event.getModelRegistry().putObject(reverberatoryDoor(true), bakeParts(model.retexture(ImmutableMap.of("#cube_door_active", REVERBERATORY_ACTIVE_TEXTURE)), door, part -> Optional.empty()));
    }

    @SubscribeEvent(priority = EventPriority.HIGH) public static void bakeColloidalMixer(ModelBakeEvent event) {
        IModel model = bakeMultiblock(event, IFabBlocks.metalMultiblock, "block/multiblock/metal/colloidal_mixer/colloidal_mixer.obj", "metal_multiblock_colloidal_mixer", ImmutableSet.of(ICObjParts.BODY), ImmutableMap.of());
        event.getModelRegistry().putObject(colloidalMixerArm(), ICObjParts.bake(model, COLLOIDAL_MIXER_ARM, part -> Optional.empty()));
    }

    private static IBakedModel bakeParts(IModel model, Set<String> parts, IModelState rest) { return model.bake(ICObjParts.only(parts, rest), DefaultVertexFormats.ITEM, ModelLoader.defaultTextureGetter()); }

    private static IModel bakeMultiblock(ModelBakeEvent event, Block block, String objPath, String blockstate, Set<String> parts, Map<String, String> activeTextures) {
        IModel model = ICObjParts.obj(new ResourceLocation(ImmersiveFabrication.MODID, objPath));
        IModel lit = activeTextures.isEmpty() ? model : model.retexture(ImmutableMap.copyOf(activeTextures));
        ResourceLocation name = Objects.requireNonNull(block.getRegistryName());
        IRegistry<ModelResourceLocation, IBakedModel> registry = event.getModelRegistry();
        Map<List<Object>, IBakedModel> bodies = new HashMap<>();
        for (ModelResourceLocation key : new ArrayList<>(registry.getKeys())) {
            String variant = key.getVariant();
            if (!key.getNamespace().equals(name.getNamespace()) || !key.getPath().equals(blockstate) || !"false".equals(SplitModelHandler.variantValue(variant, "_0multiblockslave"))) { continue; }
            String facingName = SplitModelHandler.variantValue(variant, "facing");
            EnumFacing facing = facingName == null ? null : EnumFacing.byName(facingName);
            if (facing == null) { continue; }
            float rotation = StoneMultiblocks.yRotation(facing);
            IModel body = "true".equals(SplitModelHandler.variantValue(variant, "boolean1")) ? lit : model;
            registry.putObject(key, bodies.computeIfAbsent(Arrays.asList(rotation, body), id -> bakeParts(body, parts, ICObjParts.moved(TRSRTransformation.blockCenterToCorner(new TRSRTransformation(null, TRSRTransformation.quatFromXYZDegrees(new Vector3f(0.0F, rotation, 0.0F)), null, null))))));
        }
        return model;
    }

    private static ModelResourceLocation colloidalMixerArm() { return new ModelResourceLocation(Objects.requireNonNull(IFabBlocks.metalMultiblock.getRegistryName()), "inventory,type=colloidal_mixer_arm"); }

    public static List<BakedQuad> colloidalMixerArmQuads() { return Minecraft.getMinecraft().getRenderItem().getItemModelMesher().getModelManager().getModel(colloidalMixerArm()).getQuads(null, null, 0L); }

    private static ModelResourceLocation cokeOvenDoor(boolean active) { return new ModelResourceLocation(Objects.requireNonNull(IFabBlocks.stoneMultiblock.getRegistryName()), "inventory,type=coke_oven_door" + (active ? "_active" : "")); }

    private static ModelResourceLocation tarStillDoor() { return new ModelResourceLocation(Objects.requireNonNull(IFabBlocks.stoneMultiblock.getRegistryName()), "inventory,type=tar_still_door"); }

    public static List<BakedQuad> tarStillDoorQuads() { return Minecraft.getMinecraft().getRenderItem().getItemModelMesher().getModelManager().getModel(tarStillDoor()).getQuads(null, null, 0L); }

    private static ModelResourceLocation reverberatoryDoor(boolean active) { return new ModelResourceLocation(Objects.requireNonNull(IFabBlocks.stoneMultiblock.getRegistryName()), "inventory,type=reverberatory_furnace_door" + (active ? "_active" : "")); }

    public static List<BakedQuad> reverberatoryDoorQuads(boolean active) { return Minecraft.getMinecraft().getRenderItem().getItemModelMesher().getModelManager().getModel(reverberatoryDoor(active)).getQuads(null, null, 0L); }

    public static List<BakedQuad> cokeOvenDoorQuads(boolean active) { return Minecraft.getMinecraft().getRenderItem().getItemModelMesher().getModelManager().getModel(cokeOvenDoor(active)).getQuads(null, null, 0L); }

    @SubscribeEvent public static void bakePump(ModelBakeEvent event) {
        IModel model = ICObjParts.obj(new ResourceLocation(ImmersiveFabrication.MODID, "block/metal_device/industrial_pump_top.obj"));
        Function<ResourceLocation, TextureAtlasSprite> getter = ModelLoader.defaultTextureGetter();
        IBakedModel base = ICObjParts.bake(ICObjParts.obj(new ResourceLocation(ImmersiveFabrication.MODID, "block/metal_device/industrial_pump.obj")), ICObjParts.BODY, part -> Optional.empty());
        ResourceLocation name = Objects.requireNonNull(IFabBlocks.structure.getRegistryName());
        IModel lit = model.retexture(ImmutableMap.of("#cube_active", PUMP_ACTIVE_TEXTURE));
        event.getModelRegistry().putObject(pumpShaft(), bakePumpPart(model, PUMP_SHAFT, EnumFacing.NORTH));
        for (boolean active : new boolean[] {false, true}) {
            for (EnumFacing facing : EnumFacing.HORIZONTALS) { event.getModelRegistry().putObject(new ModelResourceLocation(name, "boolean0=" + active + ",facing=" + facing.getName() + ",type=industrial_pump_top"), bakePumpPart(active ? lit : model, PUMP_MOTOR, facing)); }
        }
        event.getModelRegistry().putObject(new ModelResourceLocation(name, "boolean0=false,facing=north,type=industrial_pump"), new PumpBaseBakedModel(base, getter));
    }

    private static IBakedModel bakePumpPart(IModel model, Set<String> parts, EnumFacing facing) {
        IModelState rest = ICObjParts.moved(TRSRTransformation.blockCenterToCorner(new TRSRTransformation(null, TRSRTransformation.quatFromXYZDegrees(new Vector3f(0.0F, StoneMultiblocks.yRotation(facing), 0.0F)), null, null)));
        return bakeParts(model, parts, rest);
    }

    private static ModelResourceLocation pumpShaft() { return new ModelResourceLocation(Objects.requireNonNull(IFabBlocks.structure.getRegistryName()), "inventory,type=industrial_pump_shaft"); }

    public static List<BakedQuad> pumpShaftQuads() { return Minecraft.getMinecraft().getRenderItem().getItemModelMesher().getModelManager().getModel(pumpShaft()).getQuads(null, null, 0L); }

    private static List<BakedQuad> tinted(List<BakedQuad> source) {
        ImmutableList.Builder<BakedQuad> out = ImmutableList.builder();
        for (BakedQuad quad : source) { out.add(new BakedQuad(quad.getVertexData(), 0, quad.getFace(), quad.getSprite(), quad.shouldApplyDiffuseLighting(), quad.getFormat())); }
        return out.build();
    }

    @SubscribeEvent public static void pumpSprites(TextureStitchEvent.Pre event) { PumpBaseBakedModel.registerSprites(event.getMap()); }

    @SubscribeEvent public static void blockColors(ColorHandlerEvent.Block event) { event.getBlockColors().registerBlockColorHandler((state, world, pos, tint) -> blockColor(state), IFabBlocks.structure); }

    @SubscribeEvent public static void itemColors(ColorHandlerEvent.Item event) {
        event.getItemColors().registerItemColorHandler((stack, tint) -> itemColor(stack), IFabBlocks.structure);
        IFabMetalTint.registerColors(event.getItemColors());
    }

    private static int blockColor(IBlockState state) {
        if (!(state instanceof IExtendedBlockState)) { return IRON_TINT; }
        Integer meta = ((IExtendedBlockState)state).getValue(StructureBlock.COLOR);
        return tint(meta == null ? null : EnumDyeColor.byMetadata(meta));
    }

    private static int itemColor(ItemStack stack) { return tint(TileEntityFluidPipe.stackColor(stack)); }

    private static int tint(@Nullable EnumDyeColor dye) { return dye == null ? IRON_TINT : 0xFF000000 | mix(dye.getColorValue(), 16) << 16 | mix(dye.getColorValue(), 8) << 8 | mix(dye.getColorValue(), 0); }

    private static int mix(int rgb, int shift) { return ((rgb >> shift & 0xFF) + (IRON_TINT >> shift & 0xFF)) / 2; }

    private static final class FluidPipeShapes {
        static final int KEYS = 256;
        private static final int[] CANONICAL = {1, 5, 13, 37, 15, 45, 47};
        private static final String[][] GROUPS = {{"cube_stopper", "cube_con_yMin"}, {"cube_curve", "cube_con_yMin", "cube_con_zMin"}, {"cube_tcross", "cube_con_yMin", "cube_con_zMin", "cube_con_zMax"}, {"cube_tcurve", "cube_con_yMin", "cube_con_zMin", "cube_con_xMax"}, {"cube_cross", "cube_con_yMin", "cube_con_yMax", "cube_con_zMin", "cube_con_zMax"}, {"cube_tcross2", "cube_con_yMin", "cube_con_zMin", "cube_con_zMax", "cube_con_xMax"}, {"cube_tcross3", "cube_con_yMin", "cube_con_yMax", "cube_con_zMin", "cube_con_zMax", "cube_con_xMax"}};
        private static final String[] CON = {"cube_con_yMin", "cube_con_yMax", "cube_con_zMin", "cube_con_zMax", "cube_con_xMin", "cube_con_xMax"};
        private static final String[] STRAIGHT = {"cube_pipe_y", "cube_pipe_z", "cube_pipe_x"};
        final List<Set<String>> parts = new ArrayList<>();
        final List<TRSRTransformation> transforms = new ArrayList<>();
        final int[] bake = new int[KEYS];
        private final List<int[]> faces = new ArrayList<>();
        private final List<TRSRTransformation> rotations = new ArrayList<>();

        FluidPipeShapes() {
            collectRotations();
            for (int key = 0; key < KEYS; key++) {
                int mask = key & 63;
                int axis = mask == 3 ? 0 : mask == 12 ? 1 : mask == 48 ? 2 : -1;
                if (key >= 64 && axis < 0) {
                    bake[key] = bake[mask];
                    continue;
                }
                bake[key] = parts.size();
                if (axis >= 0) { add(straight(axis, key), 0); }
                else if (mask == 0) { add(ImmutableSet.of("cube"), 0); }
                else if (mask == 63) { add(ImmutableSet.copyOf(CON), 0); }
                else { addRotated(mask); }
            }
        }

        private static Set<String> straight(int axis, int key) {
            ImmutableSet.Builder<String> set = ImmutableSet.builder();
            set.add(STRAIGHT[axis]);
            if ((key & 64) != 0) { set.add(CON[axis * 2]); }
            if ((key & 128) != 0) { set.add(CON[axis * 2 + 1]); }
            return set.build();
        }

        private void addRotated(int mask) {
            for (int entry = 0; entry < CANONICAL.length; entry++) {
                if (Integer.bitCount(CANONICAL[entry]) != Integer.bitCount(mask)) { continue; }
                for (int r = 0; r < faces.size(); r++) {
                    if (map(faces.get(r), CANONICAL[entry]) == mask) {
                        add(ImmutableSet.copyOf(GROUPS[entry]), r);
                        return;
                    }
                }
            }
            throw new IllegalStateException("no pipe shape for mask " + mask);
        }

        private void add(Set<String> visible, int rotation) {
            parts.add(visible);
            transforms.add(rotations.get(rotation));
        }

        private static int map(int[] perm, int mask) {
            int out = 0;
            for (int f = 0; f < 6; f++) { if ((mask >> f & 1) != 0) { out |= 1 << perm[f]; } }
            return out;
        }

        private void collectRotations() {
            Set<Integer> seen = new HashSet<>();
            for (int x = 0; x < 4; x++) {
                for (int y = 0; y < 4; y++) {
                    for (int z = 0; z < 4; z++) {
                        TRSRTransformation turn = new TRSRTransformation(null, TRSRTransformation.quatFromXYZDegrees(new Vector3f(x * 90, y * 90, z * 90)), null, null);
                        int[] perm = new int[6];
                        int code = 0;
                        for (EnumFacing f : EnumFacing.VALUES) {
                            perm[f.getIndex()] = turn.rotate(f).getIndex();
                            code = code * 6 + perm[f.getIndex()];
                        }
                        if (!seen.add(code)) { continue; }
                        faces.add(perm);
                        rotations.add(TRSRTransformation.blockCenterToCorner(turn));
                    }
                }
            }
        }
    }
}
