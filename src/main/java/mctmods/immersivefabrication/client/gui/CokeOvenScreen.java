package mctmods.immersivefabrication.client.gui;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.client.util.IFabGuiPainter;
import mctmods.immersivefabrication.common.gui.CokeOvenMenu;
import mctmods.immersivefabrication.common.multiblocks.stone.cokeoven.CokeOvenRules;
import mctmods.immersivefabrication.common.multiblocks.stone.cokeoven.CokeOvenStacks;

import com.immersiveconvergence.api.client.gui.BaseContainerScreen;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import javax.annotation.Nonnull;
import java.util.function.Consumer;

public class CokeOvenScreen extends BaseContainerScreen<CokeOvenMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "textures/gui/coke_oven.png");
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
    private static final int GAS_FLUID_U = 200;
    private static final int FLUE_FLUID_U = 220;

    public CokeOvenScreen(CokeOvenMenu menu, Inventory inventoryPlayer, Component title) {
        super(menu, inventoryPlayer, title, TEXTURE);
        imageWidth = PANEL_W;
        imageHeight = PANEL_H;
    }

    @Override protected void drawContainerBackgroundPre(@Nonnull GuiGraphics graphics) {
        if (menu.getBurn(0) > 0) { graphics.blit(TEXTURE, leftPos + FLAME_LEFT_X, topPos + FLAME_Y, FLAME_U, FLAME_V, FLAME_SIZE, FLAME_SIZE); }
        if (menu.getBurn(1) > 0) { graphics.blit(TEXTURE, leftPos + FLAME_RIGHT_X, topPos + FLAME_Y, FLAME_U, FLAME_V, FLAME_SIZE, FLAME_SIZE); }
        drawChamber(graphics);
        drawArrow(graphics);
        IFabGuiPainter.tank(graphics, TEXTURE, this, menu.getRcog(), CokeOvenRules.TANK, GAS_FRAME_X, TANK_FRAME_Y, GAS_FLUID_U);
        IFabGuiPainter.tank(graphics, TEXTURE, this, menu.getFlue(), CokeOvenRules.TANK, FLUE_FRAME_X, TANK_FRAME_Y, FLUE_FLUID_U);
    }

    private void drawChamber(GuiGraphics graphics) {
        ItemStack chamber = menu.getChamber();
        if (CokeOvenStacks.isCoalBlock(chamber)) {
            graphics.blit(TEXTURE, leftPos + CHAMBER_X, topPos + CHAMBER_Y, COAL_U, CHAMBER_V, CHAMBER_SIZE, CHAMBER_SIZE);
            if (menu.isLit() && !menu.isDoorOpen() && !menu.isPaused()) {
                RenderSystem.enableBlend();
                graphics.blit(TEXTURE, leftPos + CHAMBER_X, topPos + CHAMBER_Y, GLOW_U, CHAMBER_V, CHAMBER_SIZE, CHAMBER_SIZE);
                RenderSystem.disableBlend();
            }
        }
        else if (CokeOvenStacks.isCokeBlock(chamber)) { graphics.blit(TEXTURE, leftPos + CHAMBER_X, topPos + CHAMBER_Y, COKE_U, CHAMBER_V, CHAMBER_SIZE, CHAMBER_SIZE); }
    }

    private void drawArrow(GuiGraphics graphics) { IFabGuiPainter.fillUp(graphics, TEXTURE, this, ARROW_X, ARROW_Y, ARROW_U, ARROW_V, ARROW_W, ARROW_H, menu.getProgress() / ARROW_MAX); }

    @Override protected void renderLabels(@Nonnull GuiGraphics graphics, int mouseX, int mouseY) {}

    @Override protected void gatherAdditionalTooltips(int mouseX, int mouseY, Consumer<Component> addLine) {
        IFabGuiPainter.tankTooltip(this, menu.getRcog(), CokeOvenRules.TANK, GAS_FRAME_X, TANK_FRAME_Y, mouseX, mouseY, addLine);
        IFabGuiPainter.tankTooltip(this, menu.getFlue(), CokeOvenRules.TANK, FLUE_FRAME_X, TANK_FRAME_Y, mouseX, mouseY, addLine);
    }
}
