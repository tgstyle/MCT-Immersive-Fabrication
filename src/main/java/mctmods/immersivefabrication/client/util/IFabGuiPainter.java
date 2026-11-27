package mctmods.immersivefabrication.client.util;

import com.immersiveconvergence.api.util.ICFluidTank;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraftforge.fluids.FluidStack;

import java.util.List;

public final class IFabGuiPainter {
    private static final int FLUID_OFFSET = 2;
    private static final int FLUID_W = 16;
    private static final int FLUID_H = 47;
    private static final int GAUGE_U = 176;
    private static final int TANK_V = 31;
    private static final int GAUGE_W = 20;
    private static final int GAUGE_H = 51;

    private IFabGuiPainter() {}

    public static void fillUp(GuiContainer gui, int x, int y, int u, int v, int w, int h, float fraction) {
        int height = Math.round(h * fraction);
        if (height > 0) { gui.drawTexturedModalRect(gui.getGuiLeft() + x, gui.getGuiTop() + y + h - height, u, v + h - height, w, height); }
    }

    public static void fillRight(GuiContainer gui, int x, int y, int u, int v, int w, int h, float fraction) {
        int width = Math.round(w * fraction);
        if (width > 0) { gui.drawTexturedModalRect(gui.getGuiLeft() + x, gui.getGuiTop() + y, u, v, width, h); }
    }

    public static void tank(GuiContainer gui, ICFluidTank tank, int capacity, int frameX, int frameY, int fluidU) {
        fillUp(gui, frameX + FLUID_OFFSET, frameY + FLUID_OFFSET, fluidU, TANK_V, FLUID_W, FLUID_H, Math.min(tank.getFluidAmount(), capacity) / (float) capacity);
        gui.drawTexturedModalRect(gui.getGuiLeft() + frameX, gui.getGuiTop() + frameY, GAUGE_U, TANK_V, GAUGE_W, GAUGE_H);
    }

    public static void tankTooltip(GuiContainer gui, ICFluidTank tank, int capacity, int frameX, int frameY, int mx, int my, List<String> out) {
        int x = gui.getGuiLeft() + frameX + FLUID_OFFSET;
        int y = gui.getGuiTop() + frameY + FLUID_OFFSET;
        if (mx < x || mx >= x + FLUID_W || my < y || my >= y + FLUID_H) { return; }
        FluidStack fluid = tank.getFluid();
        if (fluid != null && fluid.amount > 0) { out.add(fluid.getLocalizedName()); }
        out.add(tank.getFluidAmount() + " / " + capacity + " mB");
    }
}
