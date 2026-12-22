package mctmods.immersivefabrication.client.renderer;

import mctmods.immersivefabrication.client.models.IFabModels;
import mctmods.immersivefabrication.client.util.StoneDoorDraw;
import mctmods.immersivefabrication.common.tileentities.TileEntityColloidalMixerMaster;
import mctmods.immersivefabrication.common.util.StoneMultiblocks;

import com.immersiveconvergence.api.client.ICClientUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;
import org.lwjgl.opengl.GL11;
import java.util.List;
import java.util.Random;
import javax.annotation.Nonnull;

public class ColloidalMixerRenderer extends TileEntitySpecialRenderer<TileEntityColloidalMixerMaster> {
    private static final double AXIS_X = 0.0D;
    private static final double AXIS_Z = 1.0D;
    private static final double BOTTOM_Y = 1.5625D;
    private static final double FILL_HEIGHT = 0.9375D;
    private static final double BOTTOM_HALF = 0.125D;
    private static final double WIDENING = 1.7333D;
    private static final double FULL_HALF = 0.9375D;
    private static final int CELLS = 16;
    private static final int PATCHES = 12;
    private static final double PATCH_SIZE = 0.25D;
    private static final float[] PRODUCT_ROLLS = rolls(8131L);
    private static final float[] INPUT_ROLLS = rolls(2957L);
    private static final double FEED_X = 0.0D;
    private static final double FEED_Z = 0.1875D;
    private static final double FEED_HALF = 0.0625D;
    private static final double FEED_TOP = 2.875D;
    private static final double FEED_FUNNEL = 1.92D;
    private static final double RETURN_X = 0.8125D;
    private static final double RETURN_Z = 1.75D;
    private static final double RETURN_HALF = 0.125D;
    private static final double RETURN_TOP = 2.75D;
    private static final double RETURN_FUNNEL = 1.96D;
    private static final double FLOW_V_PER_BLOCK = 0.5D;
    private static final double FLOW_U_PER_BLOCK = 8.0D;
    private static final double FLOW_SPEED = 0.04D;
    private static final int OPAQUE = 255;

    @Override public void render(@Nonnull TileEntityColloidalMixerMaster mixer, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        if (mixer.isDummy() || !mixer.formed || !mixer.getWorld().isBlockLoaded(mixer.getPos(), false)) { return; }
        double time = mixer.getWorld().getTotalWorldTime() + (double)partialTicks;
        float armAngle = mixer.armAngle(time);
        float swirlAngle = mixer.swirlAngle(time);
        boolean blend = GL11.glIsEnabled(GL11.GL_BLEND);
        int texture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5D, y + 0.5D, z + 0.5D);
        GlStateManager.rotate(StoneMultiblocks.yRotation(mixer.getFacing()), 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(-0.5D, -0.5D, -0.5D);
        StoneDoorDraw.draw(IFabModels.colloidalMixerArmQuads(), mixer.getWorld(), mixer.getPos().up(), AXIS_X, 0.0D, AXIS_Z, armAngle);
        drawFluids(mixer, swirlAngle, time);
        GlStateManager.popMatrix();
        if (!blend) { GlStateManager.disableBlend(); }
        GlStateManager.bindTexture(texture);
    }

    private static void drawFluids(TileEntityColloidalMixerMaster mixer, float swirlAngle, double time) {
        FluidStack output = mixer.getBatchOutput();
        FluidStack contents = output == null ? mixer.getVessel().getFluid() : output;
        if (contents == null || contents.amount <= 0) { return; }
        World world = mixer.getWorld();
        BlockPos lightPos = mixer.getPos().up();
        double surface = BOTTOM_Y + FILL_HEIGHT * contents.amount / TileEntityColloidalMixerMaster.VESSEL;
        double half = Math.min(FULL_HALF, BOTTOM_HALF + (surface - BOTTOM_Y) * WIDENING);
        List<FluidStack> inputs = mixer.getBatchInputs();
        FluidStack first = output == null || inputs.isEmpty() ? contents : inputs.get(0);
        FluidStack second = output == null || inputs.isEmpty() ? contents : inputs.get(inputs.size() - 1);
        float share = output == null ? 0.0F : mixer.getProgress() / (float)TileEntityColloidalMixerMaster.BATCH_TICKS;
        RenderHelper.disableStandardItemLighting();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        ICClientUtils.bindAtlas();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.BLOCK);
        Paint[] paints = {still(world, lightPos, first), still(world, lightPos, second), still(world, lightPos, contents)};
        surface(buffer, paints, share, swirlAngle, surface, half);
        if (output != null && mixer.isMixing()) {
            Paint feed = flowing(world, lightPos, first);
            stream(buffer, feed, FEED_X, FEED_Z, FEED_HALF, reaches(FEED_X, FEED_Z, half) ? surface : FEED_FUNNEL, FEED_TOP, time, OPAQUE);
            double returnBottom = reaches(RETURN_X, RETURN_Z, half) ? surface : RETURN_FUNNEL;
            stream(buffer, feed, RETURN_X, RETURN_Z, RETURN_HALF, returnBottom, RETURN_TOP, time, OPAQUE);
            stream(buffer, flowing(world, lightPos, output), RETURN_X, RETURN_Z, RETURN_HALF, returnBottom, RETURN_TOP, time, (int)(share * OPAQUE));
        }
        tessellator.draw();
        RenderHelper.enableStandardItemLighting();
    }

    private static void surface(BufferBuilder buffer, Paint[] paints, float share, float swirlAngle, double y, double half) {
        double cos = Math.cos(Math.toRadians(swirlAngle));
        double sin = Math.sin(Math.toRadians(swirlAngle));
        double size = half * 2.0D / CELLS;
        for (int i = 0; i < CELLS; i++) {
            for (int j = 0; j < CELLS; j++) {
                double across = (i + 0.5D) * 2.0D / CELLS - 1.0D;
                double along = (j + 0.5D) * 2.0D / CELLS - 1.0D;
                int patch = patch(across * cos - along * sin) * PATCHES + patch(across * sin + along * cos);
                Paint paint = PRODUCT_ROLLS[patch] < share ? paints[2] : paints[INPUT_ROLLS[patch] < 0.5F ? 0 : 1];
                double x0 = AXIS_X - half + i * size;
                double z0 = AXIS_Z - half + j * size;
                cell(buffer, paint, x0, z0, size, y);
            }
        }
    }

    private static int patch(double position) { return MathHelper.floor(position / PATCH_SIZE) + PATCHES / 2; }

    private static void cell(BufferBuilder buffer, Paint paint, double x0, double z0, double size, double y) {
        int blockX = MathHelper.floor(x0 + size / 2.0D);
        int blockZ = MathHelper.floor(z0 + size / 2.0D);
        double u0 = paint.sprite.getInterpolatedU((x0 - blockX) * 16.0D);
        double u1 = paint.sprite.getInterpolatedU((x0 + size - blockX) * 16.0D);
        double v0 = paint.sprite.getInterpolatedV((z0 - blockZ) * 16.0D);
        double v1 = paint.sprite.getInterpolatedV((z0 + size - blockZ) * 16.0D);
        paint.vertex(buffer, x0, y, z0, u0, v0, OPAQUE);
        paint.vertex(buffer, x0, y, z0 + size, u0, v1, OPAQUE);
        paint.vertex(buffer, x0 + size, y, z0 + size, u1, v1, OPAQUE);
        paint.vertex(buffer, x0 + size, y, z0, u1, v0, OPAQUE);
    }

    private static boolean reaches(double x, double z, double half) { return Math.max(Math.abs(x - AXIS_X), Math.abs(z - AXIS_Z)) <= half; }

    private static void stream(BufferBuilder buffer, Paint paint, double x, double z, double half, double bottom, double top, double time, int alpha) {
        double u0 = paint.sprite.getMinU();
        double u1 = paint.sprite.getInterpolatedU(half * 2.0D * FLOW_U_PER_BLOCK);
        double start = -(top * FLOW_V_PER_BLOCK + time * FLOW_SPEED);
        double end = start + (top - bottom) * FLOW_V_PER_BLOCK;
        double from = start;
        while (from < end) {
            double wrap = Math.floor(from);
            double to = Math.min(end, wrap + 1.0D);
            double high = top - (from - start) / FLOW_V_PER_BLOCK;
            double low = top - (to - start) / FLOW_V_PER_BLOCK;
            double v0 = paint.sprite.getInterpolatedV((from - wrap) * 16.0D);
            double v1 = paint.sprite.getInterpolatedV((to - wrap) * 16.0D);
            side(buffer, paint, x - half, z + half, x + half, z + half, low, high, u0, u1, v0, v1, alpha);
            side(buffer, paint, x + half, z + half, x + half, z - half, low, high, u0, u1, v0, v1, alpha);
            side(buffer, paint, x + half, z - half, x - half, z - half, low, high, u0, u1, v0, v1, alpha);
            side(buffer, paint, x - half, z - half, x - half, z + half, low, high, u0, u1, v0, v1, alpha);
            from = to;
        }
    }

    private static void side(BufferBuilder buffer, Paint paint, double ax, double az, double bx, double bz, double low, double high, double u0, double u1, double v0, double v1, int alpha) {
        paint.vertex(buffer, ax, low, az, u0, v1, alpha);
        paint.vertex(buffer, bx, low, bz, u1, v1, alpha);
        paint.vertex(buffer, bx, high, bz, u1, v0, alpha);
        paint.vertex(buffer, ax, high, az, u0, v0, alpha);
    }

    private static Paint still(World world, BlockPos pos, FluidStack fluid) { return new Paint(world, pos, fluid, fluid.getFluid().getStill(fluid)); }

    private static Paint flowing(World world, BlockPos pos, FluidStack fluid) { return new Paint(world, pos, fluid, fluid.getFluid().getFlowing(fluid)); }

    private static float[] rolls(long seed) {
        Random random = new Random(seed);
        float[] rolls = new float[PATCHES * PATCHES];
        for (int i = 0; i < rolls.length; i++) { rolls[i] = random.nextFloat(); }
        return rolls;
    }

    private static final class Paint {
        private final TextureAtlasSprite sprite;
        private final int color;
        private final int light;

        private Paint(World world, BlockPos pos, FluidStack fluid, ResourceLocation texture) {
            sprite = Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(texture.toString());
            color = fluid.getFluid().getColor(fluid);
            light = world.getCombinedLight(pos, fluid.getFluid().getLuminosity(fluid));
        }

        private void vertex(BufferBuilder buffer, double x, double y, double z, double u, double v, int alpha) { buffer.pos(x, y, z).color(color >> 16 & 255, color >> 8 & 255, color & 255, alpha).tex(u, v).lightmap(light >> 16 & 65535, light & 65535).endVertex(); }
    }
}
