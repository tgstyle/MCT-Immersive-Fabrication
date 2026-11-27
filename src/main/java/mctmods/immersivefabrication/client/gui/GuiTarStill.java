package mctmods.immersivefabrication.client.gui;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.client.util.IFabGuiPainter;
import mctmods.immersivefabrication.common.gui.ContainerTarStill;
import mctmods.immersivefabrication.common.multiblocks.stone.tarstill.TarStillRules;
import mctmods.immersivefabrication.common.multiblocks.stone.tarstill.logic.TileEntityTarStillMaster;

import com.immersiveconvergence.api.client.gui.GuiICContainerBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public class GuiTarStill extends GuiICContainerBase {
    private static final ResourceLocation TEXTURE = new ResourceLocation(ImmersiveFabrication.MODID, "textures/gui/tar_still.png");
    private static final int PANEL_W = 176;
    private static final int PANEL_H = 166;
    private static final int FLAME_X = 43;
    private static final int FLAME_Y = 23;
    private static final int FLAME_U = 179;
    private static final int FLAME_V = 1;
    private static final int FLAME_W = 9;
    private static final int FLAME_H = 12;
    private static final int ARROW_X = 80;
    private static final int ARROW_Y = 34;
    private static final int ARROW_U = 196;
    private static final int ARROW_V = 0;
    private static final int ARROW_W = 21;
    private static final int ARROW_H = 16;
    private static final int GAS_FRAME_X = 8;
    private static final int CREOSOTE_FRAME_X = 124;
    private static final int TANK_FRAME_Y = 16;
    private static final int GAS_FLUID_U = 200;
    private static final int CREOSOTE_FLUID_U = 220;
    private final TileEntityTarStillMaster tile;

    public GuiTarStill(InventoryPlayer inventoryPlayer, TileEntityTarStillMaster tile) {
        super(new ContainerTarStill(inventoryPlayer, tile));
        this.tile = tile;
        xSize = PANEL_W;
        ySize = PANEL_H;
    }

    @Override protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1f, 1f, 1f, 1f);
        mc.getTextureManager().bindTexture(TEXTURE);
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, PANEL_W, PANEL_H);
        int burnMax = tile.getCooking().burnMax();
        if (burnMax > 0) { IFabGuiPainter.fillUp(this, FLAME_X, FLAME_Y, FLAME_U, FLAME_V, FLAME_W, FLAME_H, tile.getCooking().burn() / (float) burnMax); }
        IFabGuiPainter.fillRight(this, ARROW_X, ARROW_Y, ARROW_U, ARROW_V, ARROW_W, ARROW_H, tile.getCooking().progress() / (float) TarStillRules.CYCLE_TICKS);
        IFabGuiPainter.tank(this, tile.getGas(), TarStillRules.TANK, GAS_FRAME_X, TANK_FRAME_Y, GAS_FLUID_U);
        IFabGuiPainter.tank(this, tile.getCreosote(), TarStillRules.TANK, CREOSOTE_FRAME_X, TANK_FRAME_Y, CREOSOTE_FLUID_U);
    }

    @Override protected void renderHoveredToolTip(int mouseX, int mouseY) {
        super.renderHoveredToolTip(mouseX, mouseY);
        List<String> lines = new ArrayList<>();
        IFabGuiPainter.tankTooltip(this, tile.getGas(), TarStillRules.TANK, GAS_FRAME_X, TANK_FRAME_Y, mouseX, mouseY, lines);
        IFabGuiPainter.tankTooltip(this, tile.getCreosote(), TarStillRules.TANK, CREOSOTE_FRAME_X, TANK_FRAME_Y, mouseX, mouseY, lines);
        if (!lines.isEmpty()) { drawHoveringText(lines, mouseX, mouseY); }
    }
}
