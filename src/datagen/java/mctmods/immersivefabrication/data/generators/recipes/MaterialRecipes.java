package mctmods.immersivefabrication.data.generators.recipes;

import mctmods.immersivefabrication.common.blocks.metal.types.OreType;
import mctmods.immersivefabrication.common.blocks.wooden.types.TreatedWoodType;
import mctmods.immersivefabrication.common.util.IFabItemNames;
import mctmods.immersivefabrication.data.generators.BlockTypes;

import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import java.util.Map;
import java.util.function.Consumer;

public final class MaterialRecipes extends RecipeBase {
    private static final String MATERIAL = "material";
    private static final String SMELTING = "smelting";
    private static final String[] SMELTED = {"aluminum", "constantan", "copper", "gold", "iron", "lead", "nickel", "silver", "steel", "uranium"};
    private static final Map<String, Item> VANILLA_INGOTS = Map.of("copper", Items.COPPER_INGOT, "gold", Items.GOLD_INGOT, "iron", Items.IRON_INGOT);

    public MaterialRecipes(Consumer<FinishedRecipe> out) { super(out); }

    public void build() {
        plates();
        gears();
        rods();
        wires();
        mix(MATERIAL, "dust_constantan", "constantan_dust", 2, tag("dusts/copper"), tag("dusts/nickel"));
        shaped(MATERIAL, "linen", "linen", 1, "HHH/HSH/HHH", 'H', in("flax_fiber"), 'S', tag("rods/wooden"));
        for (String tier : new String[]{"iron", "steel"}) { decorated(recipe -> new BareResultFinishedRecipe(recipe, null, false), () -> assembly(tier)); }
        tools();
        smelting();
    }

    private void assembly(String tier) { shaped(MATERIAL, "assembly_" + tier, "assembly_" + tier, 1, "i i/ c /i i", 'c', tag("ingots/copper"), 'i', tag("plates/" + tier)); }

    private void plates() {
        for (String metal : IFabItemNames.PLATES) {
            Ingredient source = metal.equals("graphite") ? tag("dusts/graphite") : tag("ingots/" + metal);
            mix(MATERIAL, "plate_" + metal, metal + "_plate", 1, source, in("hammer"));
        }
    }

    private void gears() {
        for (String metal : IFabItemNames.GEARS) { shaped(MATERIAL, "gear_" + metal, metal + "_gear", 1, " I /IPI/ IC", 'I', tag("ingots/" + metal), 'P', tag("plates/" + metal), 'C', in("cutters")); }
    }

    private void rods() {
        for (String metal : IFabItemNames.RODS) {
            if (!metal.equals("treated")) { shaped(MATERIAL, "rod_" + metal, metal + "_rod", 4, "I/I", 'I', tag("ingots/" + metal)); }
        }
        Ingredient wood = Ingredient.of(item(TreatedWoodType.HORIZONTAL.id()), item(TreatedWoodType.VERTICAL.id()), item(TreatedWoodType.PACKAGED.id()));
        shaped(MATERIAL, "rod_treated", "treated_rod", 4, "W/W", 'W', wood);
    }

    private void wires() {
        mix(MATERIAL, "wire_steel", "steel_wire", 1, tag("plates/steel"), in("cutters"));
        for (String metal : new String[]{"aluminum", "copper"}) { mix(MATERIAL, "wire_" + metal, metal + "_wire", 1, tag("plates/" + metal), in("cutters")); }
        for (String metal : new String[]{"aluminum", "copper"}) { shaped(MATERIAL, "wire_" + metal + "_insulated", metal + "_insulated_wire", 4, "LWL/WLW/LWL", 'L', in("linen"), 'W', tag("wires/" + metal)); }
    }

    private void tools() {
        shaped("tools", "cutters", "cutters", 1, "SI/ S", 'I', tag("ingots/iron"), 'S', tag("rods/wooden"));
        shaped("tools", "hammer", "hammer", 1, " IF/ SI/S  ", 'I', tag("ingots/iron"), 'S', tag("rods/wooden"), 'F', vanilla(Items.STRING));
        shaped("tools", "screwdriver", "screwdriver", 1, " I/S ", 'I', tag("rods/iron"), 'S', tag("rods/wooden"));
    }

    private void smelt(String name, String source, Item result, float experience) {
        SimpleCookingRecipeBuilder.smelting(in(source), RecipeCategory.MISC, result, experience, 200).unlockedBy("tick", PlayerTrigger.TriggerInstance.tick()).save(sink(), id(SMELTING, name));
    }

    private void smelting() {
        for (String metal : SMELTED) { smelt(metal + "_dust", metal + "_dust", VANILLA_INGOTS.containsKey(metal) ? VANILLA_INGOTS.get(metal) : item(metal + "_ingot"), 0.5F); }
        for (OreType ore : OreType.values()) {
            String metal = BlockTypes.bare(ore);
            for (String source : new String[]{ore.id(), ore.deepslateId(), "raw_" + metal}) { smelt(source, source, item(metal + "_ingot"), 1.0F); }
        }
    }
}
