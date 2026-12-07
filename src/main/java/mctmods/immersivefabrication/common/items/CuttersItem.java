package mctmods.immersivefabrication.common.items;

import com.immersiveconvergence.api.ICLib;
import com.immersiveconvergence.api.block.BlockContext;
import javax.annotation.Nonnull;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;

public class CuttersItem extends CraftingToolItem {
    public static final int DURABILITY = 250;
    private static final int HARVEST_LEVEL = 2;

    public CuttersItem(BlockContext context) {
        super(context, "cutters", DURABILITY);
        setHarvestLevel(ICLib.TOOL_WIRECUTTER, HARVEST_LEVEL);
    }

    @Override public boolean canHarvestBlock(@Nonnull IBlockState state, @Nonnull ItemStack stack) { return state.getBlock().isToolEffective(ICLib.TOOL_WIRECUTTER, state) || super.canHarvestBlock(state, stack); }
}
