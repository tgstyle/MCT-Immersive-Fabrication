package mctmods.immersivefabrication.client.gui;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.gui.ContainerReverberatoryFurnace;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.TileEntityReverberatoryFurnaceMaster;

import com.immersiveconvergence.ImmersiveConvergence;
import com.immersiveconvergence.api.client.ICClientUtils;
import com.immersiveconvergence.api.client.gui.GuiICContainerBase;
import com.immersiveconvergence.api.client.gui.ICGuiButton;
import com.immersiveconvergence.api.network.TileSyncMessage;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nonnull;
import java.util.Collections;

public class GuiReverberatoryFurnace extends GuiICContainerBase {
    private static final String TEXTURE_PATH = ImmersiveFabrication.MODID + ":textures/gui/reverberatory_furnace.png";
    private static final ResourceLocation TEXTURE = new ResourceLocation(TEXTURE_PATH);
    private static final int PANEL_W = 176;
    private static final int PANEL_H = 166;
    private static final int FLAME_U = 179;
    private static final int FLAME_V = 1;
    private static final int FLAME_W = 9;
    private static final int FLAME_H = 12;
    private static final int FLAME_X = 56;
    private static final int FLAME_Y = 37;
    private static final int ARROW_U = 196;
    private static final int ARROW_V = 0;
    private static final int ARROW_W = 21;
    private static final int ARROW_H = 16;
    private static final int ARROW_X = 84;
    private static final int ARROW_Y = 35;
    private static final int BUTTON_X = 148;
    private static final int BUTTON_SIZE = 18;
    private static final int MODE_Y = 22;
    private static final int OUTPUT_Y = 46;
    private static final int ICON_SIZE = 16;
    private static final int MODE_U = 176;
    private static final int MODE_V = 24;
    private static final int MODE_STEP = 20;
    private static final int OUTPUT_U = 176;
    private static final int OUTPUT_V = 44;
    private static final int OUTPUT_STEP = 20;
    private static final String[] MODE_KEYS = {"furnace", "alloy", "automatic"};
    private static final String[] OUTPUT_KEYS = {"ingots", "blocks"};
    private final TileEntityReverberatoryFurnaceMaster tile;

    public GuiReverberatoryFurnace(InventoryPlayer inventoryPlayer, TileEntityReverberatoryFurnaceMaster tile) {
        super(new ContainerReverberatoryFurnace(inventoryPlayer, tile));
        this.tile = tile;
        xSize = PANEL_W;
        ySize = PANEL_H;
    }

    @Override public void initGui() {
        super.initGui();
        buttonList.clear();
        buttonList.add(new ICGuiButton(0, guiLeft + BUTTON_X, guiTop + MODE_Y, BUTTON_SIZE, BUTTON_SIZE, "", TEXTURE_PATH, BUTTON_X, MODE_Y));
        buttonList.add(new ICGuiButton(1, guiLeft + BUTTON_X, guiTop + OUTPUT_Y, BUTTON_SIZE, BUTTON_SIZE, "", TEXTURE_PATH, BUTTON_X, OUTPUT_Y));
    }

    @Override protected void actionPerformed(@Nonnull GuiButton button) {
        if (button.id != 0 && button.id != 1) { return; }
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("button", button.id);
        ImmersiveConvergence.packetHandler.sendToServer(new TileSyncMessage(tile, tag));
    }

    @Override protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1f, 1f, 1f, 1f);
        mc.getTextureManager().bindTexture(TEXTURE);
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, PANEL_W, PANEL_H);
        int burnMax = tile.getBurnMax();
        if (burnMax > 0) { ICClientUtils.drawFillUp(this, FLAME_X, FLAME_Y, FLAME_U, FLAME_V, FLAME_W, FLAME_H, (float) tile.getBurn() / burnMax); }
        ICClientUtils.drawFillRight(this, ARROW_X, ARROW_Y, ARROW_U, ARROW_V, ARROW_W, ARROW_H, (float) tile.getProgress() / TileEntityReverberatoryFurnaceMaster.CYCLE_TICKS);
    }

    @Override protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        GlStateManager.color(1f, 1f, 1f, 1f);
        mc.getTextureManager().bindTexture(TEXTURE);
        drawIcon(MODE_Y, MODE_U + MODE_STEP * tile.getMode().ordinal(), MODE_V);
        drawIcon(OUTPUT_Y, OUTPUT_U + OUTPUT_STEP * (tile.isBlockMode() ? 1 : 0), OUTPUT_V);
    }

    private void drawIcon(int y, int u, int v) { drawTexturedModalRect(BUTTON_X + 1, y + 1, u, v, ICON_SIZE, ICON_SIZE); }

    @Override protected void renderHoveredToolTip(int mouseX, int mouseY) {
        super.renderHoveredToolTip(mouseX, mouseY);
        if (hovers(MODE_Y, mouseX, mouseY)) { drawHoveringText(Collections.singletonList(I18n.format("gui.immersivefabrication.reverberatory.mode." + MODE_KEYS[tile.getMode().ordinal()])), mouseX, mouseY); }
        else if (hovers(OUTPUT_Y, mouseX, mouseY)) { drawHoveringText(Collections.singletonList(I18n.format("gui.immersivefabrication.reverberatory.output." + OUTPUT_KEYS[tile.isBlockMode() ? 1 : 0])), mouseX, mouseY); }
    }

    private boolean hovers(int y, int mouseX, int mouseY) { return mouseX >= guiLeft + BUTTON_X && mouseX < guiLeft + BUTTON_X + BUTTON_SIZE && mouseY >= guiTop + y && mouseY < guiTop + y + BUTTON_SIZE; }
}
