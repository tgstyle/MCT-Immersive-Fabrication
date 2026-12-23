package mctmods.immersivefabrication.core.registration;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.blocks.fittings.AnchorBlock;
import mctmods.immersivefabrication.common.blocks.fittings.InsulatorBlock;
import mctmods.immersivefabrication.common.blocks.fittings.TerminalBlock;
import mctmods.immersivefabrication.common.blocks.fittings.TransformerBlock;
import mctmods.immersivefabrication.common.blocks.metal.decoration.ScaffoldingBlock;
import mctmods.immersivefabrication.common.blocks.metal.ladder.SteelLadderBlock;
import mctmods.immersivefabrication.common.blocks.metal.structure.StructureBlock;
import mctmods.immersivefabrication.common.blocks.metal.types.CladdingType;
import mctmods.immersivefabrication.common.blocks.metal.types.MetalDecorationType;
import mctmods.immersivefabrication.common.blocks.metal.types.MetalFenceType;
import mctmods.immersivefabrication.common.blocks.metal.types.OreType;
import mctmods.immersivefabrication.common.blocks.metal.types.ScaffoldingType;
import mctmods.immersivefabrication.common.blocks.metal.types.StorageType;
import mctmods.immersivefabrication.common.blocks.metal.types.StructureType;
import mctmods.immersivefabrication.common.blocks.plant.flax.FlaxBlock;
import mctmods.immersivefabrication.common.blocks.stone.types.BrickType;
import mctmods.immersivefabrication.common.blocks.stone.types.ConcreteType;
import mctmods.immersivefabrication.common.blocks.stone.types.StoneDecorationType;
import mctmods.immersivefabrication.common.blocks.wooden.TreatedLogBlock;
import mctmods.immersivefabrication.common.blocks.wooden.types.TreatedFenceType;
import mctmods.immersivefabrication.common.blocks.wooden.types.TreatedWoodType;
import mctmods.immersivefabrication.common.multiblocks.metal.MetalMultiblockBlock;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblockBlock;
import mctmods.immersivefabrication.common.tileentities.TileEntityAnchor;
import mctmods.immersivefabrication.common.tileentities.TileEntityCokeOvenMaster;
import mctmods.immersivefabrication.common.tileentities.TileEntityCokeOvenSlave;
import mctmods.immersivefabrication.common.tileentities.TileEntityColloidalMixerMaster;
import mctmods.immersivefabrication.common.tileentities.TileEntityColloidalMixerSlave;
import mctmods.immersivefabrication.common.tileentities.TileEntityFluidPipe;
import mctmods.immersivefabrication.common.tileentities.TileEntityHeatingElement;
import mctmods.immersivefabrication.common.tileentities.TileEntityIndustrialPump;
import mctmods.immersivefabrication.common.tileentities.TileEntityInsulatorHv;
import mctmods.immersivefabrication.common.tileentities.TileEntityInsulatorLv;
import mctmods.immersivefabrication.common.tileentities.TileEntityInsulatorMv;
import mctmods.immersivefabrication.common.tileentities.TileEntityReverberatoryFurnaceMaster;
import mctmods.immersivefabrication.common.tileentities.TileEntityReverberatoryFurnaceSlave;
import mctmods.immersivefabrication.common.tileentities.TileEntityTarStillMaster;
import mctmods.immersivefabrication.common.tileentities.TileEntityTarStillSlave;
import mctmods.immersivefabrication.common.tileentities.TileEntityTerminalHv;
import mctmods.immersivefabrication.common.tileentities.TileEntityTerminalLv;
import mctmods.immersivefabrication.common.tileentities.TileEntityTerminalMv;
import mctmods.immersivefabrication.common.tileentities.TileEntityTransformer;
import mctmods.immersivefabrication.common.tileentities.TileEntityTransformerHv;
import mctmods.immersivefabrication.core.config.IFabCommonConfig;
import mctmods.immersivefabrication.core.util.IFabContext;

import com.immersiveconvergence.api.block.ICBlockBase;
import com.immersiveconvergence.api.block.ICBlockBase.IBlockEnum;
import com.immersiveconvergence.api.block.ICBlockFence;
import com.immersiveconvergence.api.block.ICBlockStairs;
import com.immersiveconvergence.api.block.ICItemBlockBase;
import com.immersiveconvergence.api.block.ICSlabFamily;
import com.immersiveconvergence.api.wires.fittings.ICFittingType;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = ImmersiveFabrication.MODID)
public final class IFabBlocks {
    public static ICBlockBase<StorageType> storage;
    public static ICBlockBase<CladdingType> cladding;
    public static ICSlabFamily<CladdingType> claddingSlab;
    public static ICBlockBase<OreType> ore;
    public static ICBlockBase<MetalDecorationType> metalDecoration;
    public static ICBlockFence<MetalFenceType> metalFence;
    public static ScaffoldingBlock scaffolding;
    public static ICSlabFamily<ScaffoldingType> scaffoldingSlab;
    public static final List<ICBlockStairs> scaffoldingStairs = new ArrayList<>();
    public static ICBlockBase<StoneDecorationType> stoneDecoration;
    public static ICSlabFamily<BrickType> brickSlab;
    public static ICBlockBase<ConcreteType> concrete;
    public static ICSlabFamily<ConcreteType> concreteSlab;
    public static final List<ICBlockStairs> concreteStairs = new ArrayList<>();
    public static ICBlockBase<TreatedWoodType> treatedWood;
    public static ICSlabFamily<TreatedWoodType> treatedWoodSlab;
    public static final List<ICBlockStairs> treatedWoodStairs = new ArrayList<>();
    public static ICBlockFence<TreatedFenceType> treatedWoodFence;
    public static TreatedLogBlock treatedLog;
    public static ICBlockBase<StructureType> structure;
    public static StoneMultiblockBlock stoneMultiblock;
    public static MetalMultiblockBlock metalMultiblock;
    public static FlaxBlock flax;
    public static SteelLadderBlock steelLadder;
    public static TerminalBlock terminalLv;
    public static InsulatorBlock insulatorLv;
    public static TerminalBlock terminalMv;
    public static InsulatorBlock insulatorMv;
    public static TerminalBlock terminalHv;
    public static InsulatorBlock insulatorHv;
    public static AnchorBlock anchor;
    public static TransformerBlock transformer;
    public static TransformerBlock transformerHv;

    private IFabBlocks() {}

    public static void register() {
        storage = new ICBlockBase<>(IFabContext.CONTEXT, "storage", Material.IRON, PropertyEnum.create("type", StorageType.class), ICItemBlockBase.class);
        storage.setHardness(5.0F);
        storage.setResistance(10.0F);
        for (StorageType type : StorageType.values()) { storage.setHarvestLevel("pickaxe", type.harvestLevel, storage.getStateFromMeta(type.getMeta())); }
        cladding = new ICBlockBase<>(IFabContext.CONTEXT, "cladding", Material.IRON, PropertyEnum.create("type", CladdingType.class), ICItemBlockBase.class);
        claddingSlab = new ICSlabFamily<>(cladding, "cladding_slab");
        for (Block block : new Block[] {cladding, claddingSlab.slab}) { strength(block, 3.0F, 10.0F); }
        ore = new ICBlockBase<>(IFabContext.CONTEXT, "ore", Material.ROCK, PropertyEnum.create("type", OreType.class), ICItemBlockBase.class);
        ore.setHardness(3.0F);
        ore.setResistance(5.0F);
        for (OreType type : OreType.values()) { ore.setHarvestLevel("pickaxe", type.harvestLevel, ore.getStateFromMeta(type.getMeta())); }
        registerMetalDecoration();
        registerStoneDecoration();
        registerTreatedWood();
        structure = new StructureBlock();
        strength(structure, 3.0F, 15.0F);
        tile(TileEntityFluidPipe.class, "fluid_pipe");
        tile(TileEntityIndustrialPump.class, "industrial_pump");
        tile(TileEntityHeatingElement.class, "heating_element");
        stoneMultiblock = new StoneMultiblockBlock();
        tile(TileEntityCokeOvenSlave.class, "coke_oven_slave");
        tile(TileEntityCokeOvenMaster.class, "coke_oven");
        tile(TileEntityTarStillSlave.class, "tar_still_slave");
        tile(TileEntityTarStillMaster.class, "tar_still");
        tile(TileEntityReverberatoryFurnaceSlave.class, "reverberatory_furnace_slave");
        tile(TileEntityReverberatoryFurnaceMaster.class, "reverberatory_furnace");
        metalMultiblock = new MetalMultiblockBlock();
        tile(TileEntityColloidalMixerSlave.class, "colloidal_mixer_slave");
        tile(TileEntityColloidalMixerMaster.class, "colloidal_mixer");
        flax = new FlaxBlock();
        steelLadder = new SteelLadderBlock();
        strength(steelLadder, 3.0F, 15.0F);
        if (IFabCommonConfig.wires()) { registerWireBlocks(); }
    }

    private static void registerWireBlocks() {
        terminalLv = new TerminalBlock("terminal_lv", TileEntityTerminalLv::new);
        insulatorLv = new InsulatorBlock("insulator_lv", TileEntityInsulatorLv::new);
        terminalMv = new TerminalBlock("terminal_mv", TileEntityTerminalMv::new);
        insulatorMv = new InsulatorBlock("insulator_mv", TileEntityInsulatorMv::new);
        terminalHv = new TerminalBlock("terminal_hv", TileEntityTerminalHv::new);
        insulatorHv = new InsulatorBlock("insulator_hv", TileEntityInsulatorHv::new);
        insulatorHv.setMetaBlockLayer(ICFittingType.values()[0].getMeta(), BlockRenderLayer.SOLID, BlockRenderLayer.TRANSLUCENT);
        anchor = new AnchorBlock("anchor", TileEntityAnchor::new);
        transformer = new TransformerBlock("transformer", TileEntityTransformer::new, TileEntityTransformer.LAYOUT);
        transformerHv = new TransformerBlock("transformer_hv", TileEntityTransformerHv::new, TileEntityTransformerHv.LAYOUT);
    }

    private static void registerWireTiles() {
        tile(TileEntityTerminalLv.class, terminalLv);
        tile(TileEntityInsulatorLv.class, insulatorLv);
        tile(TileEntityTerminalMv.class, terminalMv);
        tile(TileEntityInsulatorMv.class, insulatorMv);
        tile(TileEntityTerminalHv.class, terminalHv);
        tile(TileEntityInsulatorHv.class, insulatorHv);
        tile(TileEntityAnchor.class, anchor);
        tile(TileEntityTransformer.class, transformer);
        tile(TileEntityTransformerHv.class, transformerHv);
    }

    private static void registerMetalDecoration() {
        metalDecoration = block("metal_decoration", Material.IRON, MetalDecorationType.class, 3.0F, 15.0F);
        metalFence = new ICBlockFence<>(IFabContext.CONTEXT, "metal_fence", Material.IRON, MetalFenceType.class);
        strength(metalFence, 3.0F, 15.0F);
        scaffolding = new ScaffoldingBlock(IFabContext.CONTEXT, "scaffolding");
        strength(scaffolding, 3.0F, 15.0F);
        cutout(scaffolding);
        scaffoldingSlab = slabs(scaffolding, "scaffolding_slab", 3.0F, 15.0F);
        cutout(scaffoldingSlab.slab);
        stairs(scaffoldingStairs, scaffolding, "scaffolding_stairs", BlockRenderLayer.CUTOUT_MIPPED, 3.0F, 15.0F);
    }

    private static void registerStoneDecoration() {
        stoneDecoration = block("stone_decoration", Material.ROCK, StoneDecorationType.class, 2.0F, 10.0F);
        brickSlab = slabs(new ICSlabFamily<>(stoneDecoration, BrickType.class, "brick_slab"), 2.0F, 10.0F);
        concrete = block("concrete", Material.ROCK, ConcreteType.class, 2.0F, 10.0F);
        concreteSlab = slabs(concrete, "concrete_slab", 2.0F, 10.0F);
        stairs(concreteStairs, concrete, "concrete_stairs", BlockRenderLayer.SOLID, 2.0F, 10.0F);
    }

    private static void registerTreatedWood() {
        treatedWood = block("treated_wood", Material.WOOD, TreatedWoodType.class, 2.0F, 5.0F);
        treatedWoodSlab = slabs(treatedWood, "treated_wood_slab", 2.0F, 5.0F);
        stairs(treatedWoodStairs, treatedWood, "treated_wood_stairs", BlockRenderLayer.SOLID, 2.0F, 5.0F);
        treatedWoodFence = new ICBlockFence<>(IFabContext.CONTEXT, "treated_wood_fence", Material.WOOD, TreatedFenceType.class);
        strength(treatedWoodFence, 2.0F, 5.0F);
        treatedLog = new TreatedLogBlock();
        strength(treatedLog, 2.0F, 5.0F);
    }

    private static <E extends Enum<E> & IBlockEnum> ICBlockBase<E> block(String name, Material material, Class<E> types, float hardness, float resistance) {
        ICBlockBase<E> block = new ICBlockBase<>(IFabContext.CONTEXT, name, material, PropertyEnum.create("type", types), ICItemBlockBase.class);
        strength(block, hardness, resistance);
        return block;
    }

    private static <E extends Enum<E> & IBlockEnum> ICSlabFamily<E> slabs(ICBlockBase<E> full, String name, float hardness, float resistance) { return slabs(new ICSlabFamily<>(full, name), hardness, resistance); }

    private static <E extends Enum<E> & IBlockEnum> ICSlabFamily<E> slabs(ICSlabFamily<E> family, float hardness, float resistance) {
        strength(family.slab, hardness, resistance);
        return family;
    }

    private static <E extends Enum<E> & IBlockEnum> void stairs(List<ICBlockStairs> out, ICBlockBase<E> full, String prefix, BlockRenderLayer layer, float hardness, float resistance) {
        for (E type : full.enumValues) {
            ICBlockStairs stairs = new ICBlockStairs(IFabContext.CONTEXT, prefix + "_" + type.getName(), full.getDefaultState().withProperty(full.property, type), layer);
            strength(stairs, hardness, resistance);
            out.add(stairs);
        }
    }

    private static void strength(Block block, float hardness, float resistance) {
        block.setHardness(hardness);
        block.setResistance(resistance);
        if (block.getDefaultState().getMaterial() != Material.WOOD) { block.setHarvestLevel("pickaxe", 0); }
    }

    private static void cutout(ICBlockBase<?> block) {
        for (int meta = 0; meta < block.enumValues.length; meta++) { block.setMetaBlockLayer(meta, BlockRenderLayer.CUTOUT_MIPPED); }
    }

    public static String registryNameOf(Block block) { return block instanceof ICBlockStairs ? ((ICBlockStairs)block).name : ((ICBlockBase<?>)block).name; }

    @SubscribeEvent public static void onRegisterBlocks(RegistryEvent.Register<Block> event) {
        for (Block block : IFabContext.BLOCKS) { event.getRegistry().register(block.setRegistryName(new ResourceLocation(ImmersiveFabrication.MODID, registryNameOf(block)))); }
        event.getRegistry().registerAll(flax, treatedLog, steelLadder);
        if (IFabCommonConfig.wires()) { registerWireTiles(); }
    }

    private static void tile(Class<? extends TileEntity> type, ICBlockBase<?> block) { tile(type, block.name); }

    private static void tile(Class<? extends TileEntity> type, String name) { GameRegistry.registerTileEntity(type, new ResourceLocation(ImmersiveFabrication.MODID, name)); }
}
