package mctmods.immersivefabrication.client.renderer;

import mctmods.immersivefabrication.client.models.IFabModels;
import mctmods.immersivefabrication.client.util.ChamberItems;
import mctmods.immersivefabrication.client.util.StoneDoorDraw;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblocks;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.TileEntityReverberatoryFurnaceMaster;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.TileEntityReverberatoryFurnaceSlave;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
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

public class ReverberatoryFurnaceRenderer extends TileEntitySpecialRenderer<TileEntityReverberatoryFurnaceMaster> {
    private static final double PIVOT_X = 0.25D;
    private static final double PIVOT_Y = 0.375D;
    private static final double PIVOT_Z = 0.8125D;
    private static final double FLOOR_Y = -0.75D;
    private static final double RIM_Y = 0.0D;
    private static final double SPOUT_Y = 0.25D;
    private static final double LAVA_Y = SPOUT_Y + 0.01D;
    private static final double CHANNEL_HALF = 0.1875D;
    private static final double SLAG_START_X = 1.875D;
    private static final double PRODUCT_START_Z = -2.875D;
    private static final double SLAG_CENTER_X = 2.5D;
    private static final double SLAG_CENTER_Z = -1.5D;
    private static final double SLAG_STREAM_X = 2.3125D;
    private static final double SLAG_STREAM_Z = -1.5D;
    private static final double PRODUCT_CENTER_X = 0.5D;
    private static final double PRODUCT_CENTER_Z = -3.5D;
    private static final double PRODUCT_STREAM_X = 0.5D;
    private static final double PRODUCT_STREAM_Z = -3.3125D;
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

    private void drawDoor(TileEntityReverberatoryFurnaceMaster furnace, float partialTicks) { StoneDoorDraw.draw(IFabModels.reverberatoryDoorQuads(furnace.getIsActive()), furnace.getWorld(), furnace.getPos(), PIVOT_X, PIVOT_Y, PIVOT_Z, furnace.getDoor().angle(furnace.getWorld().getTotalWorldTime(), partialTicks)); }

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

    private void drawStreams(TileEntityReverberatoryFurnaceMaster furnace, float partialTicks) {
        float scroll = ((furnace.getWorld().getTotalWorldTime() + partialTicks) * SCROLL_SPEED) % 1.0F;
        beginLava();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        TextureAtlasSprite sprite = lava();
        float v0 = sprite.getMinV() + (sprite.getMaxV() - sprite.getMinV()) * (1.0F - scroll) * (1.0F - TEXTURE_SPAN);
        float v1 = v0 + (sprite.getMaxV() - sprite.getMinV()) * TEXTURE_SPAN;
        float u1 = sprite.getMinU() + (sprite.getMaxU() - sprite.getMinU()) * TEXTURE_SPAN;
        if (furnace.isSlagging()) { stream(buffer, SLAG_START_X, SLAG_STREAM_Z, SLAG_STREAM_X, SLAG_STREAM_Z, sprite.getMinU(), u1, v0, v1); }
        stream(buffer, PRODUCT_STREAM_X, PRODUCT_START_Z, PRODUCT_STREAM_X, PRODUCT_STREAM_Z, sprite.getMinU(), u1, v0, v1);
        tessellator.draw();
        endLava();
    }

    private static void stream(BufferBuilder buffer, double startX, double startZ, double x, double z, double u0, double u1, double v0, double v1) {
        double length = Math.hypot(x - startX, z - startZ);
        double px = -(z - startZ) / length * CHANNEL_HALF;
        double pz = (x - startX) / length * CHANNEL_HALF;
        buffer.pos(startX - px, LAVA_Y, startZ - pz).tex(u0, v0).endVertex();
        buffer.pos(startX + px, LAVA_Y, startZ + pz).tex(u1, v0).endVertex();
        double rx = pz / CHANNEL_HALF * STREAM_HALF;
        double rz = -px / CHANNEL_HALF * STREAM_HALF;
        double cx = x + rx;
        double cz = z + rz;
        double ex = cx + rx;
        double ez = cz + rz;
        buffer.pos(ex + px, LAVA_Y, ez + pz).tex(u1, v1).endVertex();
        buffer.pos(ex - px, LAVA_Y, ez - pz).tex(u0, v1).endVertex();
        fall(buffer, cx - px - rx, cz - pz - rz, cx + px - rx, cz + pz - rz, u0, u1, v0, v1);
        fall(buffer, cx + px - rx, cz + pz - rz, cx + px + rx, cz + pz + rz, u0, u1, v0, v1);
        fall(buffer, cx + px + rx, cz + pz + rz, cx - px + rx, cz - pz + rz, u0, u1, v0, v1);
        fall(buffer, cx - px + rx, cz - pz + rz, cx - px - rx, cz - pz - rz, u0, u1, v0, v1);
    }

    private static void fall(BufferBuilder buffer, double ax, double az, double bx, double bz, double u0, double u1, double v0, double v1) {
        buffer.pos(ax, FLOOR_Y, az).tex(u0, v1).endVertex();
        buffer.pos(bx, FLOOR_Y, bz).tex(u1, v1).endVertex();
        buffer.pos(bx, LAVA_Y, bz).tex(u1, v0).endVertex();
        buffer.pos(ax, LAVA_Y, az).tex(u0, v0).endVertex();
    }

    private void drawProduct(TileEntityReverberatoryFurnaceMaster furnace) {
        if (furnace.isBlockMode() && furnace.getPending() > 0) { drawPending(furnace.getPending()); }
        drawBasinStack(furnace.getInventory().get(TileEntityReverberatoryFurnaceSlave.PRODUCT_SLOT));
        drawBasinStack(furnace.getInventory().get(TileEntityReverberatoryFurnaceSlave.LEFTOVER_SLOT));
    }

    private void drawBasinStack(ItemStack stack) {
        if (stack.isEmpty()) { return; }
        if (stack.getItem() instanceof ItemBlock) { drawItem(stack, PRODUCT_CENTER_X, FLOOR_Y + INTERIOR_HALF, PRODUCT_CENTER_Z, false, (float)(INTERIOR_HALF * 2.0D)); }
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
