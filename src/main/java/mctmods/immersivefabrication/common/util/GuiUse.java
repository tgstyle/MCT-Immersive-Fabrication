package mctmods.immersivefabrication.common.util;

import com.immersiveconvergence.api.multiblock.blocks.component.MultiblockGui;
import com.immersiveconvergence.api.multiblock.blocks.env.IMultiblockContext;
import com.immersiveconvergence.api.multiblock.blocks.logic.IMultiblockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

public final class GuiUse {
    private GuiUse() {}

    public static <S extends IMultiblockState> InteractionResult open(MultiblockGui<S> gui, IMultiblockContext<S> ctx, BlockPos posInMultiblock, Player player, InteractionHand hand, BlockHitResult absoluteHit, boolean isClient) {
        if (hand != InteractionHand.MAIN_HAND || player.isShiftKeyDown()) { return InteractionResult.PASS; }
        return gui.click(ctx, posInMultiblock, player, hand, absoluteHit, isClient);
    }
}
