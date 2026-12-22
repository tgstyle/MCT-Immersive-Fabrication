package mctmods.immersivefabrication.client.gui;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.gui.ContainerColloidalMixer;
import mctmods.immersivefabrication.common.recipes.ColloidalMixerRecipe;
import mctmods.immersivefabrication.common.recipes.ColloidalMixerRecipes;
import mctmods.immersivefabrication.common.tileentities.TileEntityColloidalMixerMaster;

import com.immersiveconvergence.ImmersiveConvergence;
import com.immersiveconvergence.api.network.TileSyncMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;
import java.util.ArrayList;
import java.util.List;

public class ColloidalMixerKeySpread {
    private static final ResourceLocation SHEET = new ResourceLocation(ImmersiveFabrication.MODID, "textures/gui/colloidal_mixer_keys.png");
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
    private final TileEntityColloidalMixerMaster tile;
    private final ContainerColloidalMixer container;
    private final List<ColloidalMixerRecipe> recipes = ColloidalMixerRecipes.all();
    private final List<List<ItemStack>> keys = new ArrayList<>();
    private int scrollRow;
    private int heldButton = -1;
    private boolean dragging;

    ColloidalMixerKeySpread(TileEntityColloidalMixerMaster tile, ContainerColloidalMixer container) {
        this.tile = tile;
        this.container = container;
        for (ColloidalMixerRecipe recipe : recipes) { keys.add(shownKeys(recipe)); }
    }

    private static List<ItemStack> shownKeys(ColloidalMixerRecipe recipe) {
        List<ItemStack> shown = new ArrayList<>();
        for (ItemStack stack : recipe.getKey().getStackList()) {
            if (stack.getMetadata() != OreDictionary.WILDCARD_VALUE) {
                shown.add(stack);
                continue;
            }
            NonNullList<ItemStack> kinds = NonNullList.create();
            stack.getItem().getSubItems(CreativeTabs.SEARCH, kinds);
            if (kinds.isEmpty()) {
                ItemStack plain = stack.copy();
                plain.setItemDamage(0);
                kinds.add(plain);
            }
            shown.addAll(kinds);
        }
        return shown;
    }

    private ItemStack keyOf(int index) {
        List<ItemStack> shown = keys.get(index);
        return shown.isEmpty() ? ItemStack.EMPTY : shown.get((int) (Minecraft.getSystemTime() / CYCLE_MS % shown.size()));
    }

    private int pickedIndex() { return recipes.indexOf(tile.getPickedRecipe()); }

    void draw(Gui gui, int left, int top, int x, int y) {
        Minecraft mc = Minecraft.getMinecraft();
        boolean open = container.isSpreadOpen();
        int picked = pickedIndex();
        GlStateManager.color(1f, 1f, 1f, 1f);
        mc.getTextureManager().bindTexture(SHEET);
        int buttonU = open ? BUTTON_PRESSED_U : overButton(x, y) ? BUTTON_HOVERED_U : 0;
        gui.drawTexturedModalRect(left + BUTTON_X, top + BUTTON_Y, buttonU, 0, BUTTON_SIZE, BUTTON_SIZE);
        if (picked >= 0) { drawItem(keyOf(picked), left + BUTTON_X + BUTTON_ITEM_INSET, top + BUTTON_Y + BUTTON_ITEM_INSET); }
        if (!open) { return; }
        mc.getTextureManager().bindTexture(SHEET);
        gui.drawTexturedModalRect(left + SPREAD_X, top + SPREAD_Y, 0, SPREAD_V, SPREAD_W, SPREAD_H);
        int first = scrollRow * COLUMNS;
        int end = Math.min(recipes.size(), first + ROWS * COLUMNS);
        int hovered = cellAt(x, y);
        for (int i = first; i < end; i++) {
            int u = i == picked ? CELL_SELECTED_U : i == hovered ? CELL_HOVERED_U : CELL_U;
            gui.drawTexturedModalRect(left + cellX(i - first), top + cellY(i - first), u, 0, CELL_SIZE, CELL_SIZE);
        }
        int maxRow = maxRow();
        int knobY = maxRow == 0 ? GRID_Y : GRID_Y + (TRACK_H - KNOB_H) * scrollRow / maxRow;
        gui.drawTexturedModalRect(left + TRACK_X, top + knobY, maxRow == 0 ? KNOB_DISABLED_U : KNOB_U, 0, KNOB_W, KNOB_H);
        for (int i = first; i < end; i++) { drawItem(keyOf(i), left + cellX(i - first) + CELL_ITEM_INSET, top + cellY(i - first) + CELL_ITEM_INSET); }
    }

    private static void drawItem(ItemStack stack, int x, int y) {
        RenderHelper.enableGUIStandardItemLighting();
        GlStateManager.enableRescaleNormal();
        Minecraft.getMinecraft().getRenderItem().renderItemAndEffectIntoGUI(stack, x, y);
        GlStateManager.disableRescaleNormal();
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableLighting();
        GlStateManager.color(1f, 1f, 1f, 1f);
    }

    private static int cellX(int cell) { return GRID_X + cell % COLUMNS * CELL_SIZE; }

    private static int cellY(int cell) { return GRID_Y + cell / COLUMNS * CELL_SIZE; }

    private static boolean inside(int x, int y, int left, int top, int w, int h) { return x >= left && x < left + w && y >= top && y < top + h; }

    private static boolean overButton(int x, int y) { return inside(x, y, BUTTON_X, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE); }

    private boolean overSpread(int x, int y) { return container.isSpreadOpen() && inside(x, y, SPREAD_X, SPREAD_Y, SPREAD_W, SPREAD_H); }

    boolean covers(int x, int y) { return overButton(x, y) || overSpread(x, y); }

    private int cellAt(int x, int y) {
        if (!inside(x, y, GRID_X, GRID_Y, COLUMNS * CELL_SIZE, ROWS * CELL_SIZE)) { return -1; }
        int index = (scrollRow + (y - GRID_Y) / CELL_SIZE) * COLUMNS + (x - GRID_X) / CELL_SIZE;
        return index < recipes.size() ? index : -1;
    }

    private int maxRow() { return Math.max(0, (recipes.size() + COLUMNS - 1) / COLUMNS - ROWS); }

    void addTooltip(int x, int y, List<String> lines) {
        boolean button = overButton(x, y);
        int index = button ? pickedIndex() : cellAt(x, y);
        if (index < 0) {
            if (button) { lines.add(I18n.format(LANG + "pick")); }
            return;
        }
        ItemStack key = keyOf(index);
        if (!key.isEmpty()) { lines.add(key.getDisplayName()); }
        Fluid output = recipes.get(index).getOutput();
        lines.add(I18n.format(LANG + "makes", output.getLocalizedName(new FluidStack(output, TileEntityColloidalMixerMaster.BUCKET))));
        if (button) { lines.add(I18n.format(LANG + "clear")); }
    }

    boolean press(int x, int y, int mouseButton) {
        if (overButton(x, y)) {
            if (mouseButton == 0) { container.setSpreadOpen(!container.isSpreadOpen()); }
            else if (mouseButton == 1 && GuiScreen.isShiftKeyDown() && tile.getPickedRecipe() != null) { sendPick(""); }
        }
        else if (!overSpread(x, y)) { return false; }
        else if (mouseButton == 0) {
            int cell = cellAt(x, y);
            if (cell >= 0) {
                sendPick(recipes.get(cell).getId());
                container.setSpreadOpen(false);
            }
            else if (maxRow() > 0 && inside(x, y, TRACK_X, GRID_Y, KNOB_W, TRACK_H)) {
                dragging = true;
                drag(y);
            }
        }
        heldButton = mouseButton;
        return true;
    }

    boolean drag(int y) {
        if (dragging) { scrollTo(Math.round((y - GRID_Y - KNOB_H / 2f) * maxRow() / (TRACK_H - KNOB_H))); }
        return heldButton >= 0;
    }

    boolean release(int mouseButton) {
        if (mouseButton != heldButton) { return false; }
        heldButton = -1;
        dragging = false;
        return true;
    }

    void wheel(int x, int y, int delta) {
        if (delta != 0 && overSpread(x, y)) { scrollTo(scrollRow - Integer.signum(delta)); }
    }

    private void scrollTo(int row) { scrollRow = MathHelper.clamp(row, 0, maxRow()); }

    private void sendPick(String id) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("recipe", id);
        ImmersiveConvergence.packetHandler.sendToServer(new TileSyncMessage(tile, tag));
    }
}
