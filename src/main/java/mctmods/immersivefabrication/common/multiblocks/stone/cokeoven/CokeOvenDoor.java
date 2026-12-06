package mctmods.immersivefabrication.common.multiblocks.stone.cokeoven;

import mctmods.immersivefabrication.common.multiblocks.IFabShapes;
import mctmods.immersivefabrication.common.multiblocks.stone.cokeoven.logic.CokeOvenLogic;

import com.immersiveconvergence.api.multiblock.blocks.env.IMultiblockBEHelper;
import com.immersiveconvergence.api.multiblock.blocks.env.IMultiblockContext;
import com.immersiveconvergence.api.multiblock.blocks.logic.IMultiblockBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.items.ItemHandlerHelper;
import javax.annotation.Nullable;

public final class CokeOvenDoor {
    private CokeOvenDoor() {}

    public static AABB swingOpen(AABB box) { return new AABB(1.0D - box.maxZ, box.minY, 1.0D + box.minX, 1.0D - box.minZ, box.maxY, 1.0D + box.maxX); }

    public static VoxelShape swingOpen(VoxelShape local) {
        VoxelShape swung = Shapes.block();
        for (AABB box : local.toAabbs()) {
            if (box.minZ >= 1.0D) { swung = Shapes.or(swung, Shapes.create(swingOpen(box))); }
        }
        return swung;
    }

    public static VoxelShape selection(@Nullable BlockEntity be, VoxelShape closed) {
        if (!(be instanceof IMultiblockBE<?> multiblockBE)) { return closed; }
        IMultiblockBEHelper<?> helper = multiblockBE.getHelper();
        if (!CokeOvenLogic.DOOR_CELL.equals(helper.getPositionInMB())) { return closed; }
        IMultiblockContext<?> ctx = helper.getContext();
        if (ctx == null || !(ctx.getState() instanceof CokeOvenLogic.State state) || !state.isDoorOpen()) { return closed; }
        return ctx.getLevel().getOrientation().transformRelativeShape(swingOpen(IFabShapes.get("coke_oven").getter.apply(CokeOvenLogic.DOOR_CELL)));
    }

    public static InteractionResult use(IMultiblockContext<CokeOvenLogic.State> ctx, BlockPos cell, Player player, InteractionHand hand, Direction side, boolean isClient) {
        CokeOvenLogic.State state = ctx.getState();
        Direction face = ctx.getLevel().getOrientation().front().getOpposite();
        boolean inside = state.isDoorOpen() && side == face && ctx.getLevel().toAbsolute(cell).equals(ctx.getLevel().toAbsolute(CokeOvenLogic.DOOR_CELL).relative(face.getClockWise()));
        if (!CokeOvenLogic.DOOR_CELL.equals(cell) && !inside) { return InteractionResult.PASS; }
        if (isClient) { return InteractionResult.SUCCESS; }
        long now = ctx.getLevel().getRawLevel().getGameTime();
        ItemStack held = player.getItemInHand(hand);
        ItemStack chamber = state.getChamber();
        if (!state.isDoorOpen()) {
            if (state.getCooking().progress() > 0 && CokeOvenStacks.isCoalBlock(chamber)) {
                state.setChamber(ItemStack.EMPTY);
                state.getCooking().lose();
                state.setFire(CokeOvenRules.FIRE_TICKS);
            }
            state.setDoor(true, now);
        }
        else if (CokeOvenStacks.isCokeBlock(chamber)) {
            ItemHandlerHelper.giveItemToPlayer(player, chamber, hand == InteractionHand.MAIN_HAND ? player.getInventory().selected : -1);
            state.setChamber(ItemStack.EMPTY);
        }
        else {
            if (chamber.isEmpty() && CokeOvenStacks.isCoalBlock(held)) {
                state.setChamber(ItemHandlerHelper.copyStackWithSize(held, 1));
                if (!player.getAbilities().instabuild) { held.shrink(1); }
            }
            state.setDoor(false, now);
        }
        ctx.markDirtyAndSync();
        return InteractionResult.SUCCESS;
    }
}
