package mctmods.immersivefabrication.client.renderer;

import mctmods.immersivefabrication.client.models.multiblock.TarStillModels;
import mctmods.immersivefabrication.client.util.ChamberItems;
import mctmods.immersivefabrication.client.util.StoneDoorDraw;
import mctmods.immersivefabrication.client.util.StoneRender;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.TarStillLogic;

import com.immersiveconvergence.api.multiblock.blocks.registry.MultiblockBlockEntityMaster;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import javax.annotation.Nonnull;

public class TarStillRenderer implements BlockEntityRenderer<MultiblockBlockEntityMaster<TarStillLogic.State>> {
    private static final double PIVOT_X = 0.0D;
    private static final double PIVOT_Y = 0.5D;
    private static final double PIVOT_Z = 0.78125D;
    private static final float ITEM_SCALE = 0.6F;

    @Override public void render(@Nonnull MultiblockBlockEntityMaster<TarStillLogic.State> still, float partialTicks, @Nonnull PoseStack poseStack, @Nonnull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = still.getLevel();
        TarStillLogic.State state = still.getHelper().getState();
        if (level == null) { return; }
        Direction facing = still.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
        StoneRender.pushFacing(poseStack, facing);
        StoneDoorDraw.draw(TarStillModels.DOOR, still.getBlockPos(), level, PIVOT_X, PIVOT_Y, PIVOT_Z, state.getDoor().angle(level, partialTicks), poseStack, buffer, packedLight);
        ChamberItems.draw(state.getChamberItem(), level, still.getBlockPos(), 0.5D, 0.5D, -0.125D, ITEM_SCALE, state.isActive(), partialTicks, poseStack, buffer, packedLight);
        poseStack.popPose();
    }
}
