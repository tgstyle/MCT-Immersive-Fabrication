package mctmods.immersivefabrication.client.util;

import com.immersiveconvergence.api.client.RenderUtils;
import com.immersiveconvergence.api.client.StandaloneModel;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.model.data.ModelData;

public final class StoneDoorDraw {
    private static final RandomSource RANDOM = RandomSource.create();

    private StoneDoorDraw() {}

    public static void draw(StandaloneModel model, BlockPos pos, Level level, double pivotX, double pivotY, double pivotZ, float angle, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        StoneRender.pushSwing(poseStack, pivotX, pivotY, pivotZ, angle);
        RenderUtils.renderModelTESRFancy(model.get().getQuads(null, null, RANDOM, ModelData.EMPTY, null), buffer.getBuffer(RenderType.cutout()), poseStack, level, pos, false, 0xffffff, packedLight);
        poseStack.popPose();
    }
}
