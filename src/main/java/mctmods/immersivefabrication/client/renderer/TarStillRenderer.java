package mctmods.immersivefabrication.client.renderer;

import mctmods.immersivefabrication.client.models.IFabModels;
import mctmods.immersivefabrication.client.util.ChamberItems;
import mctmods.immersivefabrication.client.util.StoneDoorDraw;
import mctmods.immersivefabrication.common.multiblocks.stone.StoneMultiblocks;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.TileEntityTarStillMaster;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;

import javax.annotation.Nonnull;

public class TarStillRenderer extends TileEntitySpecialRenderer<TileEntityTarStillMaster> {
    private static final double PIVOT_X = 0.0D;
    private static final double PIVOT_Y = 0.5D;
    private static final double PIVOT_Z = 0.78125D;
    private static final double CHAMBER_X = 0.5D;
    private static final double CHAMBER_Y = 0.5D;
    private static final double CHAMBER_Z = -0.125D;
    private static final float SCALE = 0.6F;

    @Override public void render(@Nonnull TileEntityTarStillMaster still, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        if (still.isDummy() || !still.formed || !still.getWorld().isBlockLoaded(still.getPos(), false)) { return; }
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5D, y + 0.5D, z + 0.5D);
        GlStateManager.rotate(StoneMultiblocks.yRotation(still.getFacing()), 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(-0.5D, -0.5D, -0.5D);
        StoneDoorDraw.draw(IFabModels.tarStillDoorQuads(), still.getWorld(), still.getPos(), PIVOT_X, PIVOT_Y, PIVOT_Z, still.getDoor().angle(still.getWorld().getTotalWorldTime(), partialTicks));
        ChamberItems.draw(still.getWorld(), still.getChamberItem(), CHAMBER_X, CHAMBER_Y, CHAMBER_Z, SCALE, still.getIsActive());
        GlStateManager.popMatrix();
    }
}
