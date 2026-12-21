package mctmods.immersivefabrication.client.models;

import com.google.common.collect.ImmutableMap;
import com.immersiveconvergence.api.block.ICItemBase;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.core.registration.IFabItems;

import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.color.ItemColors;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.ModelLoader;

import java.util.Map;

final class IFabMetalTint {

    private static final int OPAQUE = 0xFF000000;
    private static final int UNTINTED = -1;
    private static final String TREATED = "treated";
    private static final String ACSR = "acsr";
    private static final String INSULATED = "_insulated";
    private static final Map<String, Integer> TINTS = ImmutableMap.<String, Integer>builder()
        .put("aluminum", 0xE3EAFF).put("constantan", 0xFF9A76).put("copper", 0xFF8055).put("gold", 0xFFBF28).put("graphite", 0x979797)
        .put("iron", IFabModels.IRON_TINT).put("lead", 0xC8D1FF).put("nickel", 0xFFFEED).put("silver", 0xFFFFFF).put("steel", 0x525255)
        .put("uranium", 0xD6EB97).put("coke", 0x948D82).put("sulfur", 0xFFFF68).put("niter", 0xFFF4F3).build();
    private static final Map<String, Integer> INGOT_TINTS = ImmutableMap.of("graphite", 0x616161, "uranium", 0xBCCE85);
    private static final Map<String, int[]> WIRE_TINTS = ImmutableMap.of(
        "copper", new int[] {0xFF8055}, "aluminum", new int[] {0xE3EAFF}, ACSR, new int[] {0xE3EAFF, 0x525255},
        "copper_insulated", new int[] {0xD4C7A8, 0xFF8055}, "aluminum_insulated", new int[] {0x836E60, 0xE3EAFF});

    private IFabMetalTint() {}

    private static ICItemBase[] forms() { return new ICItemBase[] {IFabItems.ingot, IFabItems.nugget, IFabItems.dust, IFabItems.plate, IFabItems.gear, IFabItems.rod, IFabItems.wire}; }

    static void registerModels() {
        for (ICItemBase item : forms()) {
            String[] names = item.getSubNames();
            for (int meta = 0; meta < names.length; meta++) {
                ResourceLocation loc = new ResourceLocation(ImmersiveFabrication.MODID, modelOf(item, names[meta]));
                ModelBakery.registerItemVariants(item, loc);
                ModelLoader.setCustomModelResourceLocation(item, meta, new ModelResourceLocation(loc, "inventory"));
            }
        }
    }

    static void registerColors(ItemColors colors) { colors.registerItemColorHandler(IFabMetalTint::color, forms()); }

    private static String modelOf(ICItemBase item, String name) {
        if (item == IFabItems.rod && name.equals(TREATED)) { return "rod/treated"; }
        if (item != IFabItems.wire) { return "tinted/" + item.itemName + "s"; }
        return "tinted/" + (name.endsWith(INSULATED) ? "wires_ends" : name.equals(ACSR) ? "wires_core" : "wires");
    }

    private static int color(ItemStack stack, int layer) {
        Item item = stack.getItem();
        String[] names = ((ICItemBase)item).getSubNames();
        int meta = stack.getItemDamage();
        if (meta >= names.length) { return UNTINTED; }
        String name = names[meta];
        if (item == IFabItems.wire) {
            int[] layers = WIRE_TINTS.get(name);
            return layers == null || layer >= layers.length ? UNTINTED : OPAQUE | layers[layer];
        }
        if (layer != 0) { return UNTINTED; }
        Integer tint = item == IFabItems.ingot && INGOT_TINTS.containsKey(name) ? INGOT_TINTS.get(name) : TINTS.get(name);
        return tint == null ? UNTINTED : OPAQUE | tint;
    }
}
