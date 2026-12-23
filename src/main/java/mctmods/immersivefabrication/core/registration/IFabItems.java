package mctmods.immersivefabrication.core.registration;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.items.CuttersItem;
import mctmods.immersivefabrication.common.items.FlaxSeedItem;
import mctmods.immersivefabrication.common.items.HammerItem;
import mctmods.immersivefabrication.common.items.ScrewdriverItem;
import mctmods.immersivefabrication.common.util.IFabItemNames;
import mctmods.immersivefabrication.core.config.IFabCommonConfig;

import com.immersiveconvergence.api.block.ModBlockItem;
import com.immersiveconvergence.api.wires.ICWireType;
import com.immersiveconvergence.api.wires.fittings.ICWireCoilItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;

public class IFabItems {
    public static final DeferredRegister.Items REGISTER = DeferredRegister.createItems(ImmersiveFabrication.MODID);
    public static final Map<String, DeferredItem<Item>> COILS = new LinkedHashMap<>();
    public static final DeferredItem<Item> HAMMER;
    public static final DeferredItem<Item> CUTTERS;
    public static final DeferredItem<Item> SCREWDRIVER;
    public static final DeferredItem<Item> SEED_FLAX;

    static {
        addAll(IFabItemNames.INGOTS, "_ingot");
        addAll(IFabItemNames.NUGGETS, "_nugget");
        addAll(IFabItemNames.DUSTS, "_dust");
        addAll(IFabItemNames.PLATES, "_plate");
        addAll(IFabItemNames.GEARS, "_gear");
        addAll(IFabItemNames.RODS, "_rod");
        addAll(IFabItemNames.WIRES, "_wire");
        addAll(IFabItemNames.RAW_ORES, "");
        addAll(IFabItemNames.MATERIALS, "");
        HAMMER = REGISTER.register("hammer", () -> new HammerItem(new Item.Properties().durability(HammerItem.DURABILITY)));
        CUTTERS = REGISTER.register("cutters", () -> new CuttersItem(new Item.Properties().durability(CuttersItem.DURABILITY)));
        SCREWDRIVER = REGISTER.register("screwdriver", () -> new ScrewdriverItem(new Item.Properties().stacksTo(1)));
        SEED_FLAX = REGISTER.register("seed_flax", () -> new FlaxSeedItem(IFabBlocks.FLAX.get()));
    }

    private IFabItems() {}

    private static void addAll(String[] names, String suffix) {
        for (String name : names) { REGISTER.registerSimpleItem(name + suffix); }
    }

    public static DeferredItem<Item> coil(String type) { return COILS.get(type); }

    private static String spoolId(String wire) { return "spool_" + (wire.equals("steel_cable") ? "structural" : wire); }

    public static void register(IEventBus bus) {
        if (IFabCommonConfig.wires()) {
            for (ICWireType type : IFabWireTypes.TYPES) { COILS.put(type.getUniqueName(), REGISTER.register(spoolId(type.getUniqueName()), () -> new ICWireCoilItem(type))); }
            IFabBlocks.WIRES.forEach((id, block) -> REGISTER.register(id, () -> new ModBlockItem(block.get())));
        }
        REGISTER.register(bus);
    }
}
