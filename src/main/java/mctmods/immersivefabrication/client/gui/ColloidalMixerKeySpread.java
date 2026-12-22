package mctmods.immersivefabrication.client.gui;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.gui.ColloidalMixerMenu;
import mctmods.immersivefabrication.common.multiblocks.metal.logic.ColloidalMixerLogic;
import mctmods.immersivefabrication.common.recipes.ColloidalMixerRecipe;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

public class ColloidalMixerKeySpread {
    private static final ResourceLocation SHEET = ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "textures/gui/colloidal_mixer_keys.png");
    private static final String LANG = "gui." + ImmersiveFabrication.MODID + ".colloidal_mixer.";
    private static final int BUTTON_X = 19;
    private static final int BUTTON_Y = 25;
    private static final int BUTTON_SIZE = 20;
    private static final int BUTTON_ITEM_INSET = 2;
    private static final int BUTTON_HOVERED_U = 22;
    private static final int BUTTON_PRESSED_U = 44;
    private static final int CELL_U = 66;
    private static final int CELL_HOVERED_U = 86;
    private static final int CELL_SELECTED_U = 106;
    private static final int CELL_SIZE = 18;
    private static final int CELL_ITEM_INSET = 1;
    private static final int KNOB_U = 126;
    private static final int KNOB_DISABLED_U = 136;
    private static final int KNOB_W = 8;
    private static final int KNOB_H = 15;
    private static final int SPREAD_V = 24;
    private static final int SPREAD_X = 41;
    private static final int SPREAD_Y = 10;
    private static final int SPREAD_W = 128;
    private static final int SPREAD_H = 102;
    private static final int GRID_X = 47;
    private static final int GRID_Y = 16;
    private static final int COLUMNS = 6;
    private static final int ROWS = 5;
    private static final int TRACK_X = 157;
    private static final int TRACK_H = 90;
    private static final long CYCLE_MS = 1000L;
    private final ColloidalMixerMenu menu;
    private final List<ColloidalMixerRecipe> recipes;
    private int scrollRow;
    private int heldButton = -1;
    private boolean dragging;

    ColloidalMixerKeySpread(ColloidalMixerMenu menu, Level level) {
        this.menu = menu;
        this.recipes = ColloidalMixerRecipe.all(level);
    }

    private ItemStack keyOf(int index) {
        ItemStack[] shown = recipes.get(index).getKey().getItems();
        return shown.length == 0 ? ItemStack.EMPTY : shown[(int) (Util.getMillis() / CYCLE_MS % shown.length)];
    }

    private int pickedIndex() { return recipes.indexOf(menu.getPickedRecipe()); }

    void draw(GuiGraphics graphics, int left, int top, int x, int y) {
        boolean open = menu.isSpreadOpen();
        int picked = pickedIndex();
        int buttonU = open ? BUTTON_PRESSED_U : overButton(x, y) ? BUTTON_HOVERED_U : 0;
        graphics.blit(SHEET, left + BUTTON_X, top + BUTTON_Y, buttonU, 0, BUTTON_SIZE, BUTTON_SIZE);
        if (picked >= 0) { graphics.renderItem(keyOf(picked), left + BUTTON_X + BUTTON_ITEM_INSET, top + BUTTON_Y + BUTTON_ITEM_INSET); }
        if (!open) { return; }
        graphics.blit(SHEET, left + SPREAD_X, top + SPREAD_Y, 0, SPREAD_V, SPREAD_W, SPREAD_H);
        int first = scrollRow * COLUMNS;
        int end = Math.min(recipes.size(), first + ROWS * COLUMNS);
        int hovered = cellAt(x, y);
        for (int i = first; i < end; i++) {
            int u = i == picked ? CELL_SELECTED_U : i == hovered ? CELL_HOVERED_U : CELL_U;
            graphics.blit(SHEET, left + cellX(i - first), top + cellY(i - first), u, 0, CELL_SIZE, CELL_SIZE);
        }
        int maxRow = maxRow();
        int knobY = maxRow == 0 ? GRID_Y : GRID_Y + (TRACK_H - KNOB_H) * scrollRow / maxRow;
        graphics.blit(SHEET, left + TRACK_X, top + knobY, maxRow == 0 ? KNOB_DISABLED_U : KNOB_U, 0, KNOB_W, KNOB_H);
        for (int i = first; i < end; i++) { graphics.renderItem(keyOf(i), left + cellX(i - first) + CELL_ITEM_INSET, top + cellY(i - first) + CELL_ITEM_INSET); }
    }

    private static int cellX(int cell) { return GRID_X + cell % COLUMNS * CELL_SIZE; }

    private static int cellY(int cell) { return GRID_Y + cell / COLUMNS * CELL_SIZE; }

    private static boolean inside(double x, double y, int left, int top, int w, int h) { return x >= left && x < left + w && y >= top && y < top + h; }

    private static boolean overButton(double x, double y) { return inside(x, y, BUTTON_X, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE); }

    private boolean overSpread(double x, double y) { return menu.isSpreadOpen() && inside(x, y, SPREAD_X, SPREAD_Y, SPREAD_W, SPREAD_H); }

    boolean covers(int x, int y) { return overButton(x, y) || overSpread(x, y); }

    private int cellAt(int x, int y) {
        if (!inside(x, y, GRID_X, GRID_Y, COLUMNS * CELL_SIZE, ROWS * CELL_SIZE)) { return -1; }
        int index = (scrollRow + (y - GRID_Y) / CELL_SIZE) * COLUMNS + (x - GRID_X) / CELL_SIZE;
        return index < recipes.size() ? index : -1;
    }

    private int maxRow() { return Math.max(0, (recipes.size() + COLUMNS - 1) / COLUMNS - ROWS); }

    void addTooltip(int x, int y, Consumer<Component> addLine) {
        boolean button = overButton(x, y);
        int index = button ? pickedIndex() : cellAt(x, y);
        if (index < 0) {
            if (button) { addLine.accept(Component.translatable(LANG + "pick")); }
            return;
        }
        ItemStack key = keyOf(index);
        if (!key.isEmpty()) { addLine.accept(key.getHoverName()); }
        addLine.accept(Component.translatable(LANG + "makes", new FluidStack(recipes.get(index).getOutput(), ColloidalMixerLogic.BUCKET).getHoverName()));
        if (button) { addLine.accept(Component.translatable(LANG + "clear")); }
    }

    boolean press(double x, double y, int mouseButton) {
        if (overButton(x, y)) {
            if (mouseButton == 0) { menu.setSpreadOpen(!menu.isSpreadOpen()); }
            else if (mouseButton == 1 && Screen.hasShiftDown() && menu.getPickedRecipe() != null) { sendButton(ColloidalMixerMenu.CLEAR_BUTTON); }
        }
        else if (!overSpread(x, y)) { return false; }
        else if (mouseButton == 0) {
            int cell = cellAt((int) x, (int) y);
            if (cell >= 0) {
                sendButton(ColloidalMixerMenu.FIRST_RECIPE_BUTTON + cell);
                menu.setSpreadOpen(false);
            }
            else if (maxRow() > 0 && inside(x, y, TRACK_X, GRID_Y, KNOB_W, TRACK_H)) {
                dragging = true;
                drag(y);
            }
        }
        heldButton = mouseButton;
        return true;
    }

    boolean drag(double y) {
        if (dragging) { scrollTo((int) Math.round((y - GRID_Y - KNOB_H / 2.0) * maxRow() / (TRACK_H - KNOB_H))); }
        return heldButton >= 0;
    }

    boolean release(int mouseButton) {
        if (mouseButton != heldButton) { return false; }
        heldButton = -1;
        dragging = false;
        return true;
    }

    boolean wheel(double x, double y, double delta) {
        if (delta == 0 || !overSpread(x, y)) { return false; }
        scrollTo(scrollRow - (int) Math.signum(delta));
        return true;
    }

    private void scrollTo(int row) { scrollRow = Mth.clamp(row, 0, maxRow()); }

    private void sendButton(int button) {
        MultiPlayerGameMode mode = Minecraft.getInstance().gameMode;
        if (mode != null) { mode.handleInventoryButtonClick(menu.containerId, button); }
    }
}
