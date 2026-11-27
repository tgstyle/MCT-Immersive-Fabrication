package mctmods.immersivefabrication.common.multiblocks.stone;

import mctmods.immersivefabrication.common.multiblocks.stone.cokeoven.CokeOvenMultiblock;
import mctmods.immersivefabrication.common.multiblocks.stone.tarstill.TarStillMultiblock;

import com.immersiveconvergence.api.multiblock.MultiblockHandler;
import com.immersiveconvergence.api.multiblock.MultiblockRegistry;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import javax.annotation.Nonnull;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.IFluidTank;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.items.ItemStackHandler;

public final class StoneMultiblocks {
    private StoneMultiblocks() {}

    public static boolean form(Level level, BlockPos pos, Direction side, Player player, ItemStack held) { return MultiblockRegistry.formFirstMatching(level, pos, side, player, held, id -> MultiblockHandler.getByUniqueName(id) instanceof StoneMultiblock); }

    public static boolean isTrigger(Level level, BlockPos pos, Direction side) {
        for (StoneMultiblock multiblock : List.of(CokeOvenMultiblock.INSTANCE, TarStillMultiblock.INSTANCE)) {
            if (multiblock.isBlockTrigger(level.getBlockState(pos), side, level)) { return true; }
        }
        return false;
    }

    public static float yRotation(Direction facing) {
        return switch (facing) {
            case SOUTH -> 180.0F;
            case WEST -> 90.0F;
            case EAST -> -90.0F;
            default -> 0.0F;
        };
    }

    public static void pushFluid(Level level, BlockPos port, Direction side, IFluidTank tank) {
        if (tank.getFluidAmount() <= 0) { return; }
        IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, port.relative(side), side.getOpposite());
        if (handler == null) { return; }
        FluidStack offer = tank.drain(tank.getFluidAmount(), FluidAction.SIMULATE);
        if (offer.isEmpty()) { return; }
        int accepted = handler.fill(offer, FluidAction.SIMULATE);
        if (accepted <= 0) { return; }
        FluidStack taken = tank.drain(accepted, FluidAction.EXECUTE);
        if (!taken.isEmpty()) { handler.fill(taken, FluidAction.EXECUTE); }
    }

    public static int burnTime(ItemStack stack) { return stack.getBurnTime(null); }

    public static boolean isFuel(ItemStack stack) { return !stack.isEmpty() && burnTime(stack) > 0; }

    public static void consumeOne(NonNullList<ItemStack> slots, int slot) {
        ItemStack stack = slots.get(slot);
        ItemStack container = stack.hasCraftingRemainingItem() ? stack.getCraftingRemainingItem() : ItemStack.EMPTY;
        stack.shrink(1);
        if (stack.isEmpty()) { slots.set(slot, container); }
    }

    public static void dropAll(NonNullList<ItemStack> slots, Consumer<ItemStack> drop) {
        for (ItemStack stack : slots) {
            if (!stack.isEmpty()) { drop.accept(stack.copy()); }
        }
        slots.clear();
    }

    public static ListTag writeInventory(NonNullList<ItemStack> slots, Provider provider) {
        ListTag list = new ListTag();
        for (int i = 0; i < slots.size(); i++) {
            ItemStack stack = slots.get(i);
            if (stack.isEmpty()) { continue; }
            CompoundTag itemTag = new CompoundTag();
            itemTag.putByte("Slot", (byte) i);
            list.add(stack.save(provider, itemTag));
        }
        return list;
    }

    public static void readInventory(ListTag list, NonNullList<ItemStack> slots, Provider provider) {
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
