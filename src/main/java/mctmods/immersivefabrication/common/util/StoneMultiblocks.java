package mctmods.immersivefabrication.common.util;

import mctmods.immersivefabrication.common.multiblocks.metal.ColloidalMixer;
import mctmods.immersivefabrication.common.multiblocks.stone.CokeOven;
import mctmods.immersivefabrication.common.multiblocks.stone.ReverberatoryFurnace;
import mctmods.immersivefabrication.common.multiblocks.stone.TarStill;

import com.immersiveconvergence.api.multiblock.MultiblockHandler;
import com.immersiveconvergence.api.multiblock.MultiblockRegistry;
import java.util.function.BiPredicate;
import javax.annotation.Nonnull;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.items.ItemStackHandler;

public final class StoneMultiblocks {
    private StoneMultiblocks() {}

    public static boolean form(Level level, BlockPos pos, Direction side, Player player, ItemStack held) { return MultiblockRegistry.formFirstMatching(level, pos, side, player, held, id -> forms(MultiblockHandler.getByUniqueName(id))); }

    public static boolean isTrigger(Level level, BlockPos pos, Direction side) {
        for (MultiblockHandler.IMultiblock multiblock : MultiblockHandler.getMultiblocks()) {
            if (forms(multiblock) && multiblock.isBlockTrigger(level.getBlockState(pos), side, level)) { return true; }
        }
        return false;
    }

    private static boolean forms(MultiblockHandler.IMultiblock multiblock) { return multiblock instanceof CokeOven || multiblock instanceof TarStill || multiblock instanceof ReverberatoryFurnace || multiblock instanceof ColloidalMixer; }

    public static float yRotation(Direction facing) {
        return switch (facing) {
            case SOUTH -> 180.0F;
            case WEST -> 90.0F;
            case EAST -> -90.0F;
            default -> 0.0F;
        };
    }

    public static int burnTime(ItemStack stack) { return stack.isEmpty() ? 0 : Math.max(ForgeHooks.getBurnTime(stack, null), 0); }

    public static boolean isFuel(ItemStack stack) { return burnTime(stack) > 0; }

    public static void writeInventory(CompoundTag nbt, NonNullList<ItemStack> slots) { nbt.put("inventory", ContainerHelper.saveAllItems(new CompoundTag(), slots).getList("Items", Tag.TAG_COMPOUND)); }

    public static void readInventory(CompoundTag nbt, NonNullList<ItemStack> slots) {
        CompoundTag tag = new CompoundTag();
        tag.put("Items", nbt.getList("inventory", Tag.TAG_COMPOUND));
        slots.clear();
        ContainerHelper.loadAllItems(tag, slots);
    }

    public static class Slots extends ItemStackHandler {
        private final Runnable changed;
        private final BiPredicate<Integer, ItemStack> valid;

        public Slots(NonNullList<ItemStack> stacks, Runnable changed, BiPredicate<Integer, ItemStack> valid) {
            super(stacks);
            this.changed = changed;
            this.valid = valid;
        }

        @Override public boolean isItemValid(int slot, @Nonnull ItemStack stack) { return valid.test(slot, stack); }

        @Override protected void onContentsChanged(int slot) { changed.run(); }
    }
}
