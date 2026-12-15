package mctmods.immersivefabrication.client.renderer;

import mctmods.immersivefabrication.client.models.IFabModels;
import mctmods.immersivefabrication.client.util.ChamberItems;
import mctmods.immersivefabrication.client.util.StoneDoorDraw;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblocks;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.TileEntityCokeOvenMaster;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

import javax.annotation.Nonnull;

public class CokeOvenRenderer extends TileEntitySpecialRenderer<TileEntityCokeOvenMaster> {
    private static final double PIVOT_X = 0.0D;
    private static final double PIVOT_Y = 0.5D;
    private static final double PIVOT_Z = 1.0D;
    private static final double CHAMBER_Z = -1.0D;
    private static final float ITEM_SCALE = 0.6F;
    private static final float FIRE_MIN = 0.15F;
    private static final float FIRE_MAX = 0.85F;
    private static final float FIRE_HEIGHT = 0.7F;

    @Override public void render(@Nonnull TileEntityCokeOvenMaster oven, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        if (oven.isDummy() || !oven.formed || !oven.getWorld().isBlockLoaded(oven.getPos(), false)) { return; }
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5D, y + 0.5D, z + 0.5D);
        GlStateManager.rotate(StoneMultiblocks.yRotation(oven.getFacing()), 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(-0.5D, -0.5D, -0.5D);
        drawDoor(oven, partialTicks);
        GlStateManager.translate(0.0D, 0.0D, CHAMBER_Z);
        drawChamber(oven);
        if (oven.getFire() > 0) { drawFire(); }
        GlStateManager.popMatrix();
    }

    private void drawDoor(TileEntityCokeOvenMaster oven, float partialTicks) { StoneDoorDraw.draw(IFabModels.cokeOvenDoorQuads(oven.getIsActive()), oven.getWorld(), oven.getPos(), PIVOT_X, PIVOT_Y, PIVOT_Z, oven.getDoor().angle(oven.getWorld().getTotalWorldTime(), partialTicks)); }

    private void drawChamber(TileEntityCokeOvenMaster oven) {
        ChamberItems.draw(oven.getWorld(), oven.getChamber(), 0.5D, 0.5D, 0.5D, ITEM_SCALE, oven.getIsActive());
    }

    private void drawFire() {
        TextureAtlasSprite sprite = Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite("minecraft:blocks/fire_layer_0");
        float lastX = OpenGlHelper.lastBrightnessX;
        float lastY = OpenGlHelper.lastBrightnessY;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        double u0 = sprite.getMinU();
        double u1 = sprite.getMaxU();
        double v0 = sprite.getMinV();
        double v1 = sprite.getMaxV();
        float y1 = FIRE_MIN + FIRE_HEIGHT;
        buffer.pos(FIRE_MIN, FIRE_MIN, FIRE_MIN).tex(u1, v1).endVertex();
        buffer.pos(FIRE_MAX, FIRE_MIN, FIRE_MAX).tex(u0, v1).endVertex();
        buffer.pos(FIRE_MAX, y1, FIRE_MAX).tex(u0, v0).endVertex();
        buffer.pos(FIRE_MIN, y1, FIRE_MIN).tex(u1, v0).endVertex();
        buffer.pos(FIRE_MAX, FIRE_MIN, FIRE_MIN).tex(u1, v1).endVertex();
        buffer.pos(FIRE_MIN, FIRE_MIN, FIRE_MAX).tex(u0, v1).endVertex();
        buffer.pos(FIRE_MIN, y1, FIRE_MAX).tex(u0, v0).endVertex();
        buffer.pos(FIRE_MAX, y1, FIRE_MIN).tex(u1, v0).endVertex();
        tessellator.draw();
        GlStateManager.enableCull();
        GlStateManager.enableLighting();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lastX, lastY);
    }
}
