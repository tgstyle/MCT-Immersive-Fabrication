package mctmods.immersivefabrication.common.multiblocks.stone;

import com.immersiveconvergence.api.multiblock.MultiblockHandler;
import com.immersiveconvergence.api.multiblock.MultiblockRegistry;
import com.immersiveconvergence.api.multiblock.util.CapabilityReference;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraftforge.items.ItemStackHandler;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import javax.annotation.Nonnull;

public final class StoneMultiblocks {
    private StoneMultiblocks() {}

    public static boolean form(Level level, BlockPos pos, Direction side, Player player, ItemStack held) { return MultiblockRegistry.formFirstMatching(level, pos, side, player, held, id -> MultiblockHandler.getByUniqueName(id) instanceof StoneMultiblock); }

    public static boolean isTrigger(Level level, BlockPos pos, Direction side) {
        for (MultiblockHandler.IMultiblock multiblock : MultiblockHandler.getMultiblocks()) {
            if (multiblock instanceof StoneMultiblock && multiblock.isBlockTrigger(level.getBlockState(pos), side, level)) { return true; }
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

    public static void pushFluid(CapabilityReference<IFluidHandler> target, IFluidTank tank) {
        if (tank.getFluidAmount() <= 0) { return; }
        IFluidHandler handler = target.getNullable();
        if (handler == null) { return; }
        FluidStack offer = tank.drain(tank.getFluidAmount(), FluidAction.SIMULATE);
        if (offer.isEmpty()) { return; }
        int accepted = handler.fill(offer, FluidAction.SIMULATE);
        if (accepted <= 0) { return; }
        FluidStack taken = tank.drain(accepted, FluidAction.EXECUTE);
        if (!taken.isEmpty()) { handler.fill(taken, FluidAction.EXECUTE); }
    }

    public static int burnTime(ItemStack stack) { return stack.isEmpty() ? 0 : Math.max(ForgeHooks.getBurnTime(stack, null), 0); }

    public static boolean isFuel(ItemStack stack) { return burnTime(stack) > 0; }

    public static void consumeOne(NonNullList<ItemStack> slots, int slot) {
        ItemStack stack = slots.get(slot);
        ItemStack container = stack.hasCraftingRemainingItem() ? stack.getCraftingRemainingItem() : ItemStack.EMPTY;
        stack.shrink(1);
        if (stack.isEmpty()) { slots.set(slot, container); }
    }

    public static void dropAll(NonNullList<ItemStack> slots, Consumer<ItemStack> drop) {
        for (ItemStack stack : slots) { if (!stack.isEmpty()) { drop.accept(stack.copy()); } }
        slots.clear();
    }

    public static ListTag writeInventory(NonNullList<ItemStack> slots) { return ContainerHelper.saveAllItems(new CompoundTag(), slots).getList("Items", Tag.TAG_COMPOUND); }

    public static void readInventory(ListTag list, NonNullList<ItemStack> slots) {
        CompoundTag tag = new CompoundTag();
        tag.put("Items", list);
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
