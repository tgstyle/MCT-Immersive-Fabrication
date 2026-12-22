package mctmods.immersivefabrication.data.generators;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.util.IFabItemNames;
import mctmods.immersivefabrication.core.registration.IFabBlocks;
import mctmods.immersivefabrication.core.registration.IFabFluids;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.client.model.generators.ItemModelBuilder;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder;
import net.minecraftforge.common.data.ExistingFileHelper;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public class ItemModel extends ItemModelProvider {
    private static final Set<String> OBJ_ITEMS = Set.of("anchor", "industrial_pump", "insulator_lv", "insulator_mv", "insulator_hv", "terminal_lv", "terminal_mv", "terminal_hv", "transformer", "transformer_hv");
    private static final Map<String, String> BLOCK_PARENTS = Map.of("aluminum_fence", "aluminum_fence_inventory", "steel_fence", "steel_fence_inventory", "treated_wood_fence", "treated_wood_fence_inventory");
    private static final Map<String, String> WIRE_OVERLAYS = Map.of("aluminum_insulated", "wires_ends", "copper_insulated", "wires_ends");
    private static final String[] SPOOLS = {"acsr", "aluminum", "aluminum_insulated", "copper", "copper_insulated", "rope", "structural"};
    private static final String[] ASSEMBLIES = {"iron", "steel"};
    private static final String[] HANDHELD = {"cutters", "hammer", "screwdriver"};
    private static final String[] FLAT = {"flax_fiber", "linen", "coal_coke", "slag", "treated_rod", "seed_flax"};

    public ItemModel(PackOutput output, ExistingFileHelper helper) { super(output, ImmersiveFabrication.MODID, helper); }

    private ResourceLocation tex(String path) { return modLoc("item/" + path); }

    private ItemModelBuilder generated(String id, String path) { return withExistingParent(id, mcLoc("item/generated")).texture("layer0", tex(path)); }

    private void each(String[] names, String suffix, String folder) {
        for (String name : names) {
            if (!name.equals("treated")) { generated(name + suffix, "metal/" + folder); }
        }
    }

    private void wires() {
        for (String name : IFabItemNames.WIRES) {
            ItemModelBuilder model = generated(name + "_wire", "metal/wires");
            if (WIRE_OVERLAYS.containsKey(name)) { model.texture("layer1", tex("metal/" + WIRE_OVERLAYS.get(name))); }
        }
    }

    private void blockItem(String id) { withExistingParent(id, modLoc("block/" + BLOCK_PARENTS.getOrDefault(id, id))); }

    private ResourceLocation forgeLoc() { return ResourceLocation.fromNamespaceAndPath("forge", "item/bucket"); }

    private void bucket(String id, Fluid fluid, boolean flipGas) { withExistingParent(id, forgeLoc()).customLoader(DynamicFluidContainerModelBuilder::begin).fluid(fluid).flipGas(flipGas); }

    private void multiblockItem(String name, float guiX, float guiY) { multiblockItem(name, name, guiX, guiY); }

    private void multiblockItem(String name, String parent, float guiX, float guiY) {
        ItemModelBuilder.TransformsBuilder transforms = withExistingParent(name, modLoc("block/" + parent)).transforms();
        transforms.transform(ItemDisplayContext.GUI).rotation(30, 225, 0).translation(guiX, guiY, 0).scale(0.1591F);
        transforms.transform(ItemDisplayContext.GROUND).scale(0.0625F);
        transforms.transform(ItemDisplayContext.FIXED).scale(0.0625F);
    }

    @Override protected void registerModels() {
        each(IFabItemNames.INGOTS, "_ingot", "ingots");
        each(IFabItemNames.NUGGETS, "_nugget", "nuggets");
        each(IFabItemNames.DUSTS, "_dust", "dusts");
        each(IFabItemNames.PLATES, "_plate", "plates");
        each(IFabItemNames.GEARS, "_gear", "gears");
        each(IFabItemNames.RODS, "_rod", "rods");
        wires();
        for (String raw : IFabItemNames.RAW_ORES) { generated(raw, "metal/raw"); }
        for (String assembly : ASSEMBLIES) { generated("assembly_" + assembly, "metal/assemblies/" + assembly); }
        for (String spool : SPOOLS) { generated("spool_" + spool, "spools/" + spool); }
        for (String flat : FLAT) { generated(flat, flat); }
        bucket("creosote_bucket", IFabFluids.CREOSOTE.getStill(), false);
        bucket("biodiesel_bucket", IFabFluids.BIODIESEL.getStill(), false);
        bucket("coal_gas_bucket", IFabFluids.COAL_GAS.getStill(), true);
        bucket("concrete_bucket", IFabFluids.CONCRETE.getStill(), false);
        multiblockItem("coke_oven", -1.8F, 1.35F);
        multiblockItem("tar_still", -1.8F, -0.354F);
        multiblockItem("reverberatory_furnace", -2.7F, 1.148F);
        multiblockItem("colloidal_mixer", "colloidal_mixer_full", 0.0F, -2.204F);
        for (String tool : HANDHELD) { withExistingParent(tool, mcLoc("item/handheld")).texture("layer0", tex(tool)); }
        Set<String> blocks = new LinkedHashSet<>(IFabBlocks.ENTRIES.keySet());
        blocks.addAll(IFabBlocks.WIRES.keySet());
        blocks.removeAll(OBJ_ITEMS);
        blocks.remove("steel_ladder");
        blocks.forEach(this::blockItem);
        withExistingParent("steel_ladder", mcLoc("item/generated")).texture("layer0", modLoc("block/metal/steel_ladder"));
    }
}
