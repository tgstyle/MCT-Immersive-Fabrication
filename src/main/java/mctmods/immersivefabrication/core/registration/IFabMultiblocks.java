package mctmods.immersivefabrication.core.registration;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.multiblocks.stone.CokeOvenMultiblock;
import mctmods.immersivefabrication.common.multiblocks.stone.CokeOvenPartBlock;
import mctmods.immersivefabrication.common.multiblocks.stone.ReverberatoryMultiblock;
import mctmods.immersivefabrication.common.multiblocks.stone.ReverberatoryPartBlock;
import mctmods.immersivefabrication.common.multiblocks.stone.TarStillMultiblock;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.CokeOvenLogic;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.ReverberatoryLogic;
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
            .structure(() -> CokeOvenMultiblock.INSTANCE)
            .build();
    public static final ResourceLocation TAR_STILL_ID = ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "tar_still");
    public static final MultiblockRegistration<TarStillLogic.State> TAR_STILL = new MultiblockBuilder<>(new TarStillLogic(), TAR_STILL_ID)
            .notMirrored()
            .customBlock(IFabBlocks.REGISTER, IFabItems.REGISTER, r -> new MultiblockPartBlockNonMirror<>(IFabBlockProps.stone(2.0F, 10.0F).noOcclusion(), r), ModBlockItem::new)
            .customBEs(IFabBlockEntities.REGISTER)
            .structure(() -> TarStillMultiblock.INSTANCE)
            .build();
    public static final ResourceLocation REVERBERATORY_ID = ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "reverberatory_furnace");
    public static final MultiblockRegistration<ReverberatoryLogic.State> REVERBERATORY = new MultiblockBuilder<>(new ReverberatoryLogic(), REVERBERATORY_ID)
            .notMirrored()
            .customBlock(IFabBlocks.REGISTER, IFabItems.REGISTER, r -> new ReverberatoryPartBlock(IFabBlockProps.stone(2.0F, 10.0F).noOcclusion(), r), ModBlockItem::new)
            .customBEs(IFabBlockEntities.REGISTER)
            .structure(() -> ReverberatoryMultiblock.INSTANCE)
            .build();

    private IFabMultiblocks() {}

    public static void register() {
        MultiblockRegistry.register(CokeOvenMultiblock.INSTANCE);
        MultiblockRegistry.register(TarStillMultiblock.INSTANCE);
        MultiblockRegistry.register(ReverberatoryMultiblock.INSTANCE);
    }
}
