package mctmods.immersivefabrication.core.registration;

import mctmods.immersivefabrication.ImmersiveFabrication;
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
import mctmods.immersivefabrication.common.util.IFabBlockProps;

import com.immersiveconvergence.api.block.ModBlockItem;
import com.immersiveconvergence.api.multiblock.MultiblockBuilder;
import com.immersiveconvergence.api.multiblock.MultiblockPartBlockNonMirror;
import com.immersiveconvergence.api.multiblock.MultiblockRegistry;
import com.immersiveconvergence.api.multiblock.blocks.MultiblockRegistration;
import net.minecraft.resources.ResourceLocation;

public final class IFabMultiblocks {
    public static final MultiblockRegistration<CokeOvenLogic.State> COKE_OVEN = new MultiblockBuilder<>(new CokeOvenLogic(), ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "coke_oven"))
            .notMirrored()
            .customBlock(IFabBlocks.REGISTER, IFabItems.REGISTER, r -> new CokeOvenPartBlock(IFabBlockProps.stone(2.0F, 10.0F).noOcclusion(), r), ModBlockItem::new)
            .customBEs(IFabBlockEntities.REGISTER)
            .structure(() -> CokeOven.INSTANCE)
            .build();
    public static final ResourceLocation TAR_STILL_ID = ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "tar_still");
    public static final MultiblockRegistration<TarStillLogic.State> TAR_STILL = new MultiblockBuilder<>(new TarStillLogic(), TAR_STILL_ID)
            .notMirrored()
            .customBlock(IFabBlocks.REGISTER, IFabItems.REGISTER, r -> new StoneActivePartBlock<>(IFabBlockProps.stone(2.0F, 10.0F).noOcclusion(), r, TarStillLogic::selection), ModBlockItem::new)
            .customBEs(IFabBlockEntities.REGISTER)
            .structure(() -> TarStill.INSTANCE)
            .build();
    public static final ResourceLocation REVERBERATORY_ID = ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "reverberatory_furnace");
    public static final MultiblockRegistration<ReverberatoryFurnaceLogic.State> REVERBERATORY = new MultiblockBuilder<>(new ReverberatoryFurnaceLogic(), REVERBERATORY_ID)
            .notMirrored()
            .customBlock(IFabBlocks.REGISTER, IFabItems.REGISTER, r -> new StoneActivePartBlock<>(IFabBlockProps.stone(2.0F, 10.0F).noOcclusion(), r, ReverberatoryFurnaceLogic::selection), ModBlockItem::new)
            .customBEs(IFabBlockEntities.REGISTER)
            .structure(() -> ReverberatoryFurnace.INSTANCE)
            .build();
    public static final ResourceLocation COLLOIDAL_MIXER_ID = ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "colloidal_mixer");
    public static final MultiblockRegistration<ColloidalMixerLogic.State> COLLOIDAL_MIXER = new MultiblockBuilder<>(new ColloidalMixerLogic(), COLLOIDAL_MIXER_ID)
            .notMirrored()
            .withComparator()
            .redstone(state -> state.rsControl, ColloidalMixerLogic::redstonePos)
            .customBlock(IFabBlocks.REGISTER, IFabItems.REGISTER, r -> new MultiblockPartBlockNonMirror<>(IFabBlockProps.metal(3.0F, 15.0F).noOcclusion(), r), ModBlockItem::new)
            .customBEs(IFabBlockEntities.REGISTER)
            .structure(() -> ColloidalMixer.INSTANCE)
            .build();

    private IFabMultiblocks() {}

    public static void register() {
        MultiblockRegistry.register(CokeOven.INSTANCE);
        MultiblockRegistry.register(TarStill.INSTANCE);
        MultiblockRegistry.register(ReverberatoryFurnace.INSTANCE);
        MultiblockRegistry.register(ColloidalMixer.INSTANCE);
    }
}
