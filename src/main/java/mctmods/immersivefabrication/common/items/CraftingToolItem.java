package mctmods.immersivefabrication.common.items;

import com.immersiveconvergence.api.block.BlockContext;
import com.immersiveconvergence.api.block.ICItemBase;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.capabilities.ICapabilityProvider;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class CraftingToolItem extends ICItemBase {
    private static final String LEGACY_DAMAGE_KEY = "ifabDamage";

    public CraftingToolItem(BlockContext context, String name, int durability) {
        super(context, name, 1, name);
        setHasSubtypes(false);
        setMaxDamage(durability);
        setNoRepair();
    }

    @Override @Nonnull public String getTranslationKey(@Nonnull ItemStack stack) { return getTranslationKey() + "." + itemName; }

    @Override public boolean hasContainerItem(@Nonnull ItemStack stack) { return true; }

    @Override @Nonnull public ItemStack getContainerItem(@Nonnull ItemStack stack) {
        ItemStack worn = stack.copy();
        worn.setCount(1);
        worn.attemptDamageItem(1, itemRand, null);
        return worn;
    }

    @Override @Nullable public ICapabilityProvider initCapabilities(@Nonnull ItemStack stack, @Nullable NBTTagCompound nbt) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag != null && tag.hasKey(LEGACY_DAMAGE_KEY)) {
            stack.setItemDamage(tag.getInteger(LEGACY_DAMAGE_KEY));
            tag.removeTag(LEGACY_DAMAGE_KEY);
            if (tag.isEmpty()) { stack.setTagCompound(null); }
        }
        return super.initCapabilities(stack, nbt);
    }
}
