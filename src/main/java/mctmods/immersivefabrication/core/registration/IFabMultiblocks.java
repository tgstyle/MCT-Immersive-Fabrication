package mctmods.immersivefabrication.core.registration;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.blocks.metal.MetalProperties;
import mctmods.immersivefabrication.common.multiblocks.metal.ColloidalMixer;
import mctmods.immersivefabrication.common.multiblocks.metal.logic.ColloidalMixerLogic;
import mctmods.immersivefabrication.common.multiblocks.stone.CokeOven;
import mctmods.immersivefabrication.common.multiblocks.stone.CokeOvenPartBlock;
import mctmods.immersivefabrication.common.multiblocks.stone.ReverberatoryFurnace;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneActivePartBlock;
import mctmods.immersivefabrication.common.multiblocks.stone.TarStill;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.CokeOvenLogic;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.ReverberatoryFurnaceLogic;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.TarStillLogic;

import com.immersiveconvergence.api.block.ModBlockItem;
import com.immersiveconvergence.api.multiblock.MultiblockBuilder;
import com.immersiveconvergence.api.multiblock.MultiblockPartBlockNonMirror;
import com.immersiveconvergence.api.multiblock.MultiblockRegistry;
import com.immersiveconvergence.api.multiblock.blocks.MultiblockRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

public final class IFabMultiblocks {
    public static final ResourceLocation COKE_OVEN_ID = ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "coke_oven");
    public static final MultiblockRegistration<CokeOvenLogic.State> COKE_OVEN = new MultiblockBuilder<>(new CokeOvenLogic(), COKE_OVEN_ID)
            .notMirrored()
            .customBlock(IFabBlocks.REGISTER, IFabItems.REGISTER, r -> new CokeOvenPartBlock(stoneProperties(), r), ModBlockItem::new)
            .customBEs(IFabBlockEntities.REGISTER)
            .structure(() -> CokeOven.INSTANCE)
            .build();
    public static final ResourceLocation TAR_STILL_ID = ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "tar_still");
    public static final MultiblockRegistration<TarStillLogic.State> TAR_STILL = new MultiblockBuilder<>(new TarStillLogic(), TAR_STILL_ID)
            .notMirrored()
            .customBlock(IFabBlocks.REGISTER, IFabItems.REGISTER, r -> new StoneActivePartBlock<>(stoneProperties(), r, TarStillLogic::selection), ModBlockItem::new)
            .customBEs(IFabBlockEntities.REGISTER)
            .structure(() -> TarStill.INSTANCE)
            .build();

    public static final ResourceLocation REVERBERATORY_ID = ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "reverberatory_furnace");
    public static final MultiblockRegistration<ReverberatoryFurnaceLogic.State> REVERBERATORY = new MultiblockBuilder<>(new ReverberatoryFurnaceLogic(), REVERBERATORY_ID)
            .notMirrored()
            .customBlock(IFabBlocks.REGISTER, IFabItems.REGISTER, r -> new StoneActivePartBlock<>(stoneProperties(), r, ReverberatoryFurnaceLogic::selection), ModBlockItem::new)
            .customBEs(IFabBlockEntities.REGISTER)
            .structure(() -> ReverberatoryFurnace.INSTANCE)
            .build();

    public static final ResourceLocation COLLOIDAL_MIXER_ID = ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "colloidal_mixer");
    public static final MultiblockRegistration<ColloidalMixerLogic.State> COLLOIDAL_MIXER = new MultiblockBuilder<>(new ColloidalMixerLogic(), COLLOIDAL_MIXER_ID)
            .notMirrored()
            .withComparator()
            .redstone(state -> state.rsControl, ColloidalMixerLogic::redstonePos)
            .customBlock(IFabBlocks.REGISTER, IFabItems.REGISTER, r -> new MultiblockPartBlockNonMirror<>(MetalProperties.engineering().noOcclusion(), r), ModBlockItem::new)
            .customBEs(IFabBlockEntities.REGISTER)
            .structure(() -> ColloidalMixer.INSTANCE)
            .build();

    private IFabMultiblocks() {}

    private static BlockBehaviour.Properties stoneProperties() { return BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.NETHER_BRICKS).strength(2, 20).noOcclusion(); }

    public static void register() { MultiblockRegistry.register(CokeOven.INSTANCE); MultiblockRegistry.register(TarStill.INSTANCE); MultiblockRegistry.register(ReverberatoryFurnace.INSTANCE); MultiblockRegistry.register(ColloidalMixer.INSTANCE); }
}
