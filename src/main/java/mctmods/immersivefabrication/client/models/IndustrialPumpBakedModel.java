package mctmods.immersivefabrication.client.models;

import mctmods.immersivefabrication.common.blocks.metal.structure.logic.IndustrialPumpBlockEntity;
import mctmods.immersivefabrication.common.util.PumpFaces;

import com.immersiveconvergence.api.client.BakedQuadUtils;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

final class IndustrialPumpBakedModel extends BakedModelWrapper<BakedModel> {
    private static final int SIDE = 0;
    private static final int BOTTOM = 1;
    private static final int NONE = 0;
    private static final int IN = 1;
    private static final int[] SIDE_TILE = {32, 0};
    private static final int[] DOWN_TILE = {32, 16};
    private static final int[] UP_TILE = {0, 32};
    private static final int[] ZERO = {0, 0};
    private final List<BakedQuad> quads;
    private final TextureAtlasSprite[][] sprites;
    private final Map<Integer, List<BakedQuad>> cache = new ConcurrentHashMap<>();

    IndustrialPumpBakedModel(BakedModel base, List<BakedQuad> quads, TextureAtlasSprite[][] sprites) {
        super(base);
        this.quads = quads;
        this.sprites = sprites;
    }

    @Override @Nonnull public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @Nonnull RandomSource rand) { return lookup(PumpFaces.DEFAULT_CODE, side); }

    @Override @Nonnull public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @Nonnull RandomSource rand, @Nonnull ModelData data, @Nullable RenderType renderType) {
        Integer code = data.get(IndustrialPumpBlockEntity.FACES);
        return lookup(code == null ? PumpFaces.DEFAULT_CODE : code, side);
    }

    private List<BakedQuad> lookup(int code, @Nullable Direction side) { return side == null ? cache.computeIfAbsent(code, this::build) : List.of(); }

    private List<BakedQuad> build(int code) {
        List<BakedQuad> out = new ArrayList<>(quads.size());
        for (BakedQuad quad : quads) {
            Direction face = quad.getDirection();
            boolean bottom = face == Direction.DOWN;
            int state = PumpFaces.state(code, face);
            if (face == Direction.UP || state == (bottom ? IN : NONE)) { out.add(quad); }
            else if (bottom && state == NONE) { out.add(BakedQuadUtils.retexture(quad, DOWN_TILE, quad.getSprite(), UP_TILE)); }
            else { out.add(BakedQuadUtils.retexture(quad, bottom ? DOWN_TILE : SIDE_TILE, sprites[bottom ? BOTTOM : SIDE][state], ZERO)); }
        }
        return List.copyOf(out);
    }
}
