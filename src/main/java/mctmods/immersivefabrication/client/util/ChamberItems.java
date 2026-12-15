package mctmods.immersivefabrication.client.util;

import com.immersiveconvergence.api.client.ICClientUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public final class ChamberItems {
    private ChamberItems() {}

    public static void draw(World world, ItemStack stack, double x, double y, double z, float scale, boolean glow) {
        if (stack.isEmpty()) { return; }
        float lastX = OpenGlHelper.lastBrightnessX;
        float lastY = OpenGlHelper.lastBrightnessY;
        if (glow) {
            float pulse = 0.5F + 0.5F * MathHelper.sin((world.getTotalWorldTime() + Minecraft.getMinecraft().getRenderPartialTicks()) * 0.1F);
            float light = 120.0F + 120.0F * pulse;
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light, light);
        }
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.scale(scale, scale, scale);
        ICClientUtils.bindAtlas();
        RenderHelper.enableStandardItemLighting();
        Minecraft.getMinecraft().getRenderItem().renderItem(stack, ItemCameraTransforms.TransformType.NONE);
        GlStateManager.popMatrix();
        if (glow) { OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lastX, lastY); }
    }
}
