package mctmods.immersivefabrication.core.proxy;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.client.gui.GuiCokeOven;
import mctmods.immersivefabrication.client.gui.GuiReverberatoryFurnace;
import mctmods.immersivefabrication.client.gui.GuiTarStill;
import mctmods.immersivefabrication.client.integration.jei.IFabMultiblockIngredients;
import mctmods.immersivefabrication.client.manual.IFabManual;
import mctmods.immersivefabrication.client.renderer.CokeOvenRenderer;
import mctmods.immersivefabrication.client.renderer.IndustrialPumpRenderer;
import mctmods.immersivefabrication.client.renderer.ReverberatoryFurnaceRenderer;
import mctmods.immersivefabrication.client.renderer.TarStillRenderer;
import mctmods.immersivefabrication.common.blocks.metal.structure.logic.TileEntityIndustrialPump;
import mctmods.immersivefabrication.common.gui.IFabGuiIds;
import mctmods.immersivefabrication.common.multiblocks.stone.CokeOvenMultiblock;
import mctmods.immersivefabrication.common.multiblocks.stone.ReverberatoryFurnaceMultiblock;
import mctmods.immersivefabrication.common.multiblocks.stone.TarStillMultiblock;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.TileEntityCokeOvenMaster;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.TileEntityReverberatoryFurnaceMaster;
import mctmods.immersivefabrication.common.multiblocks.stone.logic.TileEntityTarStillMaster;

import com.immersiveconvergence.api.client.split.SplitModelHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Loader;

@SuppressWarnings("unused")
public class ClientProxy extends CommonProxy {

    @Override public void preInit() {
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityIndustrialPump.class, new IndustrialPumpRenderer());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCokeOvenMaster.class, new CokeOvenRenderer());
        SplitModelHandler.register(ImmersiveFabrication.MODID, "stone_multiblock_coke_oven", () -> CokeOvenMultiblock.instance);
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTarStillMaster.class, new TarStillRenderer());
        SplitModelHandler.register(ImmersiveFabrication.MODID, "stone_multiblock_tar_still", () -> TarStillMultiblock.instance);
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityReverberatoryFurnaceMaster.class, new ReverberatoryFurnaceRenderer());
        SplitModelHandler.register(ImmersiveFabrication.MODID, "stone_multiblock_reverberatory_furnace", () -> ReverberatoryFurnaceMultiblock.instance);
    }

    @Override public void init() { if (Loader.isModLoaded("jei")) { IFabMultiblockIngredients.init(); } }

    @Override public void postInit() {
        super.postInit();
        IFabManual.register();
    }

    @Override public Object guiClient(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(new BlockPos(x, y, z));
        if (id == IFabGuiIds.COKE_OVEN && tile instanceof TileEntityCokeOvenMaster) { return new GuiCokeOven(player.inventory, (TileEntityCokeOvenMaster) tile); }
        if (id == IFabGuiIds.TAR_STILL && tile instanceof TileEntityTarStillMaster) { return new GuiTarStill(player.inventory, (TileEntityTarStillMaster) tile); }
        if (id == IFabGuiIds.REVERBERATORY_FURNACE && tile instanceof TileEntityReverberatoryFurnaceMaster) { return new GuiReverberatoryFurnace(player.inventory, (TileEntityReverberatoryFurnaceMaster) tile); }
        return null;
    }
}
