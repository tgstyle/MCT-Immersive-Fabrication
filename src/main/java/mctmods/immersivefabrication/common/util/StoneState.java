package mctmods.immersivefabrication.common.util;

import com.immersiveconvergence.api.multiblock.blocks.env.IInitialMultiblockContext;
import com.immersiveconvergence.api.multiblock.blocks.logic.IMultiblockState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import java.util.function.Supplier;

public abstract class StoneState implements IMultiblockState {
    private final Supplier<Level> level;
    private final Runnable markDirty;

    protected StoneState(IInitialMultiblockContext<?> ctx) {
        this.level = ctx.levelSupplier();
        this.markDirty = ctx.getMarkDirtyRunnable();
    }

    public Level level() { return level.get(); }

    public void changed() {
        Level world = level.get();
        if (world == null || world.isClientSide) { return; }
        markDirty.run();
    }

    @Override public void writeSyncNBT(CompoundTag nbt) { writeSaveNBT(nbt); }

    @Override public void readSyncNBT(CompoundTag nbt) { readSaveNBT(nbt); }
}
