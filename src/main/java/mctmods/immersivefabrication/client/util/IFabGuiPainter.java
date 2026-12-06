package mctmods.immersivefabrication.client.util;

import com.immersiveconvergence.api.client.gui.GuiFluidArea;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fluids.IFluidTank;

public final class IFabGuiPainter {
    private static final int FLUID_OFFSET = 2;
    private static final int FLUID_W = 16;
    private static final int FLUID_H = 47;
    private static final int GAUGE_U = 176;
    private static final int TANK_V = 31;
    private static final int GAUGE_W = 20;
    private static final int GAUGE_H = 51;

    private IFabGuiPainter() {}

    public static void fillUp(GuiGraphics graphics, AbstractContainerScreen<?> gui, ResourceLocation texture, int x, int y, int u, int v, int w, int h, float fraction) {
        int height = Math.round(h * fraction);
        if (height > 0) { graphics.blit(texture, gui.getGuiLeft() + x, gui.getGuiTop() + y + h - height, u, v + h - height, w, height); }
    }

    public static void fillRight(GuiGraphics graphics, AbstractContainerScreen<?> gui, ResourceLocation texture, int x, int y, int u, int v, int w, int h, float fraction) {
        int width = Math.round(w * fraction);
        if (width > 0) { graphics.blit(texture, gui.getGuiLeft() + x, gui.getGuiTop() + y, u, v, width, h); }
    }

    public static GuiFluidArea fluidArea(AbstractContainerScreen<?> gui, ResourceLocation texture, IFluidTank tank, int frameX, int frameY) {
        return new GuiFluidArea(tank, new Rect2i(gui.getGuiLeft() + frameX + FLUID_OFFSET, gui.getGuiTop() + frameY + FLUID_OFFSET, FLUID_W, FLUID_H), GAUGE_U, TANK_V, GAUGE_W, GAUGE_H, texture);
    }
}
