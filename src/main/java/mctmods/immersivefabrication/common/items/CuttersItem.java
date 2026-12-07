package mctmods.immersivefabrication.common.items;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbility;

import javax.annotation.Nonnull;

public class CuttersItem extends CraftingToolItem {
    public static final int DURABILITY = 250;
    private static final ItemAbility WIRECUTTER_DIG = ItemAbility.get("wirecutter_dig");
    private static final TagKey<Block> WIRECUTTER_HARVESTABLE = TagKey.create(Registries.BLOCK, ResourceLocation.parse("immersiveengineering:mineable/wirecutter"));
    private static final float WIRECUTTER_SPEED = 6.0F;

    public CuttersItem(Properties properties) { super(properties); }

    @Override public boolean canPerformAction(@Nonnull ItemStack stack, @Nonnull ItemAbility ability) { return ability == WIRECUTTER_DIG; }

    @Override public boolean isCorrectToolForDrops(@Nonnull ItemStack stack, @Nonnull BlockState state) { return state.is(WIRECUTTER_HARVESTABLE); }

    @Override public float getDestroySpeed(@Nonnull ItemStack stack, @Nonnull BlockState state) { return isCorrectToolForDrops(stack, state) ? WIRECUTTER_SPEED : super.getDestroySpeed(stack, state); }
}
