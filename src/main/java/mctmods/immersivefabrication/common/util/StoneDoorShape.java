package mctmods.immersivefabrication.common.util;

import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

public final class StoneDoorShape {
    private StoneDoorShape() {}

    public static boolean swungCell(boolean formed, BlockPos doorCell, BlockPos cell, BooleanSupplier open) { return formed && doorCell.equals(cell) && open.getAsBoolean(); }

    public static List<AxisAlignedBB> swung(List<AxisAlignedBB> base, List<AxisAlignedBB> door, double pivotX, double pivotZ) {
        List<AxisAlignedBB> swung = new ArrayList<>(base);
        for (AxisAlignedBB box : door) { swung.add(swing(box, pivotX, pivotZ)); }
        return swung;
    }

    public static List<AxisAlignedBB> carve(List<AxisAlignedBB> boxes, AxisAlignedBB cut) {
        List<AxisAlignedBB> kept = new ArrayList<>(boxes.size());
        for (AxisAlignedBB box : boxes) {
            if (!box.intersects(cut)) { kept.add(box); continue; }
            double x0 = Math.max(box.minX, cut.minX);
            double x1 = Math.min(box.maxX, cut.maxX);
            double y0 = Math.max(box.minY, cut.minY);
            double y1 = Math.min(box.maxY, cut.maxY);
            if (box.minX < x0) { kept.add(new AxisAlignedBB(box.minX, box.minY, box.minZ, x0, box.maxY, box.maxZ)); }
            if (box.maxX > x1) { kept.add(new AxisAlignedBB(x1, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ)); }
            if (box.minY < y0) { kept.add(new AxisAlignedBB(x0, box.minY, box.minZ, x1, y0, box.maxZ)); }
            if (box.maxY > y1) { kept.add(new AxisAlignedBB(x0, y1, box.minZ, x1, box.maxY, box.maxZ)); }
            if (box.minZ < cut.minZ) { kept.add(new AxisAlignedBB(x0, y0, box.minZ, x1, y1, cut.minZ)); }
            if (box.maxZ > cut.maxZ) { kept.add(new AxisAlignedBB(x0, y0, cut.maxZ, x1, y1, box.maxZ)); }
        }
        return kept;
    }

    public static AxisAlignedBB swing(AxisAlignedBB box, double pivotX, double pivotZ) {
        return new AxisAlignedBB(pivotX - (box.maxZ - pivotZ), box.minY, pivotZ + (box.minX - pivotX), pivotX - (box.minZ - pivotZ), box.maxY, pivotZ + (box.maxX - pivotX));
    }
}
