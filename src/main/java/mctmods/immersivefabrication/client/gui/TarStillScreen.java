package mctmods.immersivefabrication.client.gui;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.client.util.IFabGuiPainter;
import mctmods.immersivefabrication.common.gui.TarStillMenu;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.TarStillLogic;

import com.immersiveconvergence.api.client.gui.BaseContainerScreen;
import com.immersiveconvergence.api.client.gui.GuiFill;
import com.immersiveconvergence.api.client.gui.GuiInfoArea;
import java.util.List;
import javax.annotation.Nonnull;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class TarStillScreen extends BaseContainerScreen<TarStillMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "textures/gui/tar_still.png");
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

    public TarStillScreen(TarStillMenu menu, Inventory inventoryPlayer, Component title) {
        super(menu, inventoryPlayer, title, TEXTURE);
        imageWidth = PANEL_W;
        imageHeight = PANEL_H;
    }

    @Override protected void drawContainerBackgroundPre(@Nonnull GuiGraphics graphics) {
        int burnMax = menu.getBurnMax();
        if (burnMax > 0) { GuiFill.fillUp(graphics, this, TEXTURE, FLAME_X, FLAME_Y, FLAME_U, FLAME_V, FLAME_W, FLAME_H, menu.getBurn() / (float) burnMax); }
        GuiFill.fillRight(graphics, this, TEXTURE, ARROW_X, ARROW_Y, ARROW_U, ARROW_V, ARROW_W, ARROW_H, menu.getProgress() / (float) TarStillLogic.CYCLE_TICKS);
    }

    @Override @Nonnull protected List<GuiInfoArea> makeInfoAreas() { return List.of(IFabGuiPainter.fluidArea(this, TEXTURE, menu.getGas(), GAS_FRAME_X, TANK_FRAME_Y), IFabGuiPainter.fluidArea(this, TEXTURE, menu.getCreosote(), CREOSOTE_FRAME_X, TANK_FRAME_Y)); }

    @Override protected void renderLabels(@Nonnull GuiGraphics graphics, int mouseX, int mouseY) {}
}
