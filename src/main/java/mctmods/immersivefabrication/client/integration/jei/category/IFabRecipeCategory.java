package mctmods.immersivefabrication.client.integration.jei.category;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.client.util.IFabGuiPainter;

import com.immersiveconvergence.api.integration.jei.BaseRecipeCategory;
import com.immersiveconvergence.api.integration.jei.JeiFluidSlots;
import com.immersiveconvergence.api.integration.jei.JeiTimeText;
import com.immersiveconvergence.api.multiblock.blocks.MultiblockRegistration;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;
import java.util.List;
import javax.annotation.Nonnull;

public abstract class IFabRecipeCategory<T> extends BaseRecipeCategory<T> {
    public static final int BACKGROUND_W = 176;
    public static final int BACKGROUND_H = 74;
    public static final int TANK_Y = 16;
    private static final int TIME_COLOR = 0xFFFFFF;
    private static final int FLAME_U = 179;
    private static final int FLAME_V = 1;
    private static final int FLAME_W = 9;
    private static final int FLAME_H = 12;
    private static final int FLAME_TICKS = 100;
    private static final int ARROW_U = 196;
    private static final int ARROW_W = 21;
    private static final int ARROW_H = 16;
    protected final ResourceLocation texture;
    private final IDrawableStatic tankOverlay;

    protected IFabRecipeCategory(IGuiHelper helper, RecipeType<T> type, String localKey, String textureName, MultiblockRegistration<?> registration) {
        super(helper, type, localKey);
        texture = texture(textureName);
        setRecipeBackground(helper.createDrawable(texture, 0, 0, BACKGROUND_W, BACKGROUND_H));
        setIcon(registration.iconStack());
        tankOverlay = helper.createDrawable(texture, IFabGuiPainter.GAUGE_U, IFabGuiPainter.TANK_V, IFabGuiPainter.GAUGE_W, IFabGuiPainter.GAUGE_H);
    }

    protected static ResourceLocation texture(String name) { return ResourceLocation.fromNamespaceAndPath(ImmersiveFabrication.MODID, "textures/gui/" + name + ".png"); }

    protected IDrawableAnimated animated(int u, int v, int w, int h, int ticks, IDrawableAnimated.StartDirection direction, boolean inverted) { return guiHelper.createAnimatedDrawable(guiHelper.createDrawable(texture, u, v, w, h), ticks, direction, inverted); }

    protected IDrawableAnimated flame() { return animated(FLAME_U, FLAME_V, FLAME_W, FLAME_H, FLAME_TICKS, IDrawableAnimated.StartDirection.TOP, true); }

    protected IDrawableAnimated arrow(int ticks) { return animated(ARROW_U, 0, ARROW_W, ARROW_H, ticks, IDrawableAnimated.StartDirection.LEFT, false); }

    protected void tank(IRecipeLayoutBuilder builder, RecipeIngredientRole role, int frameX, FluidStack fluid) {
        JeiFluidSlots.fluidSlot(builder, role, frameX + IFabGuiPainter.FLUID_OFFSET, TANK_Y + IFabGuiPainter.FLUID_OFFSET, List.of(fluid), fluid.getAmount(), fluid.getAmount(), IFabGuiPainter.FLUID_W, IFabGuiPainter.FLUID_H).setOverlay(tankOverlay, -IFabGuiPainter.FLUID_OFFSET, -IFabGuiPainter.FLUID_OFFSET);
    }

    protected void timeText(GuiGraphics graphics, int ticks, int x, int y) { graphics.drawString(font, JeiTimeText.text(ticks), x, y, TIME_COLOR, true); }

    protected abstract void drawContent(T recipe, GuiGraphics graphics);

    @Override public void draw(@Nonnull T recipe, @Nonnull IRecipeSlotsView recipeSlotsView, @Nonnull GuiGraphics graphics, double mouseX, double mouseY) {
        IDrawable background = getRecipeBackground();
        background.draw(graphics, 0, 0);
        drawContent(recipe, graphics);
    }
}
