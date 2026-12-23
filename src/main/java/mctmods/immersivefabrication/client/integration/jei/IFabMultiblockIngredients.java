package mctmods.immersivefabrication.client.integration.jei;

import mctmods.immersivefabrication.client.integration.jei.cokeoven.CokeOvenCategory;
import mctmods.immersivefabrication.client.integration.jei.colloidalmixer.ColloidalMixerCategory;
import mctmods.immersivefabrication.client.integration.jei.reverberatory.ReverberatoryCategory;
import mctmods.immersivefabrication.client.integration.jei.tarstill.TarStillCategory;
import mctmods.immersivefabrication.common.multiblocks.metal.types.MetalMultiblockType;
import mctmods.immersivefabrication.common.multiblocks.stone.types.StoneMultiblockType;
import mctmods.immersivefabrication.core.registration.IFabBlocks;

import com.immersiveconvergence.api.jei.MultiblockIngredient;
import net.minecraft.item.ItemStack;

public final class IFabMultiblockIngredients {
    public static MultiblockIngredient COKE_OVEN;
    public static MultiblockIngredient TAR_STILL;
    public static MultiblockIngredient REVERBERATORY_FURNACE;
    public static MultiblockIngredient COLLOIDAL_MIXER;

    private IFabMultiblockIngredients() {}

    public static void init() {
        COKE_OVEN = stone(StoneMultiblockType.COKE_OVEN, CokeOvenCategory.UID);
        TAR_STILL = stone(StoneMultiblockType.TAR_STILL, TarStillCategory.UID);
        REVERBERATORY_FURNACE = stone(StoneMultiblockType.REVERBERATORY_FURNACE, ReverberatoryCategory.UID);
        COLLOIDAL_MIXER = new MultiblockIngredient(new ItemStack(IFabBlocks.metalMultiblock, 1, MetalMultiblockType.COLLOIDAL_MIXER.getMeta()), ColloidalMixerCategory.UID);
    }

    private static MultiblockIngredient stone(StoneMultiblockType type, String uid) { return new MultiblockIngredient(new ItemStack(IFabBlocks.stoneMultiblock, 1, type.getMeta()), uid); }
}
