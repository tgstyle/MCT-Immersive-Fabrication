package mctmods.immersivefabrication.client.util;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class ChamberItems {
    private ChamberItems() {}

    public static void draw(ItemStack stack, Level level, BlockPos pos, double x, double y, double z, float scale, boolean glow, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (stack.isEmpty()) { return; }
        int light = packedLight;
        if (glow) {
            float pulse = 0.5F + 0.5F * Mth.sin((level.getGameTime() + partialTicks) * 0.1F);
            int bright = (int) ((120.0F + 120.0F * pulse) / 16.0F);
            light = LightTexture.pack(bright, bright);
        }
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.scale(scale, scale, scale);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, poseStack, buffer, level, (int) pos.asLong());
        poseStack.popPose();
    }
}
