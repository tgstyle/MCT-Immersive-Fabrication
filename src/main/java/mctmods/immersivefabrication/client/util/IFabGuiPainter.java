package mctmods.immersivefabrication.client.util;

import net.minecraft.client.gui.inventory.GuiContainer;

public final class IFabGuiPainter {
    public static final int FLUID_OFFSET = 2;
    public static final int FLUID_W = 16;
    public static final int FLUID_H = 47;
    public static final int GAUGE_U = 176;
    public static final int TANK_V = 31;
    public static final int GAUGE_W = 20;
    public static final int GAUGE_H = 51;

    private IFabGuiPainter() {}

    public static void fillUp(GuiContainer gui, int x, int y, int u, int v, int w, int h, float fraction) {
        int height = Math.round(h * fraction);
        if (height > 0) { gui.drawTexturedModalRect(gui.getGuiLeft() + x, gui.getGuiTop() + y + h - height, u, v + h - height, w, height); }
    }

    public static void fillRight(GuiContainer gui, int x, int y, int u, int v, int w, int h, float fraction) {
        int width = Math.round(w * fraction);
        if (width > 0) { gui.drawTexturedModalRect(gui.getGuiLeft() + x, gui.getGuiTop() + y, u, v, width, h); }
    }

}
