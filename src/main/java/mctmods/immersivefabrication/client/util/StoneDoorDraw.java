package mctmods.immersivefabrication.client.util;

import com.immersiveconvergence.api.client.ICClientUtils;
import com.immersiveconvergence.api.client.RenderUtils;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

import java.util.List;

public final class StoneDoorDraw {
    private StoneDoorDraw() {}

    public static void draw(List<BakedQuad> quads, World world, BlockPos pos, double pivotX, double pivotY, double pivotZ, float angle) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        GlStateManager.pushMatrix();
        GlStateManager.translate(pivotX, pivotY, pivotZ);
        GlStateManager.rotate(angle, 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(-pivotX, -pivotY, -pivotZ);
        RenderHelper.disableStandardItemLighting();
        ICClientUtils.bindAtlas();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.BLOCK);
        RenderUtils.renderModelTESRFancy(quads, buffer, world, pos, false);
        tessellator.draw();
        RenderHelper.enableStandardItemLighting();
        GlStateManager.popMatrix();
    }
}
