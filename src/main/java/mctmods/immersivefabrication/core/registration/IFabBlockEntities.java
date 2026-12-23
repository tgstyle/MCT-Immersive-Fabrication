package mctmods.immersivefabrication.core.registration;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.blocks.fittings.logic.AnchorBlockEntity;
import mctmods.immersivefabrication.common.blocks.fittings.logic.InsulatorBlockEntity;
import mctmods.immersivefabrication.common.blocks.fittings.logic.TerminalBlockEntity;
import mctmods.immersivefabrication.common.blocks.fittings.logic.TransformerBlockEntity;
import mctmods.immersivefabrication.common.blocks.metal.logic.FluidPipeBlockEntity;
import mctmods.immersivefabrication.common.blocks.metal.logic.HeatingElementBlockEntity;
import mctmods.immersivefabrication.common.blocks.metal.logic.IndustrialPumpBlockEntity;
import mctmods.immersivefabrication.common.blocks.metal.types.StructureType;
import mctmods.immersivefabrication.core.config.IFabCommonConfig;

import com.immersiveconvergence.api.wires.fittings.ICFittingBlockEntity;
import com.immersiveconvergence.api.wires.fittings.ICFittingTier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@SuppressWarnings("DataFlowIssue") public final class IFabBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> REGISTER = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ImmersiveFabrication.MODID);
    private static final DeferredRegister<BlockEntityType<?>> WIRE_REGISTER = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ImmersiveFabrication.MODID);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidPipeBlockEntity>> FLUID_PIPE = REGISTER.register("fluid_pipe", () -> BlockEntityType.Builder.of(FluidPipeBlockEntity::new, IFabBlocks.STRUCTURE.get(StructureType.FLUID_PIPE).get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HeatingElementBlockEntity>> HEATING_ELEMENT = REGISTER.register("heating_element", () -> BlockEntityType.Builder.of(HeatingElementBlockEntity::new, IFabBlocks.STRUCTURE.get(StructureType.HEATING_ELEMENT).get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IndustrialPumpBlockEntity>> INDUSTRIAL_PUMP = REGISTER.register("industrial_pump", () -> BlockEntityType.Builder.of(IndustrialPumpBlockEntity::new, IFabBlocks.STRUCTURE.get(StructureType.INDUSTRIAL_PUMP).get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TerminalBlockEntity>> TERMINAL_LV = WIRE_REGISTER.register("terminal_lv", () -> BlockEntityType.Builder.of((pos, state) -> new TerminalBlockEntity(IFabBlockEntities.TERMINAL_LV.get(), pos, state, ICFittingTier.LV), IFabBlocks.TERMINAL_LV.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<InsulatorBlockEntity>> INSULATOR_LV = WIRE_REGISTER.register("insulator_lv", () -> BlockEntityType.Builder.of((pos, state) -> new InsulatorBlockEntity(IFabBlockEntities.INSULATOR_LV.get(), pos, state, ICFittingTier.LV), IFabBlocks.INSULATOR_LV.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TerminalBlockEntity>> TERMINAL_MV = WIRE_REGISTER.register("terminal_mv", () -> BlockEntityType.Builder.of((pos, state) -> new TerminalBlockEntity(IFabBlockEntities.TERMINAL_MV.get(), pos, state, ICFittingTier.MV), IFabBlocks.TERMINAL_MV.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<InsulatorBlockEntity>> INSULATOR_MV = WIRE_REGISTER.register("insulator_mv", () -> BlockEntityType.Builder.of((pos, state) -> new InsulatorBlockEntity(IFabBlockEntities.INSULATOR_MV.get(), pos, state, ICFittingTier.MV), IFabBlocks.INSULATOR_MV.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TerminalBlockEntity>> TERMINAL_HV = WIRE_REGISTER.register("terminal_hv", () -> BlockEntityType.Builder.of((pos, state) -> new TerminalBlockEntity(IFabBlockEntities.TERMINAL_HV.get(), pos, state, ICFittingTier.HV), IFabBlocks.TERMINAL_HV.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<InsulatorBlockEntity>> INSULATOR_HV = WIRE_REGISTER.register("insulator_hv", () -> BlockEntityType.Builder.of((pos, state) -> new InsulatorBlockEntity(IFabBlockEntities.INSULATOR_HV.get(), pos, state, ICFittingTier.HV), IFabBlocks.INSULATOR_HV.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AnchorBlockEntity>> ANCHOR = WIRE_REGISTER.register("anchor", () -> BlockEntityType.Builder.of(AnchorBlockEntity::new, IFabBlocks.ANCHOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TransformerBlockEntity>> TRANSFORMER = WIRE_REGISTER.register("transformer", () -> BlockEntityType.Builder.of((pos, state) -> new TransformerBlockEntity(IFabBlockEntities.TRANSFORMER.get(), pos, state, TransformerBlockEntity.LAYOUT, ICFittingTier.LV, ICFittingTier.MV), IFabBlocks.TRANSFORMER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TransformerBlockEntity>> TRANSFORMER_HV = WIRE_REGISTER.register("transformer_hv", () -> BlockEntityType.Builder.of((pos, state) -> new TransformerBlockEntity(IFabBlockEntities.TRANSFORMER_HV.get(), pos, state, TransformerBlockEntity.HV_LAYOUT, ICFittingTier.MV, ICFittingTier.HV), IFabBlocks.TRANSFORMER_HV.get()).build(null));

    private IFabBlockEntities() {}

    public static void register(IEventBus bus) {
        REGISTER.register(bus);
        if (IFabCommonConfig.wires()) { WIRE_REGISTER.register(bus); }
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FLUID_PIPE.get(), FluidPipeBlockEntity::fluidHandler);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HEATING_ELEMENT.get(), HeatingElementBlockEntity::energyHandler);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, INDUSTRIAL_PUMP.get(), IndustrialPumpBlockEntity::fluidHandler);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, INDUSTRIAL_PUMP.get(), IndustrialPumpBlockEntity::energyHandler);
        if (IFabCommonConfig.wires()) {
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, TERMINAL_LV.get(), ICFittingBlockEntity::getEnergyHandler);
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, TERMINAL_MV.get(), ICFittingBlockEntity::getEnergyHandler);
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, TERMINAL_HV.get(), ICFittingBlockEntity::getEnergyHandler);
        }
    }
}
