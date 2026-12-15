package mctmods.immersivefabrication.client.util;

import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblocks;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;

public final class StoneRender {
    private StoneRender() {}

    public static void pushFacing(PoseStack poseStack, Direction facing) {
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(StoneMultiblocks.yRotation(facing)));
        poseStack.translate(-0.5D, -0.5D, -0.5D);
    }

    public static void pushSwing(PoseStack poseStack, double x, double y, double z, float angle) {
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.mulPose(Axis.YP.rotationDegrees(angle));
        poseStack.translate(-x, -y, -z);
    }

    public static TextureAtlasSprite sprite(ResourceLocation name) { return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(name); }

    public static void quad(VertexConsumer consumer, PoseStack.Pose pose, float[][] quad) {
        for (int i = 0; i < 4; i++) { vertex(consumer, pose, quad[i]); }
        for (int i = 3; i >= 0; i--) { vertex(consumer, pose, quad[i]); }
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float[] v) { consumer.vertex(pose.pose(), v[0], v[1], v[2]).color(255, 255, 255, 255).uv(v[3], v[4]).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex(); }
}
