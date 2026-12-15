package mctmods.immersivefabrication.common.util;

import com.immersiveconvergence.api.multiblock.blocks.env.IMultiblockBEHelper;
import com.immersiveconvergence.api.multiblock.blocks.env.IMultiblockContext;
import com.immersiveconvergence.api.multiblock.blocks.logic.IMultiblockBE;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class StoneDoorShape {
    private StoneDoorShape() {}

    public static <S> VoxelShape selection(@Nullable BlockEntity be, VoxelShape closed, BlockPos doorCell, Class<S> stateType, Predicate<S> open, Supplier<VoxelShape> swung) {
        if (!(be instanceof IMultiblockBE<?> multiblockBE)) { return closed; }
        IMultiblockBEHelper<?> helper = multiblockBE.getHelper();
        if (!doorCell.equals(helper.getPositionInMB())) { return closed; }
        IMultiblockContext<?> ctx = helper.getContext();
        if (ctx == null || !stateType.isInstance(ctx.getState()) || !open.test(stateType.cast(ctx.getState()))) { return closed; }
        return ctx.getLevel().getOrientation().transformRelativeShape(swung.get());
    }

    public static VoxelShape swung(VoxelShape base, Iterable<AABB> door, double pivotX, double pivotZ) {
        VoxelShape swung = base;
        for (AABB box : door) { swung = Shapes.or(swung, Shapes.create(swing(box, pivotX, pivotZ))); }
        return swung;
    }

    public static AABB swing(AABB box, double pivotX, double pivotZ) { return new AABB(pivotX - (box.maxZ - pivotZ), box.minY, pivotZ + (box.minX - pivotX), pivotX - (box.minZ - pivotZ), box.maxY, pivotZ + (box.maxX - pivotX)); }
}
