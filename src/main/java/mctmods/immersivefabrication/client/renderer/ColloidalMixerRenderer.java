package mctmods.immersivefabrication.client.renderer;

import mctmods.immersivefabrication.client.models.multiblock.ColloidalMixerModels;
import mctmods.immersivefabrication.client.util.StoneDoorDraw;
import mctmods.immersivefabrication.client.util.StoneRender;
import mctmods.immersivefabrication.common.multiblocks.metal.logic.ColloidalMixerLogic;

import com.immersiveconvergence.api.multiblock.blocks.registry.MultiblockBlockEntityMaster;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;
import java.util.List;
import java.util.Random;
import javax.annotation.Nonnull;

public class ColloidalMixerRenderer implements BlockEntityRenderer<MultiblockBlockEntityMaster<ColloidalMixerLogic.State>> {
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

    @Override public void render(@Nonnull MultiblockBlockEntityMaster<ColloidalMixerLogic.State> mixer, float partialTicks, @Nonnull PoseStack poseStack, @Nonnull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = mixer.getLevel();
        ColloidalMixerLogic.State state = mixer.getHelper().getState();
        if (level == null) { return; }
        Direction facing = mixer.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
        double time = level.getGameTime() + (double)partialTicks;
        float armAngle = state.armAngle(time);
        float swirlAngle = state.swirlAngle(time);
        BlockPos lightPos = mixer.getBlockPos().above();
        StoneRender.pushFacing(poseStack, facing);
        StoneDoorDraw.draw(ColloidalMixerModels.ARM, lightPos, level, AXIS_X, 0.0D, AXIS_Z, armAngle, poseStack, buffer, LevelRenderer.getLightColor(level, lightPos));
        drawFluids(state, level, lightPos, poseStack, buffer, swirlAngle, time);
        poseStack.popPose();
    }

    private static void drawFluids(ColloidalMixerLogic.State state, Level level, BlockPos lightPos, PoseStack poseStack, MultiBufferSource buffer, float swirlAngle, double time) {
        FluidStack output = state.getBatchOutput();
        FluidStack contents = output.isEmpty() ? state.getVessel().getFluid() : output;
        if (contents.isEmpty()) { return; }
        double surface = BOTTOM_Y + FILL_HEIGHT * contents.getAmount() / ColloidalMixerLogic.VESSEL;
        double half = Math.min(FULL_HALF, BOTTOM_HALF + (surface - BOTTOM_Y) * WIDENING);
        List<FluidStack> inputs = state.getBatchInputs();
        FluidStack first = output.isEmpty() || inputs.isEmpty() ? contents : inputs.get(0);
        FluidStack second = output.isEmpty() || inputs.isEmpty() ? contents : inputs.get(inputs.size() - 1);
        float share = output.isEmpty() ? 0.0F : state.getProgress() / (float)ColloidalMixerLogic.BATCH_TICKS;
        VertexConsumer consumer = buffer.getBuffer(RenderType.translucent());
        PoseStack.Pose pose = poseStack.last();
        int light = LevelRenderer.getLightColor(level, lightPos);
        Paint[] paints = {still(consumer, pose, light, first), still(consumer, pose, light, second), still(consumer, pose, light, contents)};
        surface(paints, share, swirlAngle, surface, half);
        if (output.isEmpty() || !state.isMixing()) { return; }
        Paint feed = flowing(consumer, pose, light, first);
        stream(feed, FEED_X, FEED_Z, FEED_HALF, reaches(FEED_X, FEED_Z, half) ? surface : FEED_FUNNEL, FEED_TOP, time, OPAQUE);
        double returnBottom = reaches(RETURN_X, RETURN_Z, half) ? surface : RETURN_FUNNEL;
        stream(feed, RETURN_X, RETURN_Z, RETURN_HALF, returnBottom, RETURN_TOP, time, OPAQUE);
        stream(flowing(consumer, pose, light, output), RETURN_X, RETURN_Z, RETURN_HALF, returnBottom, RETURN_TOP, time, (int)(share * OPAQUE));
    }

    private static void surface(Paint[] paints, float share, float swirlAngle, double y, double half) {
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
                cell(paint, x0, z0, size, y);
            }
        }
    }

    private static int patch(double position) { return Mth.floor(position / PATCH_SIZE) + PATCHES / 2; }

    private static void cell(Paint paint, double x0, double z0, double size, double y) {
        int blockX = Mth.floor(x0 + size / 2.0D);
        int blockZ = Mth.floor(z0 + size / 2.0D);
        float u0 = paint.sprite.getU((x0 - blockX) * 16.0D);
        float u1 = paint.sprite.getU((x0 + size - blockX) * 16.0D);
        float v0 = paint.sprite.getV((z0 - blockZ) * 16.0D);
        float v1 = paint.sprite.getV((z0 + size - blockZ) * 16.0D);
        paint.vertex(x0, y, z0, u0, v0, OPAQUE);
        paint.vertex(x0, y, z0 + size, u0, v1, OPAQUE);
        paint.vertex(x0 + size, y, z0 + size, u1, v1, OPAQUE);
        paint.vertex(x0 + size, y, z0, u1, v0, OPAQUE);
    }

    private static boolean reaches(double x, double z, double half) { return Math.max(Math.abs(x - AXIS_X), Math.abs(z - AXIS_Z)) <= half; }

    private static void stream(Paint paint, double x, double z, double half, double bottom, double top, double time, int alpha) {
        float u0 = paint.sprite.getU0();
        float u1 = paint.sprite.getU(half * 2.0D * FLOW_U_PER_BLOCK);
        double start = -(top * FLOW_V_PER_BLOCK + time * FLOW_SPEED);
        double end = start + (top - bottom) * FLOW_V_PER_BLOCK;
        double from = start;
        while (from < end) {
            double wrap = Math.floor(from);
            double to = Math.min(end, wrap + 1.0D);
            double high = top - (from - start) / FLOW_V_PER_BLOCK;
            double low = top - (to - start) / FLOW_V_PER_BLOCK;
            float v0 = paint.sprite.getV((from - wrap) * 16.0D);
            float v1 = paint.sprite.getV((to - wrap) * 16.0D);
            side(paint, x - half, z + half, x + half, z + half, low, high, u0, u1, v0, v1, alpha);
            side(paint, x + half, z + half, x + half, z - half, low, high, u0, u1, v0, v1, alpha);
            side(paint, x + half, z - half, x - half, z - half, low, high, u0, u1, v0, v1, alpha);
            side(paint, x - half, z - half, x - half, z + half, low, high, u0, u1, v0, v1, alpha);
            from = to;
        }
    }

    private static void side(Paint paint, double ax, double az, double bx, double bz, double low, double high, float u0, float u1, float v0, float v1, int alpha) {
        paint.vertex(ax, low, az, u0, v1, alpha);
        paint.vertex(bx, low, bz, u1, v1, alpha);
        paint.vertex(bx, high, bz, u1, v0, alpha);
        paint.vertex(ax, high, az, u0, v0, alpha);
    }

    private static Paint still(VertexConsumer consumer, PoseStack.Pose pose, int light, FluidStack fluid) { return paint(consumer, pose, light, fluid, IClientFluidTypeExtensions.of(fluid.getFluid()).getStillTexture(fluid)); }

    private static Paint flowing(VertexConsumer consumer, PoseStack.Pose pose, int light, FluidStack fluid) { return paint(consumer, pose, light, fluid, IClientFluidTypeExtensions.of(fluid.getFluid()).getFlowingTexture(fluid)); }

    private static Paint paint(VertexConsumer consumer, PoseStack.Pose pose, int light, FluidStack fluid, ResourceLocation texture) {
        int glow = Math.max(LightTexture.block(light), fluid.getFluid().getFluidType().getLightLevel(fluid));
        return new Paint(consumer, pose, StoneRender.sprite(texture), IClientFluidTypeExtensions.of(fluid.getFluid()).getTintColor(fluid), LightTexture.pack(glow, LightTexture.sky(light)));
    }

    private static float[] rolls(long seed) {
        Random random = new Random(seed);
        float[] rolls = new float[PATCHES * PATCHES];
        for (int i = 0; i < rolls.length; i++) { rolls[i] = random.nextFloat(); }
        return rolls;
    }

    private record Paint(VertexConsumer consumer, PoseStack.Pose pose, TextureAtlasSprite sprite, int color, int light) {
        private void vertex(double x, double y, double z, float u, float v, int alpha) { consumer.vertex(pose.pose(), (float)x, (float)y, (float)z).color(color >> 16 & 255, color >> 8 & 255, color & 255, alpha).uv(u, v).uv2(light).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex(); }
    }
}
