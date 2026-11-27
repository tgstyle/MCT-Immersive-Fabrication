package mctmods.immersivefabrication.client.util;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import java.util.function.Consumer;

public final class IFabGuiPainter {
    private static final int FLUID_OFFSET = 2;
    private static final int FLUID_W = 16;
    private static final int FLUID_H = 47;
    private static final int GAUGE_U = 176;
    private static final int TANK_V = 31;
    private static final int GAUGE_W = 20;
    private static final int GAUGE_H = 51;

    private IFabGuiPainter() {}

    public static void fillUp(GuiGraphics graphics, ResourceLocation texture, AbstractContainerScreen<?> screen, int x, int y, int u, int v, int w, int h, float fraction) {
        int height = Math.round(h * fraction);
        if (height > 0) { graphics.blit(texture, screen.getGuiLeft() + x, screen.getGuiTop() + y + h - height, u, v + h - height, w, height); }
    }

    public static void fillRight(GuiGraphics graphics, ResourceLocation texture, AbstractContainerScreen<?> screen, int x, int y, int u, int v, int w, int h, float fraction) {
        int width = Math.round(w * fraction);
        if (width > 0) { graphics.blit(texture, screen.getGuiLeft() + x, screen.getGuiTop() + y, u, v, width, h); }
    }

    public static void tank(GuiGraphics graphics, ResourceLocation texture, AbstractContainerScreen<?> screen, FluidTank tank, int capacity, int frameX, int frameY, int fluidU) {
        fillUp(graphics, texture, screen, frameX + FLUID_OFFSET, frameY + FLUID_OFFSET, fluidU, TANK_V, FLUID_W, FLUID_H, Math.min(tank.getFluidAmount(), capacity) / (float) capacity);
        graphics.blit(texture, screen.getGuiLeft() + frameX, screen.getGuiTop() + frameY, GAUGE_U, TANK_V, GAUGE_W, GAUGE_H);
    }

    public static void tankTooltip(AbstractContainerScreen<?> screen, FluidTank tank, int capacity, int frameX, int frameY, int mouseX, int mouseY, Consumer<Component> addLine) {
        int x = screen.getGuiLeft() + frameX + FLUID_OFFSET;
        int y = screen.getGuiTop() + frameY + FLUID_OFFSET;
        if (mouseX < x || mouseX >= x + FLUID_W || mouseY < y || mouseY >= y + FLUID_H) { return; }
        FluidStack fluid = tank.getFluid();
        if (!fluid.isEmpty()) { addLine.accept(fluid.getHoverName()); }
        addLine.accept(Component.literal(tank.getFluidAmount() + " / " + capacity + " mB"));
    }
}
