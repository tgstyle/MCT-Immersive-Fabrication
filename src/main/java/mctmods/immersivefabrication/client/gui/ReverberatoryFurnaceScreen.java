package mctmods.immersivefabrication.client.gui;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.gui.ReverberatoryFurnaceMenu;

import com.immersiveconvergence.api.client.gui.BaseContainerScreen;
import com.immersiveconvergence.api.client.gui.GuiFill;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import javax.annotation.Nonnull;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class ReverberatoryFurnaceScreen extends BaseContainerScreen<ReverberatoryFurnaceMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "textures/gui/reverberatory_furnace.png");
    private static final int PANEL_W = 176;
    private static final int PANEL_H = 166;
    private static final int FLAME_U = 179;
    private static final int FLAME_V = 1;
    private static final int FLAME_W = 9;
    private static final int FLAME_H = 12;
    private static final int FLAME_X = 48;
    private static final int FLAME_Y = 37;
    private static final int ARROW_U = 196;
    private static final int ARROW_V = 0;
    private static final int ARROW_W = 21;
    private static final int ARROW_H = 16;
    private static final int ARROW_X = 76;
    private static final int ARROW_Y = 35;
    private static final int BUTTON_X = 148;
    private static final int BUTTON_SIZE = 18;
    private static final int MODE_Y = 22;
    private static final int OUTPUT_Y = 46;
    private static final int ICON_SIZE = 16;
    private static final int ICON_U = 176;
    private static final int MODE_V = 24;
    private static final int OUTPUT_V = 44;
    private static final int ICON_STEP = 20;
    private static final String[] MODE_KEYS = {"furnace", "alloy", "automatic"};
    private static final String[] OUTPUT_KEYS = {"ingots", "blocks"};
    private Button modeButton;
    private Button outputButton;

    public ReverberatoryFurnaceScreen(ReverberatoryFurnaceMenu menu, Inventory inventoryPlayer, Component title) {
        super(menu, inventoryPlayer, title, TEXTURE);
        imageWidth = PANEL_W;
        imageHeight = PANEL_H;
    }

    @Override protected void init() {
        super.init();
        modeButton = addRenderableWidget(new IconButton(leftPos + BUTTON_X, topPos + MODE_Y, MODE_V, () -> menu.getMode().ordinal(), ReverberatoryFurnaceMenu.MODE_BUTTON));
        outputButton = addRenderableWidget(new IconButton(leftPos + BUTTON_X, topPos + OUTPUT_Y, OUTPUT_V, () -> menu.isBlockMode() ? 1 : 0, ReverberatoryFurnaceMenu.OUTPUT_BUTTON));
    }

    @Override protected void drawContainerBackgroundPre(@Nonnull GuiGraphics graphics) {
        int burnMax = menu.getBurnMax();
        if (burnMax > 0) { GuiFill.fillUp(graphics, this, TEXTURE, FLAME_X, FLAME_Y, FLAME_U, FLAME_V, FLAME_W, FLAME_H, (float) menu.getBurn() / burnMax); }
        GuiFill.fillRight(graphics, this, TEXTURE, ARROW_X, ARROW_Y, ARROW_U, ARROW_V, ARROW_W, ARROW_H, menu.getFill() / 1000f);
    }

    @Override protected void gatherAdditionalTooltips(int mouseX, int mouseY, Consumer<Component> addLine) {
        if (modeButton.isMouseOver(mouseX, mouseY)) { addLine.accept(Component.translatable("gui.immersivefabrication.reverberatory.mode." + MODE_KEYS[menu.getMode().ordinal()])); }
        else if (outputButton.isMouseOver(mouseX, mouseY)) { addLine.accept(Component.translatable("gui.immersivefabrication.reverberatory.output." + OUTPUT_KEYS[menu.isBlockMode() ? 1 : 0])); }
    }

    @Override protected void renderLabels(@Nonnull GuiGraphics graphics, int mouseX, int mouseY) {}

    private void press(int id) {
        MultiPlayerGameMode gameMode = Minecraft.getInstance().gameMode;
        if (gameMode != null) { gameMode.handleInventoryButtonClick(menu.containerId, id); }
    }

    private final class IconButton extends Button {
        private final int iconV;
        private final IntSupplier state;

        private IconButton(int x, int y, int iconV, IntSupplier state, int id) {
            super(x, y, BUTTON_SIZE, BUTTON_SIZE, Component.empty(), button -> press(id), DEFAULT_NARRATION);
            this.iconV = iconV;
            this.state = state;
        }

        @Override public void renderWidget(@Nonnull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
            super.renderWidget(graphics, mouseX, mouseY, partialTicks);
            graphics.blit(TEXTURE, getX() + 1, getY() + 1, ICON_U + ICON_STEP * state.getAsInt(), iconV, ICON_SIZE, ICON_SIZE);
        }
    }
}
