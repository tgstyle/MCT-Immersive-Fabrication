package mctmods.immersivefabrication.client.models;

import mctmods.immersivefabrication.core.registration.IFabItems;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class IFabMetalTint {
    private static final int OPAQUE = 0xFF000000;
    private static final int UNTINTED = -1;
    private static final String RAW = "raw_";
    private static final String WIRE = "wire";
    private static final Set<String> FORMS = Set.of("ingot", "nugget", "dust", "plate", "gear", "rod");
    private static final Map<String, Integer> TINTS = Map.ofEntries(Map.entry("aluminum", 0xE3EAFF), Map.entry("constantan", 0xFF9A76), Map.entry("copper", 0xFF8055), Map.entry("gold", 0xFFBF28), Map.entry("graphite", 0x979797), Map.entry("iron", FluidPipeTint.IRON_TINT), Map.entry("lead", 0xC8D1FF), Map.entry("nickel", 0xFFFEED), Map.entry("silver", 0xFFFFFF), Map.entry("steel", 0x525255), Map.entry("uranium", 0xD6EB97), Map.entry("coke", 0x948D82), Map.entry("sulfur", 0xFFFF68), Map.entry("niter", 0xFFF4F3));
    private static final Map<String, Integer> INGOT_TINTS = Map.of("graphite", 0x616161, "uranium", 0xBCCE85);
    private static final Map<String, Integer> RAW_TINTS = Map.of("aluminum", 0xB1766B, "lead", 0x9CA9BA, "nickel", 0xF9FFBE, "silver", 0xE8EDF0, "uranium", 0xD2CA88);
    private static final Map<String, int[]> WIRE_TINTS = Map.of("copper", new int[]{0xFF8055}, "aluminum", new int[]{0xE3EAFF}, "steel", new int[]{0x525255}, "copper_insulated", new int[]{0xD4C7A8, 0xFF8055}, "aluminum_insulated", new int[]{0x836E60, 0xE3EAFF});

    private IFabMetalTint() {}

    public static void register(RegisterColorHandlersEvent.Item event) {
        Map<Item, int[]> layers = new HashMap<>();
        for (DeferredHolder<Item, ? extends Item> holder : IFabItems.REGISTER.getEntries()) {
            int[] tints = tints(holder.getId().getPath());
            if (tints != null) { layers.put(holder.get(), tints); }
        }
        event.register((stack, index) -> {
            int[] tints = layers.get(stack.getItem());
            return tints == null || index >= tints.length ? UNTINTED : OPAQUE | tints[index];
        }, layers.keySet().toArray(Item[]::new));
    }

    @Nullable private static int[] tints(String id) {
        if (id.startsWith(RAW)) {
            String metal = id.substring(RAW.length());
            Integer tint = RAW_TINTS.get(metal);
            return tint != null ? new int[]{tint} : single(TINTS.get(metal));
        }
        int split = id.lastIndexOf('_');
        if (split < 0) { return null; }
        String metal = id.substring(0, split);
        String form = id.substring(split + 1);
        if (form.equals(WIRE)) { return WIRE_TINTS.get(metal); }
        if (!FORMS.contains(form)) { return null; }
        return single(form.equals("ingot") && INGOT_TINTS.containsKey(metal) ? INGOT_TINTS.get(metal) : TINTS.get(metal));
    }

    @Nullable private static int[] single(@Nullable Integer tint) { return tint == null ? null : new int[]{tint}; }
}
