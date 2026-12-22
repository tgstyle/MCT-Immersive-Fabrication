package mctmods.immersivefabrication.client.gui;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.client.util.IFabGuiPainter;
import mctmods.immersivefabrication.common.gui.ColloidalMixerMenu;
import mctmods.immersivefabrication.common.multiblocks.metal.logic.ColloidalMixerLogic;
import mctmods.immersivefabrication.common.multiblocks.metal.logic.ColloidalMixerStatus;

import com.immersiveconvergence.api.client.FluidRender;
import com.immersiveconvergence.api.client.RenderTypes;
import com.immersiveconvergence.api.client.gui.BaseContainerScreen;
import com.immersiveconvergence.api.client.gui.GuiFill;
import com.immersiveconvergence.api.client.gui.GuiFluidArea;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.Tesselator;
import java.util.Locale;
import java.util.function.Consumer;
import javax.annotation.Nonnull;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;

public class ColloidalMixerScreen extends BaseContainerScreen<ColloidalMixerMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "textures/gui/colloidal_mixer.png");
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
    private final ColloidalMixerKeySpread keySpread;
    private float armAngle;
    private float partialTick;
    private int pointerX;
    private int pointerY;

    public ColloidalMixerScreen(ColloidalMixerMenu menu, Inventory inventoryPlayer, Component title) {
        super(menu, inventoryPlayer, title, TEXTURE);
        keySpread = new ColloidalMixerKeySpread(menu, inventoryPlayer.player.level());
        imageWidth = PANEL_W;
        imageHeight = PANEL_H;
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) { return keySpread.press(mouseX - leftPos, mouseY - topPos, button) || super.mouseClicked(mouseX, mouseY, button); }

    @Override public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) { return keySpread.drag(mouseY - topPos) || super.mouseDragged(mouseX, mouseY, button, dragX, dragY); }

    @Override public boolean mouseReleased(double mouseX, double mouseY, int button) { return keySpread.release(button) || super.mouseReleased(mouseX, mouseY, button); }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double delta) { return keySpread.wheel(mouseX - leftPos, mouseY - topPos, delta) || super.mouseScrolled(mouseX, mouseY, delta); }

    @Override protected void containerTick() {
        super.containerTick();
        if (menu.isMixing()) { armAngle = (armAngle + ARM_SPEED) % (ARM_STEP * ARM_FRAMES.length); }
    }

    @Override public void render(@Nonnull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        partialTick = partialTicks;
        pointerX = mouseX - leftPos;
        pointerY = mouseY - topPos;
        super.render(graphics, mouseX, mouseY, partialTicks);
        if (!isHovering(STATUS_X, STATUS_Y, STATUS_W, STATUS_H, mouseX, mouseY)) { return; }
        Component text = statusText();
        if (font.width(text) > STATUS_TEXT_W) { graphics.renderTooltip(font, text, mouseX, mouseY - STATUS_TOOLTIP_RAISE); }
    }

    @Override protected void drawContainerBackgroundPre(@Nonnull GuiGraphics graphics) {
        ColloidalMixerStatus status = menu.getStatus();
        drawTank(graphics, menu.getTank1().getFluid(), TANK1_X);
        if (menu.isSecondTankLocked()) { blit(graphics, TANK2_X + IFabGuiPainter.FLUID_OFFSET, TANK_Y + IFabGuiPainter.FLUID_OFFSET, LOCK_U, 0, IFabGuiPainter.FLUID_W, IFabGuiPainter.FLUID_H); }
        else { drawTank(graphics, menu.getTank2().getFluid(), TANK2_X); }
        if (status == ColloidalMixerStatus.WRONG_FLUID_1) { drawOutline(graphics, TANK1_X); }
        if (status == ColloidalMixerStatus.WRONG_FLUID_2) { drawOutline(graphics, TANK2_X); }
        drawVessel(graphics);
        GuiFill.fillUp(graphics, this, TEXTURE, POWER_X, POWER_Y, POWER_U, 0, POWER_W, POWER_H, menu.getEnergy().getEnergyStored() / (float) ColloidalMixerLogic.ENERGY_CAPACITY);
        keySpread.draw(graphics, leftPos, topPos, pointerX, pointerY);
    }

    private void blit(GuiGraphics graphics, int x, int y, int u, int v, int w, int h) { graphics.blit(TEXTURE, leftPos + x, topPos + y, u, v, w, h); }

    private void drawTank(GuiGraphics graphics, FluidStack fluid, int frameX) {
        if (!fluid.isEmpty()) { drawFluid(graphics, fluid, frameX + IFabGuiPainter.FLUID_OFFSET, IFabGuiPainter.FLUID_W, height(fluid.getAmount()), 1f); }
        blit(graphics, frameX, TANK_Y, GAUGE_U, 0, IFabGuiPainter.GAUGE_W, IFabGuiPainter.GAUGE_H);
    }

    private void drawOutline(GuiGraphics graphics, int frameX) { blit(graphics, frameX, TANK_Y, OUTLINE_U, 0, IFabGuiPainter.GAUGE_W, IFabGuiPainter.GAUGE_H); }

    private void drawVessel(GuiGraphics graphics) {
        drawContents(graphics, 1f);
        drawArm(graphics);
        drawContents(graphics, VESSEL_TINT);
        blit(graphics, VESSEL_X, TANK_Y, GAUGE_U, VESSEL_GAUGE_V, VESSEL_GAUGE_W, IFabGuiPainter.GAUGE_H);
    }

    private void drawContents(GuiGraphics graphics, float alpha) {
        FluidStack output = menu.getBatchOutput();
        int x = VESSEL_X + IFabGuiPainter.FLUID_OFFSET;
        if (output.isEmpty()) {
            FluidStack held = menu.getVessel().getFluid();
            if (!held.isEmpty()) { drawFluid(graphics, held, x, VESSEL_INSIDE_W, height(held.getAmount()), alpha); }
            return;
        }
        FluidStack input = menu.getBatchInput();
        if (!input.isEmpty()) { drawFluid(graphics, input, x, VESSEL_INSIDE_W, height(output.getAmount()), alpha); }
        drawFluid(graphics, output, x, VESSEL_INSIDE_W, height(output.getAmount()), alpha * menu.getProgress() / ColloidalMixerLogic.BATCH_TICKS);
    }

    private static int height(int amount) { return Math.min(IFabGuiPainter.FLUID_H, amount * PX_PER_BUCKET / ColloidalMixerLogic.BUCKET); }

    @SuppressWarnings("resource") private void drawFluid(GuiGraphics graphics, FluidStack fluid, int x, int w, int h, float alpha) {
        IClientFluidTypeExtensions props = IClientFluidTypeExtensions.of(fluid.getFluid());
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(props.getStillTexture(fluid));
        int color = props.getTintColor(fluid);
        MultiBufferSource.BufferSource buffer = MultiBufferSource.immediate(Tesselator.getInstance().getBuilder());
        FluidRender.drawRepeatedSprite(buffer.getBuffer(RenderTypes.getGuiTranslucent(InventoryMenu.BLOCK_ATLAS)), graphics.pose(), leftPos + x, topPos + TANK_Y + IFabGuiPainter.FLUID_OFFSET + IFabGuiPainter.FLUID_H - h, w, h, sprite.contents().width(), sprite.contents().height(), sprite.getU0(), sprite.getU1(), sprite.getV0(), sprite.getV1(), (color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, alpha);
        buffer.endBatch();
    }

    private void drawArm(GuiGraphics graphics) {
        float angle = menu.isMixing() ? armAngle + ARM_SPEED * partialTick : armAngle;
        int[] frame = ARM_FRAMES[(int)(angle / ARM_STEP) % ARM_FRAMES.length];
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        blit(graphics, frame[3], ARM_Y, frame[0], frame[1], frame[2], ARM_H);
    }

    @Override protected void renderLabels(@Nonnull GuiGraphics graphics, int mouseX, int mouseY) {
        Component status = statusText();
        String text = status.getString();
        if (font.width(text) > STATUS_TEXT_W) { text = font.plainSubstrByWidth(text, STATUS_TEXT_W - font.width(ELLIPSIS)) + ELLIPSIS; }
        graphics.drawString(font, text, STATUS_TEXT_X, STATUS_TEXT_Y, STATUS_COLOR, false);
    }

    private Component statusText() {
        ColloidalMixerStatus status = menu.getStatus();
        String key = LANG + "status." + status.name().toLowerCase(Locale.ROOT);
        return switch (status) {
            case RUNNING -> Component.translatable(key, percent());
            case MISSING_ITEM -> Component.translatable(key, menu.getStatusItem().getHoverName());
            case MISSING_FLUID -> Component.translatable(key, menu.getStatusFluid().isEmpty() ? Component.empty() : menu.getStatusFluid().getDisplayName());
            default -> Component.translatable(key);
        };
    }

    private int percent() { return menu.getProgress() * 100 / ColloidalMixerLogic.BATCH_TICKS; }

    @Override protected void gatherAdditionalTooltips(int mouseX, int mouseY, Consumer<Component> addLine) {
        if (keySpread.covers(mouseX - leftPos, mouseY - topPos)) { keySpread.addTooltip(mouseX - leftPos, mouseY - topPos, addLine); }
        else if (hoversInside(TANK1_X, IFabGuiPainter.FLUID_W, mouseX, mouseY)) { GuiFluidArea.fillTooltip(menu.getTank1().getFluid(), ColloidalMixerLogic.INPUT_TANK, addLine); }
        else if (hoversInside(TANK2_X, IFabGuiPainter.FLUID_W, mouseX, mouseY)) {
            boolean locked = menu.isSecondTankLocked();
            FluidStack held = menu.getTank2().getFluid();
            if (locked) { addLine.accept(Component.translatable(LANG + "locked")); }
            if (!locked || !held.isEmpty()) { GuiFluidArea.fillTooltip(held, ColloidalMixerLogic.INPUT_TANK, addLine); }
        }
        else if (hoversInside(VESSEL_X, VESSEL_INSIDE_W, mouseX, mouseY)) { addVesselTooltip(addLine); }
        else if (isHovering(POWER_X, POWER_Y, POWER_W, POWER_H, mouseX, mouseY)) { addLine.accept(Component.literal(menu.getEnergy().getEnergyStored() + "/" + ColloidalMixerLogic.ENERGY_CAPACITY + " RF")); }
    }

    private boolean hoversInside(int frameX, int w, int mouseX, int mouseY) { return isHovering(frameX + IFabGuiPainter.FLUID_OFFSET, TANK_Y + IFabGuiPainter.FLUID_OFFSET, w, IFabGuiPainter.FLUID_H, mouseX, mouseY); }

    private void addVesselTooltip(Consumer<Component> addLine) {
        FluidStack output = menu.getBatchOutput();
        if (output.isEmpty()) {
            GuiFluidArea.fillTooltip(menu.getVessel().getFluid(), ColloidalMixerLogic.VESSEL, addLine);
            return;
        }
        addLine.accept(output.getDisplayName());
        addLine.accept(Component.translatable(LANG + "batch", percent()));
    }
}
