package mctmods.immersivefabrication.core.registration;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.blocks.fittings.AnchorBlock;
import mctmods.immersivefabrication.common.blocks.fittings.InsulatorBlock;
import mctmods.immersivefabrication.common.blocks.fittings.TerminalBlock;
import mctmods.immersivefabrication.common.blocks.fittings.TransformerBlock;
import mctmods.immersivefabrication.common.blocks.fittings.logic.AnchorBlockEntity;
import mctmods.immersivefabrication.common.blocks.fittings.logic.TransformerBlockEntity;
import mctmods.immersivefabrication.common.blocks.metal.MetalProperties;
import mctmods.immersivefabrication.common.blocks.metal.ladder.SteelLadderBlock;
import mctmods.immersivefabrication.common.blocks.metal.structure.FluidPipeBlock;
import mctmods.immersivefabrication.common.blocks.metal.structure.HeatingElementBlock;
import mctmods.immersivefabrication.common.blocks.metal.structure.IndustrialPumpBlock;
import mctmods.immersivefabrication.common.blocks.metal.types.CladdingType;
import mctmods.immersivefabrication.common.blocks.metal.types.MetalDecorationType;
import mctmods.immersivefabrication.common.blocks.metal.types.MetalFenceType;
import mctmods.immersivefabrication.common.blocks.metal.types.OreType;
import mctmods.immersivefabrication.common.blocks.metal.types.ScaffoldingType;
import mctmods.immersivefabrication.common.blocks.metal.types.StorageType;
import mctmods.immersivefabrication.common.blocks.metal.types.StructureType;
import mctmods.immersivefabrication.common.blocks.plant.flax.FlaxBlock;
import mctmods.immersivefabrication.common.blocks.stone.StoneProperties;
import mctmods.immersivefabrication.common.blocks.stone.types.ConcreteType;
import mctmods.immersivefabrication.common.blocks.stone.types.StoneDecorationType;
import mctmods.immersivefabrication.common.blocks.wooden.TreatedLogBlock;
import mctmods.immersivefabrication.common.blocks.wooden.WoodenProperties;
import mctmods.immersivefabrication.common.blocks.wooden.types.TreatedWoodType;
import mctmods.immersivefabrication.core.config.IFabCommonConfig;

import com.immersiveconvergence.api.block.BaseBlock;
import com.immersiveconvergence.api.block.StairsBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class IFabBlocks {
    public static final DeferredRegister<Block> REGISTER = DeferredRegister.create(ForgeRegistries.BLOCKS, ImmersiveFabrication.MODID);
    public static final Map<String, RegistryObject<? extends Block>> ENTRIES = new LinkedHashMap<>();
    public static final RegistryObject<FlaxBlock> FLAX = REGISTER.register("flax", FlaxBlock::new);
    public static final Map<String, RegistryObject<? extends Block>> WIRES = new LinkedHashMap<>();
    private static final DeferredRegister<Block> WIRE_REGISTER = DeferredRegister.create(ForgeRegistries.BLOCKS, ImmersiveFabrication.MODID);
    public static final RegistryObject<TerminalBlock> TERMINAL_LV = wire("terminal_lv", () -> new TerminalBlock(IFabBlockEntities::terminalLv));
    public static final RegistryObject<InsulatorBlock> INSULATOR_LV = wire("insulator_lv", () -> new InsulatorBlock(IFabBlockEntities::insulatorLv));
    public static final RegistryObject<TerminalBlock> TERMINAL_MV = wire("terminal_mv", () -> new TerminalBlock(IFabBlockEntities::terminalMv));
    public static final RegistryObject<InsulatorBlock> INSULATOR_MV = wire("insulator_mv", () -> new InsulatorBlock(IFabBlockEntities::insulatorMv));
    public static final RegistryObject<TerminalBlock> TERMINAL_HV = wire("terminal_hv", () -> new TerminalBlock(IFabBlockEntities::terminalHv));
    public static final RegistryObject<InsulatorBlock> INSULATOR_HV = wire("insulator_hv", () -> new InsulatorBlock(IFabBlockEntities::insulatorHv));
    public static final RegistryObject<AnchorBlock> ANCHOR = wire("anchor", () -> new AnchorBlock(AnchorBlockEntity::new));
    public static final RegistryObject<TransformerBlock> TRANSFORMER = wire("transformer", () -> new TransformerBlock(IFabBlockEntities::transformer, TransformerBlockEntity.LAYOUT));
    public static final RegistryObject<TransformerBlock> TRANSFORMER_HV = wire("transformer_hv", () -> new TransformerBlock(IFabBlockEntities::transformerHv, TransformerBlockEntity.HV_LAYOUT));
    public static final RegistryObject<FluidPipeBlock> FLUID_PIPE;
    public static final RegistryObject<HeatingElementBlock> HEATING_ELEMENT;
    public static final RegistryObject<IndustrialPumpBlock> INDUSTRIAL_PUMP;

    static {
        registerMetals();
        registerEngineering();
        registerFrames();
        registerStone();
        registerTreatedWood();
        full(StructureType.FLUID_PLACER.id(), MetalProperties::engineering);
        FLUID_PIPE = add(StructureType.FLUID_PIPE.id(), () -> new FluidPipeBlock(MetalProperties.engineering().noOcclusion().dynamicShape()));
        HEATING_ELEMENT = add(StructureType.HEATING_ELEMENT.id(), () -> new HeatingElementBlock(MetalProperties.engineering()));
        add(StructureType.STEEL_LADDER.id(), SteelLadderBlock::new);
        INDUSTRIAL_PUMP = add(StructureType.INDUSTRIAL_PUMP.id(), () -> new IndustrialPumpBlock(MetalProperties.engineering().noOcclusion().pushReaction(PushReaction.BLOCK)));
    }

    private IFabBlocks() {}

    private static void registerMetals() {
        for (StorageType type : StorageType.values()) { full(type.id(), () -> MetalProperties.storage(type == StorageType.STEEL)); }
        for (OreType type : OreType.values()) {
            full(type.id(), MetalProperties::ore);
            full(type.deepslateId(), MetalProperties::deepslateOre);
            full(type.rawBlockId(), MetalProperties::rawBlock);
        }
        for (CladdingType type : CladdingType.values()) {
            full(type.id(), MetalProperties::cladding);
            slab(type.id(), MetalProperties::cladding);
        }
    }

    private static void registerEngineering() {
        for (MetalDecorationType type : MetalDecorationType.values()) { full(type.id(), MetalProperties::engineering); }
    }

    private static void registerFrames() {
        for (MetalFenceType metal : MetalFenceType.values()) {
            add(metal.id(), () -> new FenceBlock(MetalProperties.fence()));
            for (ScaffoldingType type : ScaffoldingType.values()) {
                if (type.name().startsWith(metal.name() + "_")) { withSlabAndStairs(type.id(), MetalProperties::frame); }
            }
        }
    }

    private static void registerStone() {
        for (ConcreteType type : ConcreteType.values()) { withSlabAndStairs(type.id(), StoneProperties::concrete); }
        for (StoneDecorationType type : StoneDecorationType.values()) {
            switch (type) {
                case COKE_BRICK -> fullWithSlab(type.id(), StoneProperties::cokeBrick);
                case BLAST_BRICK -> fullWithSlab(type.id(), StoneProperties::blastBrick);
                case BLAST_BRICK_REINFORCED -> fullWithSlab(type.id(), StoneProperties::reinforcedBlastBrick);
                case ALLOY_BRICK -> fullWithSlab(type.id(), StoneProperties::alloyBrick);
                case ALLOY_BRICK_REINFORCED -> full(type.id(), StoneProperties::reinforcedAlloyBrick);
                case COAL_COKE_BLOCK -> full(type.id(), StoneProperties::coalCokeBlock);
            }
        }
    }

    private static void registerTreatedWood() {
        for (TreatedWoodType type : TreatedWoodType.values()) { withSlabAndStairs(type.id(), WoodenProperties::treated); }
        add("treated_log", TreatedLogBlock::new);
        add("treated_wood_fence", () -> new FenceBlock(WoodenProperties.treatedFence()));
    }

    private static <B extends Block> RegistryObject<B> add(String id, Supplier<B> factory) {
        RegistryObject<B> block = REGISTER.register(id, factory);
        ENTRIES.put(id, block);
        IFabItems.addBlockItem(id, block);
        return block;
    }

    private static <B extends Block> RegistryObject<B> wire(String id, Supplier<B> factory) {
        RegistryObject<B> block = WIRE_REGISTER.register(id, factory);
        WIRES.put(id, block);
        return block;
    }

    private static RegistryObject<BaseBlock> full(String id, Supplier<Properties> properties) { return add(id, () -> new BaseBlock(properties.get(), false)); }

    private static void slab(String id, Supplier<Properties> properties) { add(id + "_slab", () -> new SlabBlock(properties.get())); }

    private static void fullWithSlab(String id, Supplier<Properties> properties) {
        full(id, properties);
        slab(id, () -> properties.get().strength(2.0F, 10.0F));
    }

    private static void withSlabAndStairs(String id, Supplier<Properties> properties) {
        RegistryObject<BaseBlock> base = full(id, properties);
        slab(id, properties);
        add(id + "_stairs", () -> new StairsBlock(properties.get(), base));
    }

    public static void register(IEventBus bus) {
        REGISTER.register(bus);
        if (IFabCommonConfig.wires()) {
            WIRE_REGISTER.register(bus);
            IFabWiresPack.register(bus);
        }
    }
}
