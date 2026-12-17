package mctmods.immersivefabrication.client.renderer;

import mctmods.immersivefabrication.client.models.multiblock.ReverberatoryFurnaceModels;
import mctmods.immersivefabrication.client.util.ChamberItems;
import mctmods.immersivefabrication.client.util.StoneDoorDraw;
import mctmods.immersivefabrication.client.util.StoneRender;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.ReverberatoryFurnaceLogic;

import com.immersiveconvergence.api.multiblock.blocks.registry.MultiblockBlockEntityMaster;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import javax.annotation.Nonnull;

public class ReverberatoryFurnaceRenderer implements BlockEntityRenderer<MultiblockBlockEntityMaster<ReverberatoryFurnaceLogic.State>> {
    private static final double PIVOT_X = 0.25D;
    private static final double PIVOT_Y = 0.375D;
    private static final double PIVOT_Z = 0.8125D;
    private static final double CHAMBER_Z = -1.0D;
    private static final double PAIR_LEFT_X = 0.3D;
    private static final double PAIR_RIGHT_X = 0.7D;
    private static final float SINGLE_SCALE = 0.6F;
    private static final float PAIR_SCALE = 0.4F;
    private static final float FLOOR_Y = -0.75F;
    private static final float RIM_Y = 0.0F;
    private static final float SPOUT_Y = 0.25F;
    private static final float LAVA_Y = SPOUT_Y + 0.01F;
    private static final float CHANNEL_HALF = 0.1875F;
    private static final float SLAG_START_X = 1.875F;
    private static final float PRODUCT_START_Z = -2.875F;
    private static final double SLAG_CENTER_X = 2.5D;
    private static final double SLAG_CENTER_Z = -1.5D;
    private static final float SLAG_STREAM_X = 2.3125F;
    private static final float SLAG_STREAM_Z = -1.5F;
    private static final double PRODUCT_CENTER_X = 0.5D;
    private static final double PRODUCT_CENTER_Z = -3.5D;
    private static final float PRODUCT_STREAM_X = 0.5F;
    private static final float PRODUCT_STREAM_Z = -3.3125F;
    private static final float INTERIOR_HALF = 0.375F;
    private static final float STREAM_HALF = 0.06F;
    private static final double INGOT_LIFT = 0.03D;
    private static final float SCROLL_SPEED = 0.04F;
    private static final float TEXTURE_SPAN = 0.25F;
    private static final int PENDING_FULL = 9;
    private static final ResourceLocation LAVA_SPRITE = ResourceLocation.fromNamespaceAndPath("minecraft", "block/lava_still");

    @Override public void render(@Nonnull MultiblockBlockEntityMaster<ReverberatoryFurnaceLogic.State> furnace, float partialTicks, @Nonnull PoseStack poseStack, @Nonnull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = furnace.getLevel();
        ReverberatoryFurnaceLogic.State state = furnace.getHelper().getState();
        if (level == null) { return; }
        Direction facing = furnace.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
        StoneRender.pushFacing(poseStack, facing);
        drawDoor(furnace.getBlockPos(), level, state, partialTicks, poseStack, buffer, packedLight);
        drawChamber(furnace.getBlockPos(), level, state, partialTicks, poseStack, buffer, packedLight);
        if (state.isStreaming()) { drawStreams(state, level, partialTicks, poseStack, buffer.getBuffer(RenderType.cutout())); }
        drawProduct(state, level, furnace.getBlockPos(), poseStack, buffer, packedLight);
        drawSlag(state, level, furnace.getBlockPos(), poseStack, buffer, packedLight);
        poseStack.popPose();
    }

    private static void drawDoor(BlockPos pos, Level level, ReverberatoryFurnaceLogic.State state, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        StoneDoorDraw.draw(state.isActive() ? ReverberatoryFurnaceModels.DOOR_ACTIVE : ReverberatoryFurnaceModels.DOOR, pos, level, PIVOT_X, PIVOT_Y, PIVOT_Z, state.getDoor().angle(level, partialTicks), poseStack, buffer, packedLight);
    }

    private static void drawChamber(BlockPos pos, Level level, ReverberatoryFurnaceLogic.State state, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        ItemStack first = state.getInventory().get(ReverberatoryFurnaceLogic.INPUT_A);
        ItemStack second = state.getInventory().get(ReverberatoryFurnaceLogic.INPUT_B);
        boolean glow = state.isActive();
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.0D, CHAMBER_Z);
        if (!first.isEmpty() && !second.isEmpty()) {
            ChamberItems.draw(first, level, pos, PAIR_LEFT_X, 0.5D, 0.5D, PAIR_SCALE, glow, partialTicks, poseStack, buffer, packedLight);
            ChamberItems.draw(second, level, pos, PAIR_RIGHT_X, 0.5D, 0.5D, PAIR_SCALE, glow, partialTicks, poseStack, buffer, packedLight);
        }
        else { ChamberItems.draw(first.isEmpty() ? second : first, level, pos, 0.5D, 0.5D, 0.5D, SINGLE_SCALE, glow, partialTicks, poseStack, buffer, packedLight); }
        poseStack.popPose();
    }

    private static void drawStreams(ReverberatoryFurnaceLogic.State state, Level level, float partialTicks, PoseStack poseStack, VertexConsumer consumer) {
        float scroll = ((level.getGameTime() + partialTicks) * SCROLL_SPEED) % 1.0F;
        TextureAtlasSprite sprite = lava();
        float span = sprite.getV1() - sprite.getV0();
        float v0 = sprite.getV0() + span * (1.0F - scroll) * (1.0F - TEXTURE_SPAN);
        float v1 = v0 + span * TEXTURE_SPAN;
        float u1 = sprite.getU0() + (sprite.getU1() - sprite.getU0()) * TEXTURE_SPAN;
        if (state.isSlagging()) { stream(consumer, poseStack.last(), SLAG_START_X, SLAG_STREAM_Z, SLAG_STREAM_X, SLAG_STREAM_Z, sprite.getU0(), u1, v0, v1); }
        stream(consumer, poseStack.last(), PRODUCT_STREAM_X, PRODUCT_START_Z, PRODUCT_STREAM_X, PRODUCT_STREAM_Z, sprite.getU0(), u1, v0, v1);
    }

    private static void stream(VertexConsumer consumer, PoseStack.Pose pose, float startX, float startZ, float x, float z, float u0, float u1, float v0, float v1) {
        float length = (float) Math.hypot(x - startX, z - startZ);
        float px = -(z - startZ) / length * CHANNEL_HALF;
        float pz = (x - startX) / length * CHANNEL_HALF;
        float rx = pz / CHANNEL_HALF * STREAM_HALF;
        float rz = -px / CHANNEL_HALF * STREAM_HALF;
        float cx = x + rx;
        float cz = z + rz;
        float ex = cx + rx;
        float ez = cz + rz;
        StoneRender.quad(consumer, pose, new float[][] {{startX - px, LAVA_Y, startZ - pz, u0, v0}, {startX + px, LAVA_Y, startZ + pz, u1, v0}, {ex + px, LAVA_Y, ez + pz, u1, v1}, {ex - px, LAVA_Y, ez - pz, u0, v1}});
        fall(consumer, pose, cx - px - rx, cz - pz - rz, cx + px - rx, cz + pz - rz, u0, u1, v0, v1);
        fall(consumer, pose, cx + px - rx, cz + pz - rz, cx + px + rx, cz + pz + rz, u0, u1, v0, v1);
        fall(consumer, pose, cx + px + rx, cz + pz + rz, cx - px + rx, cz - pz + rz, u0, u1, v0, v1);
        fall(consumer, pose, cx - px + rx, cz - pz + rz, cx - px - rx, cz - pz - rz, u0, u1, v0, v1);
    }

    private static void fall(VertexConsumer consumer, PoseStack.Pose pose, float ax, float az, float bx, float bz, float u0, float u1, float v0, float v1) {
        StoneRender.quad(consumer, pose, new float[][] {{ax, FLOOR_Y, az, u0, v1}, {bx, FLOOR_Y, bz, u1, v1}, {bx, LAVA_Y, bz, u1, v0}, {ax, LAVA_Y, az, u0, v0}});
    }

    private static void drawProduct(ReverberatoryFurnaceLogic.State state, Level level, BlockPos pos, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (state.isBlockMode() && state.getPending() > 0) { drawPending(state.getPending(), poseStack, buffer.getBuffer(RenderType.cutout())); }
        drawBasinStack(state.getInventory().get(ReverberatoryFurnaceLogic.PRODUCT_SLOT), level, pos, poseStack, buffer, packedLight);
        drawBasinStack(state.getInventory().get(ReverberatoryFurnaceLogic.LEFTOVER_SLOT), level, pos, poseStack, buffer, packedLight);
    }

    private static void drawBasinStack(ItemStack stack, Level level, BlockPos pos, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (stack.isEmpty()) { return; }
        if (stack.getItem() instanceof BlockItem) { drawItem(stack, level, pos, PRODUCT_CENTER_X, FLOOR_Y + INTERIOR_HALF, PRODUCT_CENTER_Z, false, INTERIOR_HALF * 2.0F, poseStack, buffer, packedLight); }
        else { drawItem(stack, level, pos, PRODUCT_CENTER_X, FLOOR_Y + INGOT_LIFT, PRODUCT_CENTER_Z, true, 1.0F, poseStack, buffer, packedLight); }
    }

    private static void drawSlag(ReverberatoryFurnaceLogic.State state, Level level, BlockPos pos, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        ItemStack stack = state.getInventory().get(ReverberatoryFurnaceLogic.SLAG_SLOT);
        if (!stack.isEmpty()) { drawItem(stack, level, pos, SLAG_CENTER_X, FLOOR_Y + INGOT_LIFT, SLAG_CENTER_Z, true, 1.0F, poseStack, buffer, packedLight); }
    }

    private static void drawPending(int pending, PoseStack poseStack, VertexConsumer consumer) {
        float y = FLOOR_Y + (RIM_Y - FLOOR_Y) * Mth.clamp(pending / (float) PENDING_FULL, 0.0F, 1.0F);
        float x0 = (float) PRODUCT_CENTER_X - INTERIOR_HALF;
        float x1 = (float) PRODUCT_CENTER_X + INTERIOR_HALF;
        float z0 = (float) PRODUCT_CENTER_Z - INTERIOR_HALF;
        float z1 = (float) PRODUCT_CENTER_Z + INTERIOR_HALF;
        TextureAtlasSprite sprite = lava();
        StoneRender.quad(consumer, poseStack.last(), new float[][] {{x0, y, z0, sprite.getU0(), sprite.getV0()}, {x0, y, z1, sprite.getU0(), sprite.getV1()}, {x1, y, z1, sprite.getU1(), sprite.getV1()}, {x1, y, z0, sprite.getU1(), sprite.getV0()}});
    }

    private static void drawItem(ItemStack stack, Level level, BlockPos pos, double x, double y, double z, boolean flat, float scale, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        if (flat) { poseStack.mulPose(Axis.XP.rotationDegrees(90.0F)); }
        poseStack.scale(scale, scale, scale);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, flat ? ItemDisplayContext.GROUND : ItemDisplayContext.NONE, packedLight, OverlayTexture.NO_OVERLAY, poseStack, buffer, level, (int) pos.asLong());
        poseStack.popPose();
    }

    private static TextureAtlasSprite lava() { return StoneRender.sprite(LAVA_SPRITE); }
}
