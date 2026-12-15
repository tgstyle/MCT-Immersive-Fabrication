package mctmods.immersivefabrication.common.util;

import com.immersiveconvergence.api.multiblock.blocks.env.IInitialMultiblockContext;
import com.immersiveconvergence.api.multiblock.blocks.logic.IMultiblockState;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;

public abstract class StoneState implements IMultiblockState {
    private final Runnable markDirty;

    protected StoneState(IInitialMultiblockContext<?> ctx) { this.markDirty = ctx.getMarkDirtyRunnable(); }

    public void changed() { markDirty.run(); }

    @Override public void writeSyncNBT(CompoundTag nbt, Provider provider) { writeSaveNBT(nbt, provider); }

    @Override public void readSyncNBT(CompoundTag nbt, Provider provider) { readSaveNBT(nbt, provider); }
}
