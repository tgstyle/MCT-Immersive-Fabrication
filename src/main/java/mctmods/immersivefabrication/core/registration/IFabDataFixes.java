package mctmods.immersivefabrication.core.registration;

import mctmods.immersivefabrication.ImmersiveFabrication;

import com.google.common.collect.MapMaker;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.datafix.FixTypes;
import net.minecraft.util.datafix.IFixableData;
import net.minecraft.world.chunk.NibbleArray;
import net.minecraftforge.common.util.ModFixs;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import javax.annotation.Nonnull;
import java.util.Collections;
import java.util.Set;

public final class IFabDataFixes {
    private static final int VERSION = 1;
    private static final int OLD_BARREL_META = 3;
    private static final int BARREL_META = 3;
    private static final String STRUCTURE = ImmersiveFabrication.MODID + ":structure";
    private static final ResourceLocation BARREL = new ResourceLocation("immersiveconvergence", "metal_barrel");
    private static final String BARREL_TILE = "immersiveconvergence:barrelmetal";

    private IFabDataFixes() {}

    public static void register() {
        ModFixs fixes = FMLCommonHandler.instance().getDataFixer().init(ImmersiveFabrication.MODID, VERSION);
        fixes.registerFix(FixTypes.CHUNK, new ChunkFix());
        fixes.registerFix(FixTypes.ITEM_INSTANCE, new ItemFix());
    }

    private static int shiftedMeta(int meta) { return meta > OLD_BARREL_META ? meta - 1 : meta; }

    private static void fixSection(NBTTagCompound section, int baseX, int baseZ, int structure, Block barrel, NBTTagList tiles) {
        byte[] blocks = section.getByteArray("Blocks");
        NibbleArray data = new NibbleArray(section.getByteArray("Data"));
        NibbleArray add = section.hasKey("Add", 7) ? new NibbleArray(section.getByteArray("Add")) : null;
        int baseY = section.getByte("Y") << 4;
        int barrelId = Block.getIdFromBlock(barrel);
        boolean present = barrel != Blocks.AIR;
        for (int index = 0; index < 4096; index++) {
            if (((add == null ? 0 : add.getFromIndex(index)) << 8 | blocks[index] & 255) != structure) { continue; }
            int meta = data.getFromIndex(index);
            if (meta != OLD_BARREL_META) {
                data.setIndex(index, shiftedMeta(meta));
                continue;
            }
            if (add == null && barrelId > 255) { add = newAdd(section); }
            blocks[index] = (byte)(barrelId & 255);
            if (add != null) { add.setIndex(index, barrelId >> 8); }
            data.setIndex(index, present ? BARREL_META : 0);
            if (present) { tiles.appendTag(barrelTile(baseX + (index & 15), baseY + (index >> 8 & 15), baseZ + (index >> 4 & 15))); }
        }
    }

    private static NibbleArray newAdd(NBTTagCompound section) {
        byte[] bytes = new byte[2048];
        section.setByteArray("Add", bytes);
        return new NibbleArray(bytes);
    }

    private static NBTTagCompound barrelTile(int x, int y, int z) {
        NBTTagCompound tile = new NBTTagCompound();
        tile.setString("id", BARREL_TILE);
        tile.setInteger("x", x);
        tile.setInteger("y", y);
        tile.setInteger("z", z);
        tile.setIntArray("sideConfig", new int[]{1, 0});
        return tile;
    }

    private static final class ChunkFix implements IFixableData {
        @Override public int getFixVersion() { return VERSION; }

        @Override @Nonnull public NBTTagCompound fixTagCompound(@Nonnull NBTTagCompound compound) {
            NBTTagCompound level = compound.getCompoundTag("Level");
            int structure = Block.getIdFromBlock(IFabBlocks.structure);
            Block barrel = ForgeRegistries.BLOCKS.getValue(BARREL);
            NBTTagList sections = level.getTagList("Sections", 10);
            NBTTagList tiles = level.getTagList("TileEntities", 10);
            for (int index = 0; index < sections.tagCount(); index++) { fixSection(sections.getCompoundTagAt(index), level.getInteger("xPos") << 4, level.getInteger("zPos") << 4, structure, barrel, tiles); }
            level.setTag("TileEntities", tiles);
            return compound;
        }
    }

    private static final class ItemFix implements IFixableData {
        private final Set<NBTTagCompound> fixed = Collections.newSetFromMap(new MapMaker().weakKeys().makeMap());

        @Override public int getFixVersion() { return VERSION; }

        @Override @Nonnull public NBTTagCompound fixTagCompound(@Nonnull NBTTagCompound compound) {
            if (!STRUCTURE.equals(compound.getString("id")) || !fixed.add(compound)) { return compound; }
            int meta = compound.getShort("Damage");
            if (meta == OLD_BARREL_META) { compound.setString("id", BARREL.toString()); }
            else { compound.setShort("Damage", (short)shiftedMeta(meta)); }
            return compound;
        }
    }
}
