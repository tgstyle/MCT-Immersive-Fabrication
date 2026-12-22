package mctmods.immersivefabrication.core.proxy;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.gui.ContainerCokeOven;
import mctmods.immersivefabrication.common.gui.ContainerColloidalMixer;
import mctmods.immersivefabrication.common.gui.ContainerReverberatoryFurnace;
import mctmods.immersivefabrication.common.gui.ContainerTarStill;
import mctmods.immersivefabrication.common.gui.IFabGuiIds;
import mctmods.immersivefabrication.common.tileentities.TileEntityCokeOvenMaster;
import mctmods.immersivefabrication.common.tileentities.TileEntityColloidalMixerMaster;
import mctmods.immersivefabrication.common.tileentities.TileEntityReverberatoryFurnaceMaster;
import mctmods.immersivefabrication.common.tileentities.TileEntityTarStillMaster;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class IFabGuiHandler implements IGuiHandler {

    @Override public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(new BlockPos(x, y, z));
        if (id == IFabGuiIds.COKE_OVEN && tile instanceof TileEntityCokeOvenMaster) { return new ContainerCokeOven(player.inventory, (TileEntityCokeOvenMaster) tile); }
        if (id == IFabGuiIds.TAR_STILL && tile instanceof TileEntityTarStillMaster) { return new ContainerTarStill(player.inventory, (TileEntityTarStillMaster) tile); }
        if (id == IFabGuiIds.REVERBERATORY_FURNACE && tile instanceof TileEntityReverberatoryFurnaceMaster) { return new ContainerReverberatoryFurnace(player.inventory, (TileEntityReverberatoryFurnaceMaster) tile); }
        if (id == IFabGuiIds.COLLOIDAL_MIXER && tile instanceof TileEntityColloidalMixerMaster) { return new ContainerColloidalMixer(player.inventory, (TileEntityColloidalMixerMaster) tile); }
        return null;
    }

    @Override public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) { return ImmersiveFabrication.proxy.guiClient(id, player, world, x, y, z); }
}
