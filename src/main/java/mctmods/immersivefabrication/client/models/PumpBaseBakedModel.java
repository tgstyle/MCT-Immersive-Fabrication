package mctmods.immersivefabrication.client.models;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.blocks.metal.structure.StructureBlock;
import mctmods.immersivefabrication.common.util.PumpFaces;

import com.google.common.collect.ImmutableList;
import com.immersiveconvergence.api.block.ICSideConfig;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.common.property.IExtendedBlockState;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

final class PumpBaseBakedModel extends BakedModelWrapper<IBakedModel> {
    private static final int SIDE = 0;
    private static final int BOTTOM = 1;
    private static final int NONE = 0;
    private static final int IN = 1;
    private static final int OUT = 2;
    private static final int[] SIDE_TILE = {32, 0};
    private static final int[] DOWN_TILE = {32, 16};
    private static final int[] UP_TILE = {0, 32};
    private static final int[] ZERO = {0, 0};
    private final List<BakedQuad> quads;
    private final TextureAtlasSprite[][] sprites = new TextureAtlasSprite[2][ICSideConfig.values().length];
    private final Map<Integer, List<BakedQuad>> cache = new ConcurrentHashMap<>();

    PumpBaseBakedModel(IBakedModel base, Function<ResourceLocation, TextureAtlasSprite> getter) {
        super(base);
        quads = base.getQuads(null, null, 0);
        sprites[SIDE][IN] = getter.apply(sideIn());
        sprites[SIDE][OUT] = getter.apply(sideOut());
        sprites[BOTTOM][OUT] = getter.apply(bottomOut());
    }

    private static ResourceLocation sideIn() { return texture("side", ICSideConfig.values()[IN]); }

    private static ResourceLocation sideOut() { return texture("side", ICSideConfig.values()[OUT]); }

    private static ResourceLocation bottomOut() { return texture("bottom", ICSideConfig.values()[OUT]); }

    static void registerSprites(TextureMap map) {
        map.registerSprite(sideIn());
        map.registerSprite(sideOut());
        map.registerSprite(bottomOut());
    }

    private static ResourceLocation texture(String kind, ICSideConfig config) { return new ResourceLocation(ImmersiveFabrication.MODID, "blocks/industrial_pump_" + kind + "_" + config.getTextureName()); }

    private static int[] tile(EnumFacing face) { return face == EnumFacing.DOWN ? DOWN_TILE : face == EnumFacing.UP ? UP_TILE : SIDE_TILE; }

    private static BakedQuad remap(BakedQuad quad, int[] from, TextureAtlasSprite to, int[] target) {
        TextureAtlasSprite sheet = quad.getSprite();
        VertexFormat format = quad.getFormat();
        int[] data = quad.getVertexData().clone();
        int stride = format.getIntegerSize();
        int offset = format.getUvOffsetById(0) / 4;
        for (int i = offset; i < data.length; i += stride) {
            float x = (Float.intBitsToFloat(data[i]) - sheet.getMinU()) / (sheet.getMaxU() - sheet.getMinU()) * sheet.getIconWidth() - from[0] + target[0];
            float y = (Float.intBitsToFloat(data[i + 1]) - sheet.getMinV()) / (sheet.getMaxV() - sheet.getMinV()) * sheet.getIconHeight() - from[1] + target[1];
            data[i] = Float.floatToRawIntBits(to.getMinU() + (to.getMaxU() - to.getMinU()) * x / to.getIconWidth());
            data[i + 1] = Float.floatToRawIntBits(to.getMinV() + (to.getMaxV() - to.getMinV()) * y / to.getIconHeight());
        }
        return new BakedQuad(data, quad.getTintIndex(), quad.getFace(), to, quad.shouldApplyDiffuseLighting(), format);
    }

    @Override @Nonnull public List<BakedQuad> getQuads(@Nullable IBlockState state, @Nullable EnumFacing side, long rand) {
        if (side != null) { return Collections.emptyList(); }
        Integer shape = state instanceof IExtendedBlockState ? ((IExtendedBlockState)state).getValue(StructureBlock.SHAPE) : null;
        return cache.computeIfAbsent(shape == null ? PumpFaces.DEFAULT_CODE : shape, this::build);
    }

    private List<BakedQuad> build(int code) {
        ImmutableList.Builder<BakedQuad> out = ImmutableList.builder();
        for (BakedQuad quad : quads) {
            EnumFacing face = quad.getFace();
            int state = PumpFaces.state(code, face);
            boolean bottom = face == EnumFacing.DOWN;
            if (face == EnumFacing.UP || state == (bottom ? IN : NONE)) { out.add(quad); }
            else if (bottom && state == NONE) { out.add(remap(quad, DOWN_TILE, quad.getSprite(), UP_TILE)); }
            else { out.add(remap(quad, tile(face), sprites[bottom ? BOTTOM : SIDE][state], ZERO)); }
        }
        return out.build();
    }
}
