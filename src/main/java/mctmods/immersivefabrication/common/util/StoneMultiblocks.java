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
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemStackHandler;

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

    public static int burnTime(ItemStack stack) { return stack.getBurnTime(null); }

    public static boolean isFuel(ItemStack stack) { return !stack.isEmpty() && burnTime(stack) > 0; }

    public static void writeInventory(CompoundTag nbt, NonNullList<ItemStack> slots, Provider provider) {
        ListTag list = new ListTag();
        for (int i = 0; i < slots.size(); i++) {
            ItemStack stack = slots.get(i);
            if (stack.isEmpty()) { continue; }
            CompoundTag itemTag = new CompoundTag();
            itemTag.putByte("Slot", (byte) i);
            list.add(stack.save(provider, itemTag));
        }
        nbt.put("inventory", list);
    }

    public static void readInventory(CompoundTag nbt, NonNullList<ItemStack> slots, Provider provider) {
        ListTag list = nbt.getList("inventory", Tag.TAG_COMPOUND);
        slots.clear();
        for (int i = 0; i < list.size(); i++) {
            CompoundTag itemTag = list.getCompound(i);
            int slot = itemTag.getByte("Slot") & 255;
            if (slot < slots.size()) { slots.set(slot, ItemStack.parseOptional(provider, itemTag)); }
        }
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
