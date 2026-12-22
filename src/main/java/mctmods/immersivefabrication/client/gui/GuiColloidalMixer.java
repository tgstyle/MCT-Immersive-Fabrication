package mctmods.immersivefabrication.client.gui;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.client.util.IFabGuiPainter;
import mctmods.immersivefabrication.common.gui.ContainerColloidalMixer;
import mctmods.immersivefabrication.common.multiblocks.metal.types.ColloidalMixerType;
import mctmods.immersivefabrication.common.tileentities.TileEntityColloidalMixerMaster;

import com.immersiveconvergence.api.client.ICClientUtils;
import com.immersiveconvergence.api.client.gui.GuiICContainerBase;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import org.lwjgl.input.Mouse;

public class GuiColloidalMixer extends GuiICContainerBase {
    private static final ResourceLocation TEXTURE = new ResourceLocation(ImmersiveFabrication.MODID, "textures/gui/colloidal_mixer.png");
    private static final String LANG = "gui." + ImmersiveFabrication.MODID + ".colloidal_mixer.";
    private static final int PANEL_W = 176;
    private static final int PANEL_H = 222;
    private static final int TANK1_X = 19;
    private static final int TANK2_X = 137;
    private static final int TANK_Y = 60;
    private static final int VESSEL_X = 51;
    private static final int VESSEL_INSIDE_W = 70;
    private static final int GAUGE_U = 177;
    private static final int OUTLINE_U = 198;
    private static final int LOCK_U = 219;
    private static final int VESSEL_GAUGE_V = 52;
    private static final int VESSEL_GAUGE_W = 74;
    private static final int PX_PER_BUCKET = 6;
    private static final int POWER_X = 144;
    private static final int POWER_Y = 15;
    private static final int POWER_U = 236;
    private static final int POWER_W = 7;
    private static final int POWER_H = 39;
    private static final int STATUS_X = 9;
    private static final int STATUS_Y = 117;
    private static final int STATUS_W = 158;
    private static final int STATUS_H = 9;
    private static final int STATUS_TEXT_X = 11;
    private static final int STATUS_TEXT_Y = 118;
    private static final int STATUS_TEXT_W = 156;
    private static final int STATUS_COLOR = 0xFFFFFF;
    private static final int STATUS_TOOLTIP_RAISE = 18;
    private static final String ELLIPSIS = "...";
    private static final int ARM_Y = 62;
    private static final int ARM_H = 46;
    private static final int[][] ARM_FRAMES = {{177, 104, 34, 71}, {212, 104, 34, 71}, {212, 151, 28, 74}, {206, 198, 18, 79}, {247, 104, 8, 84}, {225, 198, 18, 79}, {177, 198, 28, 74}, {177, 151, 34, 71}};
    private static final float ARM_STEP = 22.5f;
    private static final float ARM_SPEED = 9f;
    private static final float VESSEL_TINT = 0.4f;
    private final TileEntityColloidalMixerMaster tile;
    private final ColloidalMixerKeySpread keySpread;
    private float armAngle;

    public GuiColloidalMixer(InventoryPlayer inventoryPlayer, TileEntityColloidalMixerMaster tile) {
        super(new ContainerColloidalMixer(inventoryPlayer, tile));
        this.tile = tile;
        keySpread = new ColloidalMixerKeySpread(tile, (ContainerColloidalMixer) inventorySlots);
        xSize = PANEL_W;
        ySize = PANEL_H;
    }

    @Override public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int x = Mouse.getEventX() * width / mc.displayWidth;
        int y = height - Mouse.getEventY() * height / mc.displayHeight - 1;
        keySpread.wheel(x - guiLeft, y - guiTop, Mouse.getEventDWheel());
    }

    @Override protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (!keySpread.press(mouseX - guiLeft, mouseY - guiTop, mouseButton)) { super.mouseClicked(mouseX, mouseY, mouseButton); }
    }

    @Override protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        if (!keySpread.drag(mouseY - guiTop)) { super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick); }
    }

    @Override protected void mouseReleased(int mouseX, int mouseY, int state) {
        if (!keySpread.release(state)) { super.mouseReleased(mouseX, mouseY, state); }
    }

    @Override public void updateScreen() {
        super.updateScreen();
        if (tile.isMixing()) { armAngle = (armAngle + ARM_SPEED) % (ARM_STEP * ARM_FRAMES.length); }
    }

    @Override protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1f, 1f, 1f, 1f);
        mc.getTextureManager().bindTexture(TEXTURE);
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, PANEL_W, PANEL_H);
        ColloidalMixerType status = tile.getStatus();
        drawTank(tile.getTank1().getFluid(), TANK1_X);
        if (tile.isSecondTankLocked()) { drawTexturedModalRect(guiLeft + TANK2_X + IFabGuiPainter.FLUID_OFFSET, guiTop + TANK_Y + IFabGuiPainter.FLUID_OFFSET, LOCK_U, 0, IFabGuiPainter.FLUID_W, IFabGuiPainter.FLUID_H); }
        else { drawTank(tile.getTank2().getFluid(), TANK2_X); }
        if (status == ColloidalMixerType.WRONG_FLUID_1) { drawOutline(TANK1_X); }
        if (status == ColloidalMixerType.WRONG_FLUID_2) { drawOutline(TANK2_X); }
        drawVessel(partialTicks);
        ICClientUtils.drawFillUp(this, POWER_X, POWER_Y, POWER_U, 0, POWER_W, POWER_H, tile.energyStorage.getEnergyStored() / (float) TileEntityColloidalMixerMaster.ENERGY_CAPACITY);
        keySpread.draw(this, guiLeft, guiTop, mouseX - guiLeft, mouseY - guiTop);
    }

    private void drawTank(@Nullable FluidStack fluid, int frameX) {
        if (fluid != null) { drawFluid(fluid, frameX + IFabGuiPainter.FLUID_OFFSET, IFabGuiPainter.FLUID_W, height(fluid.amount), 1f); }
        drawTexturedModalRect(guiLeft + frameX, guiTop + TANK_Y, GAUGE_U, 0, IFabGuiPainter.GAUGE_W, IFabGuiPainter.GAUGE_H);
    }

    private void drawOutline(int frameX) { drawTexturedModalRect(guiLeft + frameX, guiTop + TANK_Y, OUTLINE_U, 0, IFabGuiPainter.GAUGE_W, IFabGuiPainter.GAUGE_H); }

    private void drawVessel(float partialTicks) {
        drawContents(1f);
        drawArm(partialTicks);
        drawContents(VESSEL_TINT);
        drawTexturedModalRect(guiLeft + VESSEL_X, guiTop + TANK_Y, GAUGE_U, VESSEL_GAUGE_V, VESSEL_GAUGE_W, IFabGuiPainter.GAUGE_H);
    }

    private void drawContents(float alpha) {
        FluidStack output = tile.getBatchOutput();
        int x = VESSEL_X + IFabGuiPainter.FLUID_OFFSET;
        if (output == null) {
            FluidStack held = tile.getVessel().getFluid();
            if (held != null) { drawFluid(held, x, VESSEL_INSIDE_W, height(held.amount), alpha); }
            return;
        }
        List<FluidStack> inputs = tile.getBatchInputs();
        if (!inputs.isEmpty()) { drawFluid(inputs.get(0), x, VESSEL_INSIDE_W, height(output.amount), alpha); }
        drawFluid(output, x, VESSEL_INSIDE_W, height(output.amount), alpha * tile.getProgress() / TileEntityColloidalMixerMaster.BATCH_TICKS);
    }

    private static int height(int amount) { return Math.min(IFabGuiPainter.FLUID_H, amount * PX_PER_BUCKET / TileEntityColloidalMixerMaster.BUCKET); }

    private void drawFluid(FluidStack fluid, int x, int w, int h, float alpha) {
        ICClientUtils.bindAtlas();
        TextureAtlasSprite sprite = mc.getTextureMapBlocks().getAtlasSprite(fluid.getFluid().getStill(fluid).toString());
        int color = fluid.getFluid().getColor(fluid);
        enableBlending();
        GlStateManager.color((color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, alpha);
        ICClientUtils.drawRepeatedSprite(guiLeft + x, guiTop + TANK_Y + IFabGuiPainter.FLUID_OFFSET + IFabGuiPainter.FLUID_H - h, w, h, sprite.getIconWidth(), sprite.getIconHeight(), sprite.getMinU(), sprite.getMaxU(), sprite.getMinV(), sprite.getMaxV());
        GlStateManager.color(1f, 1f, 1f, 1f);
        mc.getTextureManager().bindTexture(TEXTURE);
    }

    private static void enableBlending() {
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
    }

    private void drawArm(float partialTicks) {
        float angle = tile.isMixing() ? armAngle + ARM_SPEED * partialTicks : armAngle;
        int[] frame = ARM_FRAMES[(int)(angle / ARM_STEP) % ARM_FRAMES.length];
        enableBlending();
        drawTexturedModalRect(guiLeft + frame[3], guiTop + ARM_Y, frame[0], frame[1], frame[2], ARM_H);
    }

    @Override protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String text = statusText();
        if (fontRenderer.getStringWidth(text) > STATUS_TEXT_W) { text = fontRenderer.trimStringToWidth(text, STATUS_TEXT_W - fontRenderer.getStringWidth(ELLIPSIS)) + ELLIPSIS; }
        fontRenderer.drawString(text, STATUS_TEXT_X, STATUS_TEXT_Y, STATUS_COLOR);
    }

    private String statusText() {
        ColloidalMixerType status = tile.getStatus();
        String key = LANG + "status." + status.name().toLowerCase(Locale.ROOT);
        switch (status) {
            case RUNNING: return I18n.format(key, percent());
            case MISSING_ITEM: return I18n.format(key, tile.getStatusItem().getDisplayName());
            case MISSING_FLUID: return I18n.format(key, fluidName(tile.getStatusFluid()));
            default: return I18n.format(key);
        }
    }

    private int percent() { return tile.getProgress() * 100 / TileEntityColloidalMixerMaster.BATCH_TICKS; }

    private static String fluidName(String name) {
        Fluid fluid = FluidRegistry.getFluid(name);
        return fluid == null ? name : fluid.getLocalizedName(new FluidStack(fluid, TileEntityColloidalMixerMaster.BUCKET));
    }

    @Override protected void renderHoveredToolTip(int mouseX, int mouseY) {
        super.renderHoveredToolTip(mouseX, mouseY);
        List<String> lines = new ArrayList<>();
        if (keySpread.covers(mouseX - guiLeft, mouseY - guiTop)) { keySpread.addTooltip(mouseX - guiLeft, mouseY - guiTop, lines); }
        else if (hoversInside(TANK1_X, IFabGuiPainter.FLUID_W, mouseX, mouseY)) { ICClientUtils.addFluidTooltip(tile.getTank1().getFluid(), lines, TileEntityColloidalMixerMaster.INPUT_TANK); }
        else if (hoversInside(TANK2_X, IFabGuiPainter.FLUID_W, mouseX, mouseY)) {
            boolean locked = tile.isSecondTankLocked();
            FluidStack held = tile.getTank2().getFluid();
            if (locked) { lines.add(I18n.format(LANG + "locked")); }
            if (!locked || held != null) { ICClientUtils.addFluidTooltip(held, lines, TileEntityColloidalMixerMaster.INPUT_TANK); }
        }
        else if (hoversInside(VESSEL_X, VESSEL_INSIDE_W, mouseX, mouseY)) { addVesselTooltip(lines); }
        else if (isPointInRegion(POWER_X, POWER_Y, POWER_W, POWER_H, mouseX, mouseY)) { lines.add(tile.energyStorage.getEnergyStored() + "/" + TileEntityColloidalMixerMaster.ENERGY_CAPACITY + " RF"); }
        else if (isPointInRegion(STATUS_X, STATUS_Y, STATUS_W, STATUS_H, mouseX, mouseY)) {
            String text = statusText();
            if (fontRenderer.getStringWidth(text) > STATUS_TEXT_W) { drawHoveringText(text, mouseX, mouseY - STATUS_TOOLTIP_RAISE); }
        }
        if (!lines.isEmpty()) { drawHoveringText(lines, mouseX, mouseY); }
    }

    private boolean hoversInside(int frameX, int w, int mouseX, int mouseY) { return isPointInRegion(frameX + IFabGuiPainter.FLUID_OFFSET, TANK_Y + IFabGuiPainter.FLUID_OFFSET, w, IFabGuiPainter.FLUID_H, mouseX, mouseY); }

    private void addVesselTooltip(List<String> lines) {
        FluidStack output = tile.getBatchOutput();
        if (output == null) {
            ICClientUtils.addFluidTooltip(tile.getVessel().getFluid(), lines, TileEntityColloidalMixerMaster.VESSEL);
            return;
        }
        lines.add(output.getLocalizedName());
        lines.add(I18n.format(LANG + "batch", percent()));
    }
}
