package gregtech.common.iis;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.common.registry.GameRegistry;
import galaxyspace.core.recipe.RocketRecipes;
import galaxyspace.core.register.GSItems;
import gregtech.api.enums.TierEU;
import gregtech.api.util.GTOreDictUnificator;
import net.minecraft.nbt.NBTTagCompound;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Mods;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTModHandler;

import gregtech.api.util.GTUtility;

/** Survival recipes normally supplied by pack integrations. */
final class IISExpedition {
    static Item tank;

    private IISExpedition() {}

    private static Item register(String name, String texture) {
        Item item = new Item().setUnlocalizedName(name).setTextureName(texture);
        GameRegistry.registerItem(item, name);
        return item;
    }

    static void registerItems() {
        if (!Mods.GalaxySpace.isModLoaded() || Mods.NewHorizonsCoreMod.isModLoaded()) return;
        tank = register("iis.mediumFuelCanister", "galaxyspace:small_fuelcanister_module");
    }

    private static void craft(ItemStack output, Object... pattern) {
        GTModHandler.addCraftingRecipe(output, GTModHandler.RecipeBits.NOT_REMOVABLE, pattern);
    }

    static void registerRecipes() {
        if (Mods.NewHorizonsCoreMod.isModLoaded()) return;
        if (tank != null) registerRockets();
        if (Mods.MatterManipulator.isModLoaded()) manipulators();
    }

    private static void registerRockets() {
        // GS builds the server layouts before load complete. Its NEI and GUI read this field separately.
        GSItems.mediumFuelCanister = tank;
        for (var layout : RocketRecipes.getRocketT3Recipes()) {
            layout.getRecipeInput().put(5, new ItemStack(tank));
            layout.getRecipeInput().put(6, new ItemStack(tank));
        }
        RocketRecipes.getRocketT4Recipes().clear();
        RocketRecipes.getRocketT5Recipes().clear();
        RocketRecipes.getRocketT6Recipes().clear();
        RocketRecipes.getRocketT7Recipes().clear();
        RocketRecipes.getRocketT8Recipes().clear();

        var small = new ItemStack(GSItems.ModuleSmallFuelCanister);
        craft(small, "SdS", "PDP", "ShS", 'S', OrePrefixes.screw.get(Materials.StainlessSteel),
            'P', OrePrefixes.plate.get(Materials.Aluminium), 'D', OrePrefixes.pipeLarge.get(Materials.Steel));
        craft(new ItemStack(tank), "SdS", "TCD", "ShS", 'S', OrePrefixes.screw.get(Materials.Titanium),
            'T', OrePrefixes.plate.get(Materials.Titanium), 'C', small, 'D', OrePrefixes.plate.get(Materials.Desh));
        ItemStack[] plates = {
            new ItemStack(micdoodle8.mods.galacticraft.core.items.GCItems.heavyPlatingTier1),
            new ItemStack(micdoodle8.mods.galacticraft.planets.mars.items.MarsItems.marsItemBasic, 1, 3),
            new ItemStack(micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems.basicItem)
        };
        var landers = new Item[] { GSItems.ModuleLander, GSItems.ModuleLanderT2, GSItems.ModuleLanderT3 };
        for (int i = 0; i < 3; i++) {
            var tier = new String[] { "HV", "EV", "IV" }[i];
            long voltage = new long[] { TierEU.RECIPE_HV, TierEU.RECIPE_EV, TierEU.RECIPE_IV }[i];
            craft(new ItemStack(landers[i]), "PMP", "CHC", "PMP", 'P', plates[i],
                'M', ItemList.valueOf("Electric_Motor_" + tier), 'C', small,
                'H', i == 0 ? ItemList.Hull_HV : new ItemStack(landers[i - 1]));
            ItemStack logic = GTOreDictUnificator.get(OrePrefixes.circuit, i == 0 ? Materials.EV : Materials.IV, 1);
            GTValues.RA.stdBuilder().itemInputs(plates[i], ItemList.valueOf("Emitter_" + tier).get(1),
                ItemList.valueOf("Sensor_" + tier).get(1), ItemList.valueOf("Hull_" + tier).get(1), logic)
                .fluidInputs(Materials.SolderingAlloy.getMolten(576 + 288 * i))
                .itemOutputs(new ItemStack(GSItems.ControlComputer, 1, i + 1)).requiresCleanRoom()
                .duration(600).eut(voltage).addTo(RecipeMaps.assemblerRecipes);
        }
        schematic(2, plates[1], Mods.GalacticraftCore.ID, 1);
        schematic(3, plates[2], Mods.GalacticraftMars.ID, 0);
    }

    private static void schematic(int tier, ItemStack plate, String domain, int meta) {
        // IISCore registers the original NH item IDs without loading DreamCraft.
        Item chip = GameRegistry.findItem("dreamcraft", "SchematicsTier" + tier);
        if (chip == null) return;
        var paper = GTModHandler.getModItem(domain, "item.schematic", 1, meta);
        // ScannerHandlerLoader already scans Galacticraft schematics and consumes a blank stick.
        var data = ItemList.Tool_DataStick.get(1);
        data.setTagCompound(GTUtility.getNBTContainingShort(new NBTTagCompound(), "rocket_tier", (short) tier));
        GTValues.RA.stdBuilder().itemInputs(paper).special(ItemList.Tool_DataStick.get(1))
            .itemOutputs(data.copy()).duration(36000).eut(TierEU.RECIPE_HV).fake().addTo(RecipeMaps.scannerFakeRecipes);
        data.stackSize = 0;
        GTValues.RA.stdBuilder()
            .itemInputs(plate, GTOreDictUnificator.get(OrePrefixes.circuit, Materials.IV, 1), data)
            .nbtSensitive().circuit(1)
            .fluidInputs(Materials.SolderingAlloy.getMolten(288)).itemOutputs(new ItemStack(chip))
            .requiresCleanRoom().duration(9000).eut(tier == 2 ? TierEU.RECIPE_HV : TierEU.RECIPE_EV)
            .addTo(RecipeMaps.circuitAssemblerRecipes);
        GTValues.RA.stdBuilder().itemInputs(GTModHandler.getModItem(Mods.BuildCraftBuilders.ID, "blueprintItem", 1, 0),
            new ItemStack(chip)).itemOutputs(paper).requiresCleanRoom().duration(200).eut(TierEU.RECIPE_HV)
            .addTo(RecipeMaps.laserEngraverRecipes);
    }

    private static ItemStack part(int meta) {
        return GTModHandler.getModItem(Mods.MatterManipulator.ID, "metaitem", 1, meta);
    }

    private static void manipulators() {
        String[] tiers = { "EV", "IV", "LuV", "ZPM" };
        Materials[] metals = { Materials.Titanium, Materials.TungstenSteel, Materials.HSSG, Materials.NaquadahAlloy };
        Materials[] circuits = { Materials.EV, Materials.IV, Materials.LuV, Materials.ZPM };
        ItemStack previous = ItemList.Tool_DataStick.get(1);
        for (int i = 0; i < tiers.length; i++) {
            int base = 1 + 5 * i;
            String tier = tiers[i];
            var plate = OrePrefixes.plate.get(metals[i]);
            var circuit = OrePrefixes.circuit.get(circuits[i]);
            var emitter = ItemList.valueOf("Emitter_" + tier);
            var field = ItemList.valueOf("Field_Generator_" + tier);
            var sensor = ItemList.valueOf("Sensor_" + tier);
            craft(part(base), "PFP", "CHC", "PFP", 'P', plate, 'F', field, 'C', circuit, 'H', ItemList.valueOf("Hull_" + tier));
            craft(part(base + 1), "PCP", "CSC", "PCP", 'P', plate, 'C', circuit, 'S', sensor);
            craft(part(base + 2), "PEP", "SFS", "PEP", 'P', plate, 'E', emitter, 'S', sensor, 'F', field);
            craft(part(base + 3), "PhP", "R R", "PwP", 'P', plate, 'R', OrePrefixes.stick.get(metals[i]));
            craft(part(base + 4), "PLP", "LEL", "PLP", 'P', plate, 'L', OrePrefixes.lens.get(Materials.Diamond), 'E', emitter);
            var model = GTModHandler.getModItem(Mods.MatterManipulator.ID, "itemMatterManipulator" + i, 1, 0);
            craft(model, "PLC", "FTF", "SUS", 'P', part(base), 'L', part(base + 4), 'C', part(base + 1),
                'F', part(base + 3), 'T', part(base + 2), 'S', circuit, 'U', previous);
            previous = GTUtility.copyAmount(1, model);
            previous.setItemDamage(32767);
        }
        craft(part(21), "CSC", "PBP", "CEC", 'C', OrePrefixes.circuit.get(Materials.IV), 'S', ItemList.Sensor_IV,
            'P', OrePrefixes.plate.get(Materials.Titanium), 'B', ItemList.Hatch_Input_Bus_ME, 'E', ItemList.Emitter_IV);
        craft(part(22), "EFE", "CDC", "SFS", 'E', ItemList.Emitter_ZPM, 'F', ItemList.Field_Generator_ZPM,
            'C', OrePrefixes.circuit.get(Materials.ZPM), 'D', part(21), 'S', ItemList.Sensor_ZPM);
        var casing = OrePrefixes.plate.get(Materials.NaquadahAlloy);
        craft(new ItemStack(gregtech.api.GregTechAPI.sBlockMachines, 1, 2731), "PCP", "DHD", "PFP",
            'P', casing, 'C', part(17), 'D', part(22), 'H', ItemList.Hull_ZPM, 'F', ItemList.Field_Generator_ZPM);
        craft(new ItemStack(gregtech.api.GregTechAPI.sBlockMachines, 1, 2732), "PCP", "DBD", "PHP",
            'P', casing, 'C', OrePrefixes.circuit.get(Materials.ZPM), 'D', part(21), 'B', ItemList.Hatch_Input_Bus_ME,
            'H', ItemList.Hull_ZPM);
    }
}
