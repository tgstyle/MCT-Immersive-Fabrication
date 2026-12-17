package mctmods.immersivefabrication.client.util;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public final class QuadRetexture {
    private static final int STRIDE = DefaultVertexFormat.BLOCK.getIntegerSize();
    private static final int UV = 4;
    private static final float SHEET = 64.0F;
    private static final float TILE = 16.0F;

    private QuadRetexture() {}

    public static BakedQuad apply(BakedQuad quad, int[] source, TextureAtlasSprite sprite, int[] target) {
        TextureAtlasSprite from = quad.getSprite();
        float size = sprite == from ? SHEET : TILE;
        int[] data = quad.getVertices().clone();
        for (int vertex = 0; vertex < 4; vertex++) {
            int at = vertex * STRIDE + UV;
            float x = from.getUOffset(Float.intBitsToFloat(data[at])) * SHEET / 16.0F - source[0] + target[0];
            float y = from.getVOffset(Float.intBitsToFloat(data[at + 1])) * SHEET / 16.0F - source[1] + target[1];
            data[at] = Float.floatToRawIntBits(sprite.getU(x * 16.0F / size));
            data[at + 1] = Float.floatToRawIntBits(sprite.getV(y * 16.0F / size));
        }
        return new BakedQuad(data, quad.getTintIndex(), quad.getDirection(), sprite, quad.isShade(), quad.hasAmbientOcclusion());
    }
}
