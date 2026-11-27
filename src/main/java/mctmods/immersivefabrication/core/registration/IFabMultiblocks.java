package mctmods.immersivefabrication.core.registration;

import mctmods.immersivefabrication.common.multiblocks.stone.cokeoven.CokeOvenMultiblock;

import mctmods.immersivefabrication.common.multiblocks.stone.tarstill.TarStillMultiblock;

import com.immersiveconvergence.api.multiblock.MultiblockRegistry;

public final class IFabMultiblocks {
    private IFabMultiblocks() {}

    public static void register() {
        MultiblockRegistry.register(CokeOvenMultiblock.instance);
        MultiblockRegistry.register(TarStillMultiblock.instance);
    }
}
