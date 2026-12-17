package mctmods.immersivefabrication.core.util;

import com.immersiveconvergence.api.block.BlockContext;
import com.immersiveconvergence.api.gui.ICGuiUtils;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.core.registration.IFabCreativeTab;

import net.minecraft.block.Block;
import net.minecraft.item.Item;

import java.util.ArrayList;
import java.util.List;

public final class IFabContext {
    public static final List<Block> BLOCKS = new ArrayList<>();
    public static final List<Item> ITEMS = new ArrayList<>();
    public static final BlockContext CONTEXT = new BlockContext(ImmersiveFabrication.MODID, new IFabCreativeTab(), BLOCKS, ITEMS, ImmersiveFabrication.LOGGER, ICGuiUtils.opener(() -> ImmersiveFabrication.instance));

    private IFabContext() {}
}
