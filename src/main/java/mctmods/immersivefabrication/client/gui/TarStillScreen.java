package mctmods.immersivefabrication.client.gui;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.client.util.IFabGuiPainter;
import mctmods.immersivefabrication.common.gui.TarStillMenu;
import mctmods.immersivefabrication.common.multiblocks.stone.tarstill.TarStillRules;

import com.immersiveconvergence.api.client.gui.BaseContainerScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import javax.annotation.Nonnull;
import java.util.function.Consumer;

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
    private static final int GAS_FLUID_U = 200;
    private static final int CREOSOTE_FLUID_U = 220;

    public TarStillScreen(TarStillMenu menu, Inventory inventoryPlayer, Component title) {
        super(menu, inventoryPlayer, title, TEXTURE);
        imageWidth = PANEL_W;
        imageHeight = PANEL_H;
    }

    @Override protected void drawContainerBackgroundPre(@Nonnull GuiGraphics graphics) {
        int burnMax = menu.getBurnMax();
        if (burnMax > 0) { IFabGuiPainter.fillUp(graphics, TEXTURE, this, FLAME_X, FLAME_Y, FLAME_U, FLAME_V, FLAME_W, FLAME_H, menu.getBurn() / (float) burnMax); }
        IFabGuiPainter.fillRight(graphics, TEXTURE, this, ARROW_X, ARROW_Y, ARROW_U, ARROW_V, ARROW_W, ARROW_H, menu.getProgress() / (float) TarStillRules.CYCLE_TICKS);
        IFabGuiPainter.tank(graphics, TEXTURE, this, menu.getGas(), TarStillRules.TANK, GAS_FRAME_X, TANK_FRAME_Y, GAS_FLUID_U);
        IFabGuiPainter.tank(graphics, TEXTURE, this, menu.getCreosote(), TarStillRules.TANK, CREOSOTE_FRAME_X, TANK_FRAME_Y, CREOSOTE_FLUID_U);
    }

    @Override protected void renderLabels(@Nonnull GuiGraphics graphics, int mouseX, int mouseY) {}

    @Override protected void gatherAdditionalTooltips(int mouseX, int mouseY, Consumer<Component> addLine) {
        IFabGuiPainter.tankTooltip(this, menu.getGas(), TarStillRules.TANK, GAS_FRAME_X, TANK_FRAME_Y, mouseX, mouseY, addLine);
        IFabGuiPainter.tankTooltip(this, menu.getCreosote(), TarStillRules.TANK, CREOSOTE_FRAME_X, TANK_FRAME_Y, mouseX, mouseY, addLine);
    }
}
