package mctmods.immersivefabrication.core.registration;

import mctmods.immersivefabrication.common.multiblocks.metal.ColloidalMixer;
import mctmods.immersivefabrication.common.multiblocks.stone.CokeOven;
import mctmods.immersivefabrication.common.multiblocks.stone.ReverberatoryFurnace;
import mctmods.immersivefabrication.common.multiblocks.stone.TarStill;

import com.immersiveconvergence.api.multiblock.BlockMatcher;
import com.immersiveconvergence.api.multiblock.MultiblockRegistry;
import net.minecraft.init.Blocks;

public final class IFabMultiblocks {
    private IFabMultiblocks() {}

    public static void register() {
        MultiblockRegistry.register(CokeOven.instance);
        MultiblockRegistry.register(TarStill.instance);
        MultiblockRegistry.register(ReverberatoryFurnace.instance);
        MultiblockRegistry.register(ColloidalMixer.instance);
        BlockMatcher.addWildcardBlocks(Blocks.HOPPER, Blocks.CAULDRON);
    }
}
