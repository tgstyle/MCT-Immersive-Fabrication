package mctmods.immersivefabrication.common.util;

import com.immersiveconvergence.api.util.ICUtils;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import java.util.function.Predicate;

public final class ToggleUse {
    private ToggleUse() {}

    public static <T> boolean use(World world, BlockPos pos, ItemStack held, Class<T> type, Predicate<T> toggle) {
        if (!ICUtils.isToggleTool(held)) { return false; }
        if (world.isRemote) { return true; }
        TileEntity tile = world.getTileEntity(pos);
        return type.isInstance(tile) && toggle.test(type.cast(tile));
    }
}
