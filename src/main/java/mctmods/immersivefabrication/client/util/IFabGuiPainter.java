package mctmods.immersivefabrication.client.util;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;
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

    public static void fillUp(GuiGraphics graphics, AbstractContainerScreen<?> gui, ResourceLocation texture, int x, int y, int u, int v, int w, int h, float fraction) {
        int height = Math.round(h * fraction);
        if (height > 0) { graphics.blit(texture, gui.getGuiLeft() + x, gui.getGuiTop() + y + h - height, u, v + h - height, w, height); }
    }

    public static void fillRight(GuiGraphics graphics, AbstractContainerScreen<?> gui, ResourceLocation texture, int x, int y, int u, int v, int w, int h, float fraction) {
        int width = Math.round(w * fraction);
        if (width > 0) { graphics.blit(texture, gui.getGuiLeft() + x, gui.getGuiTop() + y, u, v, width, h); }
    }

    public static void tank(GuiGraphics graphics, AbstractContainerScreen<?> gui, ResourceLocation texture, IFluidTank tank, int capacity, int frameX, int frameY, int fluidU) {
        fillUp(graphics, gui, texture, frameX + FLUID_OFFSET, frameY + FLUID_OFFSET, fluidU, TANK_V, FLUID_W, FLUID_H, Math.min(tank.getFluidAmount(), capacity) / (float) capacity);
        graphics.blit(texture, gui.getGuiLeft() + frameX, gui.getGuiTop() + frameY, GAUGE_U, TANK_V, GAUGE_W, GAUGE_H);
    }

    public static void tankTooltip(AbstractContainerScreen<?> gui, IFluidTank tank, int capacity, int frameX, int frameY, int mouseX, int mouseY, Consumer<Component> out) {
        int x = gui.getGuiLeft() + frameX + FLUID_OFFSET;
        int y = gui.getGuiTop() + frameY + FLUID_OFFSET;
        if (mouseX < x || mouseX >= x + FLUID_W || mouseY < y || mouseY >= y + FLUID_H) { return; }
        FluidStack fluid = tank.getFluid();
        if (!fluid.isEmpty()) { out.accept(fluid.getDisplayName()); }
        out.accept(Component.literal(tank.getFluidAmount() + " / " + capacity + " mB"));
    }
}
