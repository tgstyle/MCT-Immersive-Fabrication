package mctmods.immersivefabrication.core.registration;

import mctmods.immersivefabrication.common.multiblocks.stone.CokeOvenMultiblock;

import mctmods.immersivefabrication.common.multiblocks.stone.ReverberatoryFurnaceMultiblock;
import mctmods.immersivefabrication.common.multiblocks.stone.TarStillMultiblock;

import com.immersiveconvergence.api.multiblock.BlockMatcher;
import com.immersiveconvergence.api.multiblock.MultiblockRegistry;
import net.minecraft.init.Blocks;

public final class IFabMultiblocks {
    private IFabMultiblocks() {}

    public static void register() {
        MultiblockRegistry.register(CokeOvenMultiblock.instance);
        MultiblockRegistry.register(TarStillMultiblock.instance);
        MultiblockRegistry.register(ReverberatoryFurnaceMultiblock.instance);
        BlockMatcher.addWildcardBlocks(Blocks.HOPPER, Blocks.CAULDRON);
    }
}
