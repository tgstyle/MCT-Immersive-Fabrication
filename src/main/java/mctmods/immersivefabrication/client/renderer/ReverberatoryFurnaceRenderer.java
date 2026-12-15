package mctmods.immersivefabrication.client.renderer;

import mctmods.immersivefabrication.client.models.IFabModels;
import mctmods.immersivefabrication.client.util.ChamberItems;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblocks;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.TileEntityReverberatoryFurnaceMaster;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.TileEntityReverberatoryFurnaceSlave;

import com.immersiveconvergence.api.client.ICClientUtils;
import com.immersiveconvergence.api.client.RenderUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

import javax.annotation.Nonnull;
import java.util.List;

public class ReverberatoryFurnaceRenderer extends TileEntitySpecialRenderer<TileEntityReverberatoryFurnaceMaster> {
    private static final double PIVOT_X = 0.25D;
    private static final double PIVOT_Y = 0.375D;
    private static final double PIVOT_Z = 0.8125D;
    private static final double FLOOR_Y = -0.75D;
    private static final double RIM_Y = 0.0D;
    private static final double SPOUT_Y = 0.1875D;
    private static final double SLAG_CENTER_X = 2.5D;
    private static final double SLAG_CENTER_Z = -1.5D;
    private static final double SLAG_STREAM_X = 2.25D;
    private static final double SLAG_STREAM_Z = -1.5D;
    private static final double PRODUCT_CENTER_X = 0.5D;
    private static final double PRODUCT_CENTER_Z = -3.5D;
    private static final double PRODUCT_STREAM_X = 0.5D;
    private static final double PRODUCT_STREAM_Z = -3.25D;
    private static final double INTERIOR_HALF = 0.375D;
    private static final double STREAM_HALF = 0.06D;
    private static final double INGOT_LIFT = 0.03D;
    private static final float SCROLL_SPEED = 0.04F;
    private static final float TEXTURE_SPAN = 0.25F;
    private static final int PENDING_FULL = 9;
    private static final double CHAMBER_Z = -1.0D;
    private static final float SINGLE_SCALE = 0.6F;
    private static final float PAIR_SCALE = 0.4F;
    private float lastX;
    private float lastY;

    @Override public void render(@Nonnull TileEntityReverberatoryFurnaceMaster furnace, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        if (furnace.isDummy() || !furnace.formed || !furnace.getWorld().isBlockLoaded(furnace.getPos(), false)) { return; }
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5D, y + 0.5D, z + 0.5D);
        GlStateManager.rotate(StoneMultiblocks.yRotation(furnace.getFacing()), 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(-0.5D, -0.5D, -0.5D);
        drawDoor(furnace, partialTicks);
        drawChamber(furnace);
        if (furnace.isStreaming()) { drawStreams(furnace, partialTicks); }
        drawProduct(furnace);
        drawSlag(furnace);
        GlStateManager.popMatrix();
    }

    private static float doorAngle(TileEntityReverberatoryFurnaceMaster furnace, float partialTicks) {
        float t = MathHelper.clamp(((furnace.getWorld().getTotalWorldTime() - furnace.getDoorTime()) + partialTicks) / TileEntityReverberatoryFurnaceMaster.DOOR_TICKS, 0.0F, 1.0F);
        float eased = t * t * (3.0F - 2.0F * t);
        return TileEntityReverberatoryFurnaceMaster.DOOR_ANGLE * (furnace.isDoorOpen() ? eased : 1.0F - eased);
    }

    private void drawDoor(TileEntityReverberatoryFurnaceMaster furnace, float partialTicks) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        GlStateManager.pushMatrix();
        GlStateManager.translate(PIVOT_X, PIVOT_Y, PIVOT_Z);
        GlStateManager.rotate(doorAngle(furnace, partialTicks), 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(-PIVOT_X, -PIVOT_Y, -PIVOT_Z);
        RenderHelper.disableStandardItemLighting();
        ICClientUtils.bindAtlas();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.BLOCK);
        RenderUtils.renderModelTESRFancy(IFabModels.reverberatoryDoorQuads(false), buffer, furnace.getWorld(), furnace.getPos(), false);
        tessellator.draw();
        RenderHelper.enableStandardItemLighting();
        if (furnace.getIsActive()) { drawGlow(IFabModels.reverberatoryDoorQuads(true)); }
        GlStateManager.popMatrix();
    }

    private void drawChamber(TileEntityReverberatoryFurnaceMaster furnace) {
        ItemStack a = furnace.getInventory().get(TileEntityReverberatoryFurnaceMaster.INPUT_A);
        ItemStack b = furnace.getInventory().get(TileEntityReverberatoryFurnaceMaster.INPUT_B);
        boolean both = !a.isEmpty() && !b.isEmpty();
        boolean glow = furnace.getIsActive();
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0D, 0.0D, CHAMBER_Z);
        if (both) {
            ChamberItems.draw(furnace.getWorld(), a, 0.3D, 0.5D, 0.5D, PAIR_SCALE, glow);
            ChamberItems.draw(furnace.getWorld(), b, 0.7D, 0.5D, 0.5D, PAIR_SCALE, glow);
        }
        else { ChamberItems.draw(furnace.getWorld(), a.isEmpty() ? b : a, 0.5D, 0.5D, 0.5D, SINGLE_SCALE, glow); }
        GlStateManager.popMatrix();
    }

    private void drawGlow(List<BakedQuad> quads) {
        beginLava();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        for (BakedQuad quad : quads) {
            int[] data = quad.getVertexData();
            int size = quad.getFormat().getIntegerSize();
            int uv = quad.getFormat().getUvOffsetById(0) / 4;
            for (int i = 0; i < 4; i++) { buffer.pos(Float.intBitsToFloat(data[size * i]), Float.intBitsToFloat(data[size * i + 1]), Float.intBitsToFloat(data[size * i + 2])).tex(Float.intBitsToFloat(data[size * i + uv]), Float.intBitsToFloat(data[size * i + uv + 1])).endVertex(); }
        }
        tessellator.draw();
        endLava();
    }

    private void drawStreams(TileEntityReverberatoryFurnaceMaster furnace, float partialTicks) {
        float scroll = ((furnace.getWorld().getTotalWorldTime() + partialTicks) * SCROLL_SPEED) % 1.0F;
        beginLava();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        TextureAtlasSprite sprite = lava();
        float v0 = sprite.getMinV() + (sprite.getMaxV() - sprite.getMinV()) * scroll * (1.0F - TEXTURE_SPAN);
        float v1 = v0 + (sprite.getMaxV() - sprite.getMinV()) * TEXTURE_SPAN;
        float u1 = sprite.getMinU() + (sprite.getMaxU() - sprite.getMinU()) * TEXTURE_SPAN;
        stream(buffer, SLAG_STREAM_X, SLAG_STREAM_Z, sprite.getMinU(), u1, v0, v1);
        stream(buffer, PRODUCT_STREAM_X, PRODUCT_STREAM_Z, sprite.getMinU(), u1, v0, v1);
        tessellator.draw();
        endLava();
    }

    private static void stream(BufferBuilder buffer, double x, double z, double u0, double u1, double v0, double v1) {
        buffer.pos(x - STREAM_HALF, FLOOR_Y, z).tex(u0, v1).endVertex();
        buffer.pos(x + STREAM_HALF, FLOOR_Y, z).tex(u1, v1).endVertex();
        buffer.pos(x + STREAM_HALF, SPOUT_Y, z).tex(u1, v0).endVertex();
        buffer.pos(x - STREAM_HALF, SPOUT_Y, z).tex(u0, v0).endVertex();
        buffer.pos(x, FLOOR_Y, z - STREAM_HALF).tex(u0, v1).endVertex();
        buffer.pos(x, FLOOR_Y, z + STREAM_HALF).tex(u1, v1).endVertex();
        buffer.pos(x, SPOUT_Y, z + STREAM_HALF).tex(u1, v0).endVertex();
        buffer.pos(x, SPOUT_Y, z - STREAM_HALF).tex(u0, v0).endVertex();
    }

    private void drawProduct(TileEntityReverberatoryFurnaceMaster furnace) {
        ItemStack stack = furnace.getInventory().get(TileEntityReverberatoryFurnaceSlave.PRODUCT_SLOT);
        if (furnace.isBlockMode() && furnace.getPending() > 0) { drawPending(furnace.getPending()); }
        if (stack.isEmpty()) { return; }
        if (furnace.isBlockMode() && stack.getItem() instanceof ItemBlock) { drawItem(stack, PRODUCT_CENTER_X, FLOOR_Y + INTERIOR_HALF, PRODUCT_CENTER_Z, false, (float)(INTERIOR_HALF * 2.0D)); }
        else { drawItem(stack, PRODUCT_CENTER_X, FLOOR_Y + INGOT_LIFT, PRODUCT_CENTER_Z, true, 1.0F); }
    }

    private void drawSlag(TileEntityReverberatoryFurnaceMaster furnace) {
        ItemStack stack = furnace.getInventory().get(TileEntityReverberatoryFurnaceSlave.SLAG_SLOT);
        if (!stack.isEmpty()) { drawItem(stack, SLAG_CENTER_X, FLOOR_Y + INGOT_LIFT, SLAG_CENTER_Z, true, 1.0F); }
    }

    private void drawPending(int pending) {
        double y = FLOOR_Y + (RIM_Y - FLOOR_Y) * MathHelper.clamp(pending / (double)PENDING_FULL, 0.0D, 1.0D);
        double x0 = PRODUCT_CENTER_X - INTERIOR_HALF;
        double x1 = PRODUCT_CENTER_X + INTERIOR_HALF;
        double z0 = PRODUCT_CENTER_Z - INTERIOR_HALF;
        double z1 = PRODUCT_CENTER_Z + INTERIOR_HALF;
        beginLava();
        TextureAtlasSprite sprite = lava();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        buffer.pos(x0, y, z0).tex(sprite.getMinU(), sprite.getMinV()).endVertex();
        buffer.pos(x0, y, z1).tex(sprite.getMinU(), sprite.getMaxV()).endVertex();
        buffer.pos(x1, y, z1).tex(sprite.getMaxU(), sprite.getMaxV()).endVertex();
        buffer.pos(x1, y, z0).tex(sprite.getMaxU(), sprite.getMinV()).endVertex();
        tessellator.draw();
        endLava();
    }

    private void drawItem(ItemStack stack, double x, double y, double z, boolean flat, float scale) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        if (flat) { GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F); }
        GlStateManager.scale(scale, scale, scale);
        bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        RenderHelper.enableStandardItemLighting();
        Minecraft.getMinecraft().getRenderItem().renderItem(stack, flat ? ItemCameraTransforms.TransformType.GROUND : ItemCameraTransforms.TransformType.NONE);
        GlStateManager.popMatrix();
    }

    private static TextureAtlasSprite lava() { return Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite("minecraft:blocks/lava_still"); }

    private void beginLava() {
        lastX = OpenGlHelper.lastBrightnessX;
        lastY = OpenGlHelper.lastBrightnessY;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
    }

    private void endLava() {
        GlStateManager.enableCull();
        GlStateManager.enableLighting();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lastX, lastY);
    }
}
