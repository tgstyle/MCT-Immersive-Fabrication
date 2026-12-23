package mctmods.immersivefabrication.core.registration;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.blocks.fittings.logic.AnchorBlockEntity;
import mctmods.immersivefabrication.common.blocks.fittings.logic.InsulatorBlockEntity;
import mctmods.immersivefabrication.common.blocks.fittings.logic.TerminalBlockEntity;
import mctmods.immersivefabrication.common.blocks.fittings.logic.TransformerBlockEntity;
import mctmods.immersivefabrication.common.blocks.metal.logic.FluidPipeBlockEntity;
import mctmods.immersivefabrication.common.blocks.metal.logic.HeatingElementBlockEntity;
import mctmods.immersivefabrication.common.blocks.metal.logic.IndustrialPumpBlockEntity;
import mctmods.immersivefabrication.core.config.IFabCommonConfig;

import com.immersiveconvergence.api.wires.fittings.ICFittingTier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@SuppressWarnings("ConstantConditions") public final class IFabBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> REGISTER = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ImmersiveFabrication.MODID);
    private static final DeferredRegister<BlockEntityType<?>> WIRE_REGISTER = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ImmersiveFabrication.MODID);
    public static final RegistryObject<BlockEntityType<FluidPipeBlockEntity>> FLUID_PIPE = REGISTER.register("fluid_pipe", () -> BlockEntityType.Builder.of(FluidPipeBlockEntity::new, IFabBlocks.FLUID_PIPE.get()).build(null));
    public static final RegistryObject<BlockEntityType<HeatingElementBlockEntity>> HEATING_ELEMENT = REGISTER.register("heating_element", () -> BlockEntityType.Builder.of(HeatingElementBlockEntity::new, IFabBlocks.HEATING_ELEMENT.get()).build(null));
    public static final RegistryObject<BlockEntityType<IndustrialPumpBlockEntity>> INDUSTRIAL_PUMP = REGISTER.register("industrial_pump", () -> BlockEntityType.Builder.of(IndustrialPumpBlockEntity::new, IFabBlocks.INDUSTRIAL_PUMP.get()).build(null));
    public static final RegistryObject<BlockEntityType<TerminalBlockEntity>> TERMINAL_LV = WIRE_REGISTER.register("terminal_lv", () -> BlockEntityType.Builder.of(IFabBlockEntities::terminalLv, IFabBlocks.TERMINAL_LV.get()).build(null));
    public static final RegistryObject<BlockEntityType<InsulatorBlockEntity>> INSULATOR_LV = WIRE_REGISTER.register("insulator_lv", () -> BlockEntityType.Builder.of(IFabBlockEntities::insulatorLv, IFabBlocks.INSULATOR_LV.get()).build(null));
    public static final RegistryObject<BlockEntityType<TerminalBlockEntity>> TERMINAL_MV = WIRE_REGISTER.register("terminal_mv", () -> BlockEntityType.Builder.of(IFabBlockEntities::terminalMv, IFabBlocks.TERMINAL_MV.get()).build(null));
    public static final RegistryObject<BlockEntityType<InsulatorBlockEntity>> INSULATOR_MV = WIRE_REGISTER.register("insulator_mv", () -> BlockEntityType.Builder.of(IFabBlockEntities::insulatorMv, IFabBlocks.INSULATOR_MV.get()).build(null));
    public static final RegistryObject<BlockEntityType<TerminalBlockEntity>> TERMINAL_HV = WIRE_REGISTER.register("terminal_hv", () -> BlockEntityType.Builder.of(IFabBlockEntities::terminalHv, IFabBlocks.TERMINAL_HV.get()).build(null));
    public static final RegistryObject<BlockEntityType<InsulatorBlockEntity>> INSULATOR_HV = WIRE_REGISTER.register("insulator_hv", () -> BlockEntityType.Builder.of(IFabBlockEntities::insulatorHv, IFabBlocks.INSULATOR_HV.get()).build(null));
    public static final RegistryObject<BlockEntityType<AnchorBlockEntity>> ANCHOR = WIRE_REGISTER.register("anchor", () -> BlockEntityType.Builder.of(AnchorBlockEntity::new, IFabBlocks.ANCHOR.get()).build(null));
    public static final RegistryObject<BlockEntityType<TransformerBlockEntity>> TRANSFORMER = WIRE_REGISTER.register("transformer", () -> BlockEntityType.Builder.of(IFabBlockEntities::transformer, IFabBlocks.TRANSFORMER.get()).build(null));
    public static final RegistryObject<BlockEntityType<TransformerBlockEntity>> TRANSFORMER_HV = WIRE_REGISTER.register("transformer_hv", () -> BlockEntityType.Builder.of(IFabBlockEntities::transformerHv, IFabBlocks.TRANSFORMER_HV.get()).build(null));

    private IFabBlockEntities() {}

    static TerminalBlockEntity terminalLv(BlockPos pos, BlockState state) { return new TerminalBlockEntity(TERMINAL_LV.get(), pos, state, ICFittingTier.LV); }

    static TerminalBlockEntity terminalMv(BlockPos pos, BlockState state) { return new TerminalBlockEntity(TERMINAL_MV.get(), pos, state, ICFittingTier.MV); }

    static TerminalBlockEntity terminalHv(BlockPos pos, BlockState state) { return new TerminalBlockEntity(TERMINAL_HV.get(), pos, state, ICFittingTier.HV); }

    static InsulatorBlockEntity insulatorLv(BlockPos pos, BlockState state) { return new InsulatorBlockEntity(INSULATOR_LV.get(), pos, state, ICFittingTier.LV); }

    static InsulatorBlockEntity insulatorMv(BlockPos pos, BlockState state) { return new InsulatorBlockEntity(INSULATOR_MV.get(), pos, state, ICFittingTier.MV); }

    static InsulatorBlockEntity insulatorHv(BlockPos pos, BlockState state) { return new InsulatorBlockEntity(INSULATOR_HV.get(), pos, state, ICFittingTier.HV); }

    static TransformerBlockEntity transformer(BlockPos pos, BlockState state) { return new TransformerBlockEntity(TRANSFORMER.get(), pos, state, TransformerBlockEntity.LAYOUT, ICFittingTier.LV, ICFittingTier.MV); }

    static TransformerBlockEntity transformerHv(BlockPos pos, BlockState state) { return new TransformerBlockEntity(TRANSFORMER_HV.get(), pos, state, TransformerBlockEntity.HV_LAYOUT, ICFittingTier.MV, ICFittingTier.HV); }

    public static void register(IEventBus bus) {
        REGISTER.register(bus);
        if (IFabCommonConfig.wires()) { WIRE_REGISTER.register(bus); }
    }
}
