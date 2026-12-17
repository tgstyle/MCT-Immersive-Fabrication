package mctmods.immersivefabrication.common.tileentities;

import mctmods.immersivefabrication.common.gui.IFabGuiIds;
import mctmods.immersivefabrication.common.multiblocks.stone.TarStill;
import mctmods.immersivefabrication.common.util.StoneDoorShape;

import com.immersiveconvergence.api.multiblock.MultiblockShapes;
import com.immersiveconvergence.api.util.ICUtils;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nonnull;

public class TileEntityTarStillSlave extends StoneSlaveBase<TileEntityTarStillSlave, TileEntityTarStillMaster> {
    private static final BlockPos DOOR_CELL = new BlockPos(1, 0, 0);
    private static final AxisAlignedBB DOOR_BOX = new AxisAlignedBB(0.0D, 0.0D, 0.6875D, 1.0D, 1.0D, 0.84375D);
    private static final double DOOR_PIVOT_X = 0.0D;
    private static final double DOOR_PIVOT_Z = 0.78125D;
    private static final BlockPos HINGE_CELL = new BlockPos(0, 0, 0);
    private static final AxisAlignedBB HINGE_PANEL = StoneDoorShape.swing(DOOR_BOX, DOOR_PIVOT_X, DOOR_PIVOT_Z).offset(DOOR_CELL.getX() - HINGE_CELL.getX(), 0.0D, 0.0D);
    private static final double PANEL_TOLERANCE = 0.001D;

    public TileEntityTarStillSlave() { super(TarStill.instance); }

    @Override protected Class<TileEntityTarStillMaster> masterType() { return TileEntityTarStillMaster.class; }

    @Override protected String shapeName() { return "tar_still"; }

    @Override protected int guiId() { return IFabGuiIds.TAR_STILL; }

    @Override protected boolean guiCell() { return true; }

    private boolean swungDoorCell() {
        TileEntityTarStillMaster m = formed ? master() : null;
        return m != null && StoneDoorShape.swungCell(true, DOOR_CELL, posInMultiblock(), m::isDoorOpen);
    }

    private boolean openHingeCell() {
        TileEntityTarStillMaster m = formed ? master() : null;
        return m != null && StoneDoorShape.swungCell(true, HINGE_CELL, posInMultiblock(), m::isDoorOpen);
    }

    @Override protected int shapeKey() { return swungDoorCell() || openHingeCell() ? 1 : 0; }

    @Override protected List<AxisAlignedBB> processShape(BlockPos posInMultiblock, List<AxisAlignedBB> local) {
        if (HINGE_CELL.equals(posInMultiblock)) {
            if (!openHingeCell()) { return local; }
            List<AxisAlignedBB> open = new ArrayList<>(local);
            open.add(HINGE_PANEL);
            return open;
        }
        if (!DOOR_CELL.equals(posInMultiblock)) { return local; }
        if (swungDoorCell()) { return StoneDoorShape.swung(Collections.singletonList(DOOR_BOX), Collections.singletonList(DOOR_BOX), DOOR_PIVOT_X, DOOR_PIVOT_Z); }
        List<AxisAlignedBB> closed = new ArrayList<>(local);
        closed.add(DOOR_BOX);
        return closed;
    }

    @Override public boolean interact(@Nonnull EnumFacing side, @Nonnull EntityPlayer player, @Nonnull EnumHand hand, @Nonnull ItemStack heldItem, float hitX, float hitY, float hitZ) {
        TileEntityTarStillMaster m = openHingeCell() ? master() : null;
        if (m != null && onPanel(hitX, hitY, hitZ)) {
            closeDoor(m, player, heldItem);
            return true;
        }
        return super.interact(side, player, hand, heldItem, hitX, hitY, hitZ);
    }

    private boolean onPanel(float hitX, float hitY, float hitZ) {
        Vec3d hit = new Vec3d(hitX, hitY, hitZ);
        for (AxisAlignedBB box : MultiblockShapes.bounds(Collections.singletonList(HINGE_PANEL), facing, false)) {
            if (box.grow(PANEL_TOLERANCE).contains(hit)) { return true; }
        }
        return false;
    }

    private void closeDoor(TileEntityTarStillMaster m, EntityPlayer player, ItemStack heldItem) {
        if (world.isRemote || !heldItem.isEmpty() && !ICUtils.heldRefused(m.getInput(), player, heldItem)) { return; }
        m.setDoor(false, world.getTotalWorldTime());
        world.getChunk(getPos()).markDirty();
        m.sync();
    }

    @Override protected boolean useDoor(EntityPlayer player, EnumHand hand, ItemStack heldItem, EnumFacing side) {
        TileEntityTarStillMaster m = master();
        if (m == null || !DOOR_CELL.equals(posInMultiblock())) { return false; }
        if (world.isRemote) { return true; }
        long now = world.getTotalWorldTime();
        if (!m.isDoorOpen()) { m.setDoor(true, now); }
        else if (heldItem.isEmpty() || ICUtils.heldRefused(m.getInput(), player, heldItem)) { m.setDoor(false, now); }
        world.getChunk(getPos()).markDirty();
        m.sync();
        return true;
    }
}
