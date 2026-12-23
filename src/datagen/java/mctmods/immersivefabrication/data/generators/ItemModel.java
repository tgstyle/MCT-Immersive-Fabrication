package mctmods.immersivefabrication.data.generators;

import mctmods.immersivefabrication.ImmersiveFabrication;
import mctmods.immersivefabrication.common.util.IFabItemNames;
import mctmods.immersivefabrication.core.registration.IFabBlocks;
import mctmods.immersivefabrication.core.registration.IFabFluids;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public class ItemModel extends ItemModelProvider {
    private static final Set<String> SPECIAL_ITEMS = Set.of("anchor", "industrial_pump", "steel_ladder", "insulator_lv", "insulator_mv", "insulator_hv", "terminal_lv", "terminal_mv", "terminal_hv", "transformer", "transformer_hv");
    private static final Map<String, String> BLOCK_PARENTS = Map.of("aluminum_fence", "aluminum_fence_inventory", "steel_fence", "steel_fence_inventory", "treated_wood_fence", "treated_wood_fence_inventory");
    private static final String[] SPOOLS = {"acsr", "aluminum", "aluminum_insulated", "copper", "copper_insulated", "rope", "structural"};
    private static final String[] ASSEMBLIES = {"iron", "steel"};
    private static final String[] TOOLS = {"cutters", "hammer", "screwdriver"};
    private static final String[] FLAT = {"flax_fiber", "linen", "coal_coke", "slag", "treated_rod", "seed_flax"};

    public ItemModel(PackOutput output, ExistingFileHelper helper) { super(output, ImmersiveFabrication.MODID, helper); }

    private ResourceLocation tex(String path) { return modLoc("item/" + path); }

    private void generated(String id, ResourceLocation texture) { withExistingParent(id, mcLoc("item/generated")).texture("layer0", texture); }

    private void generated(String id, String path) { generated(id, tex(path)); }

    private void each(String[] names, String suffix, String form) {
        for (String name : names) { generated(name + suffix, "metal/" + form); }
    }

    private void wire(String name) {
        ItemModelBuilder builder = withExistingParent(name + "_wire", mcLoc("item/generated")).texture("layer0", tex("metal/wires"));
        if (name.endsWith("_insulated")) { builder.texture("layer1", tex("metal/wires_ends")); }
    }

    private void bucket(String id, Fluid fluid, boolean flipGas) { getBuilder(id).parent(new ModelFile.UncheckedModelFile("neoforge:item/bucket")).customLoader(DynamicFluidContainerModelBuilder::begin).fluid(fluid).flipGas(flipGas); }

    private void blockItem(String id) { withExistingParent(id, modLoc("block/" + BLOCK_PARENTS.getOrDefault(id, id))); }

    private void multiblock(String name, float guiX, float guiY) { multiblock(name, name, guiX, guiY); }

    private void multiblock(String name, String parent, float guiX, float guiY) {
        ItemModelBuilder.TransformsBuilder transforms = withExistingParent(name, modLoc("block/" + parent)).transforms();
        transforms.transform(ItemDisplayContext.GUI).rotation(30, 225, 0).translation(guiX, guiY, 0).scale(0.1591F);
        transforms.transform(ItemDisplayContext.GROUND).scale(0.0625F);
        transforms.transform(ItemDisplayContext.FIXED).scale(0.0625F);
    }

    @Override protected void registerModels() {
        each(TagNames.INGOTS, "_ingot", "ingots");
        each(TagNames.NUGGETS, "_nugget", "nuggets");
        each(TagNames.DUSTS, "_dust", "dusts");
        each(TagNames.PLATES, "_plate", "plates");
        each(TagNames.RODS, "_rod", "rods");
        each(TagNames.GEARS, "_gear", "gears");
        for (String name : IFabItemNames.WIRES) { wire(name); }
        for (String raw : TagNames.RAW_ORES) { generated(raw, "metal/raw"); }
        for (String assembly : ASSEMBLIES) { generated("assembly_" + assembly, "metal/assemblies/" + assembly); }
        for (String spool : SPOOLS) { generated("spool_" + spool, "spools/" + spool); }
        for (String flat : FLAT) { generated(flat, flat); }
        bucket("creosote_bucket", IFabFluids.CREOSOTE.getStill(), false);
        bucket("biodiesel_bucket", IFabFluids.BIODIESEL.getStill(), false);
        bucket("coal_gas_bucket", IFabFluids.COAL_GAS.getStill(), true);
        bucket("concrete_bucket", IFabFluids.CONCRETE.getStill(), false);
        multiblock("coke_oven", -1.8F, 1.35F);
        multiblock("tar_still", -1.8F, -0.354F);
        multiblock("reverberatory_furnace", -2.7F, 1.148F);
        multiblock("colloidal_mixer", "colloidal_mixer_full", 0.0F, -2.204F);
        generated("steel_ladder", modLoc("block/metal/steel_ladder"));
        for (String tool : TOOLS) { withExistingParent(tool, mcLoc("item/handheld")).texture("layer0", tex(tool)); }
        Set<String> blocks = new LinkedHashSet<>(IFabBlocks.ALL.keySet());
        blocks.addAll(IFabBlocks.WIRES.keySet());
        blocks.removeAll(SPECIAL_ITEMS);
        blocks.forEach(this::blockItem);
    }
}
