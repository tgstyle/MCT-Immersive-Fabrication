package mctmods.immersivefabrication.client.gui;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.client.util.IFabGuiPainter;
import mctmods.immersivefabrication.common.gui.ContainerCokeOven;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.TileEntityCokeOvenMaster;

import com.immersiveconvergence.api.client.ICClientUtils;
import com.immersiveconvergence.api.client.gui.GuiICContainerBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;

public class GuiCokeOven extends GuiICContainerBase {
    private static final ResourceLocation TEXTURE = new ResourceLocation(ImmersiveFabrication.MODID, "textures/gui/coke_oven.png");
    private static final int PANEL_W = 176;
    private static final int PANEL_H = 166;
    private static final int FLAME_U = 176;
    private static final int FLAME_V = 0;
    private static final int FLAME_SIZE = 14;
    private static final int FLAME_LEFT_X = 40;
    private static final int FLAME_RIGHT_X = 124;
    private static final int FLAME_Y = 22;
    private static final int CHAMBER_X = 80;
    private static final int CHAMBER_Y = 20;
    private static final int CHAMBER_SIZE = 16;
    private static final int GLOW_U = 176;
    private static final int COKE_U = 196;
    private static final int COAL_U = 216;
    private static final int CHAMBER_V = 84;
    private static final int ARROW_U = 196;
    private static final int ARROW_V = 0;
    private static final int ARROW_W = 16;
    private static final int ARROW_H = 22;
    private static final int ARROW_X = 80;
    private static final int ARROW_Y = 42;
    private static final float ARROW_MAX = 19200f;
    private static final int GAS_FRAME_X = 8;
    private static final int FLUE_FRAME_X = 148;
    private static final int TANK_FRAME_Y = 16;
    private final TileEntityCokeOvenMaster tile;

    public GuiCokeOven(InventoryPlayer inventoryPlayer, TileEntityCokeOvenMaster tile) {
        super(new ContainerCokeOven(inventoryPlayer, tile));
        this.tile = tile;
        xSize = PANEL_W;
        ySize = PANEL_H;
    }

    @Override protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1f, 1f, 1f, 1f);
        mc.getTextureManager().bindTexture(TEXTURE);
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, PANEL_W, PANEL_H);
        if (tile.getBurn(0) > 0) { drawTexturedModalRect(guiLeft + FLAME_LEFT_X, guiTop + FLAME_Y, FLAME_U, FLAME_V, FLAME_SIZE, FLAME_SIZE); }
        if (tile.getBurn(1) > 0) { drawTexturedModalRect(guiLeft + FLAME_RIGHT_X, guiTop + FLAME_Y, FLAME_U, FLAME_V, FLAME_SIZE, FLAME_SIZE); }
        drawChamber();
        drawArrow();
        ICClientUtils.handleGuiTank(tile.getRcog().getFluid(), TileEntityCokeOvenMaster.TANK, guiLeft + GAS_FRAME_X + IFabGuiPainter.FLUID_OFFSET, guiTop + TANK_FRAME_Y + IFabGuiPainter.FLUID_OFFSET, IFabGuiPainter.FLUID_W, IFabGuiPainter.FLUID_H, IFabGuiPainter.GAUGE_U, IFabGuiPainter.TANK_V, IFabGuiPainter.GAUGE_W, IFabGuiPainter.GAUGE_H, mouseX, mouseY, TEXTURE.toString(), null);
        ICClientUtils.handleGuiTank(tile.getFlue().getFluid(), TileEntityCokeOvenMaster.TANK, guiLeft + FLUE_FRAME_X + IFabGuiPainter.FLUID_OFFSET, guiTop + TANK_FRAME_Y + IFabGuiPainter.FLUID_OFFSET, IFabGuiPainter.FLUID_W, IFabGuiPainter.FLUID_H, IFabGuiPainter.GAUGE_U, IFabGuiPainter.TANK_V, IFabGuiPainter.GAUGE_W, IFabGuiPainter.GAUGE_H, mouseX, mouseY, TEXTURE.toString(), null);
    }

    private void drawChamber() {
        ItemStack chamber = tile.getChamber();
        if (TileEntityCokeOvenMaster.isCoalBlock(chamber)) {
            drawTexturedModalRect(guiLeft + CHAMBER_X, guiTop + CHAMBER_Y, COAL_U, CHAMBER_V, CHAMBER_SIZE, CHAMBER_SIZE);
            if (tile.isLit() && !tile.isDoorOpen() && !tile.isPaused()) {
                GlStateManager.enableBlend();
                drawTexturedModalRect(guiLeft + CHAMBER_X, guiTop + CHAMBER_Y, GLOW_U, CHAMBER_V, CHAMBER_SIZE, CHAMBER_SIZE);
                GlStateManager.disableBlend();
            }
        }
        else if (TileEntityCokeOvenMaster.isCokeBlock(chamber)) { drawTexturedModalRect(guiLeft + CHAMBER_X, guiTop + CHAMBER_Y, COKE_U, CHAMBER_V, CHAMBER_SIZE, CHAMBER_SIZE); }
    }

    private void drawArrow() {
        ICClientUtils.drawFillUp(this, ARROW_X, ARROW_Y, ARROW_U, ARROW_V, ARROW_W, ARROW_H, tile.getProgress() / ARROW_MAX);
    }

    @Override protected void renderHoveredToolTip(int mouseX, int mouseY) {
        super.renderHoveredToolTip(mouseX, mouseY);
        ArrayList<String> lines = new ArrayList<>();
        ICClientUtils.handleGuiTank(tile.getRcog().getFluid(), TileEntityCokeOvenMaster.TANK, guiLeft + GAS_FRAME_X + IFabGuiPainter.FLUID_OFFSET, guiTop + TANK_FRAME_Y + IFabGuiPainter.FLUID_OFFSET, IFabGuiPainter.FLUID_W, IFabGuiPainter.FLUID_H, IFabGuiPainter.GAUGE_U, IFabGuiPainter.TANK_V, IFabGuiPainter.GAUGE_W, IFabGuiPainter.GAUGE_H, mouseX, mouseY, TEXTURE.toString(), lines);
        ICClientUtils.handleGuiTank(tile.getFlue().getFluid(), TileEntityCokeOvenMaster.TANK, guiLeft + FLUE_FRAME_X + IFabGuiPainter.FLUID_OFFSET, guiTop + TANK_FRAME_Y + IFabGuiPainter.FLUID_OFFSET, IFabGuiPainter.FLUID_W, IFabGuiPainter.FLUID_H, IFabGuiPainter.GAUGE_U, IFabGuiPainter.TANK_V, IFabGuiPainter.GAUGE_W, IFabGuiPainter.GAUGE_H, mouseX, mouseY, TEXTURE.toString(), lines);
        if (!lines.isEmpty()) { drawHoveringText(lines, mouseX, mouseY); }
    }
}
