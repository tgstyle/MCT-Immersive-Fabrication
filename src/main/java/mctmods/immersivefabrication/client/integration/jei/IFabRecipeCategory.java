package mctmods.immersivefabrication.client.integration.jei;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.client.util.IFabGuiPainter;

import com.immersiveconvergence.client.integration.jei.ICFluidTooltipCallback;
import com.immersiveconvergence.client.integration.jei.ICRecipeCategory;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IGuiFluidStackGroup;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;

import java.util.List;

public abstract class IFabRecipeCategory<T, W extends IRecipeWrapper> extends ICRecipeCategory<T, W> {
    public static final String PREFIX = "ifab";
    protected static final int BACKGROUND_W = 176;
    protected static final int BACKGROUND_H = 74;
    protected static final int TANK_Y = 16;

    protected IFabRecipeCategory(String uniqueName, String localKey, IDrawable background, Class<T> recipeClass, ItemStack... catalysts) { super(PREFIX, ImmersiveFabrication.NAME, uniqueName, localKey, background, recipeClass, catalysts); }

    protected static ResourceLocation texture(String name) { return new ResourceLocation(ImmersiveFabrication.MODID, "textures/gui/" + name + ".png"); }

    protected static IDrawable background(IGuiHelper helper, ResourceLocation texture) { return helper.createDrawable(texture, 0, 0, BACKGROUND_W, BACKGROUND_H); }

    protected static IDrawable tankOverlay(IGuiHelper helper, ResourceLocation texture) { return helper.drawableBuilder(texture, IFabGuiPainter.GAUGE_U, IFabGuiPainter.TANK_V, IFabGuiPainter.GAUGE_W, IFabGuiPainter.GAUGE_H).addPadding(-IFabGuiPainter.FLUID_OFFSET, IFabGuiPainter.FLUID_OFFSET, -IFabGuiPainter.FLUID_OFFSET, IFabGuiPainter.FLUID_OFFSET).build(); }

    protected static void tank(IGuiFluidStackGroup fluids, int index, boolean input, int frameX, List<FluidStack> stacks, IDrawable overlay) {
        fluids.init(index, input, frameX + IFabGuiPainter.FLUID_OFFSET, TANK_Y + IFabGuiPainter.FLUID_OFFSET, IFabGuiPainter.FLUID_W, IFabGuiPainter.FLUID_H, stacks.get(0).amount, false, overlay);
        fluids.set(index, stacks);
    }

    protected static void fluidTooltips(IGuiFluidStackGroup fluids) { fluids.addTooltipCallback(new ICFluidTooltipCallback()); }
}
