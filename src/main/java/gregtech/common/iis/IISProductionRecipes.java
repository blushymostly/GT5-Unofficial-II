package gregtech.common.iis;

import static gregtech.api.recipe.RecipeMaps.blastFurnaceRecipes;
import static gregtech.api.recipe.RecipeMaps.electrolyzerRecipes;
import static gregtech.api.recipe.RecipeMaps.extruderRecipes;
import static gregtech.api.recipe.RecipeMaps.fluidExtractionRecipes;
import static gregtech.api.recipe.RecipeMaps.fusionRecipes;
import static gregtech.api.recipe.RecipeMaps.mixerRecipes;
import static gregtech.api.recipe.RecipeMaps.multiblockChemicalReactorRecipes;
import static gregtech.api.recipe.RecipeMaps.vacuumFreezerRecipes;
import static gregtech.api.util.GTModHandler.getModItem;
import static gregtech.api.util.GTOreDictUnificator.get;
import static gregtech.api.util.GTRecipeBuilder.MINUTES;
import static gregtech.api.util.GTRecipeBuilder.SECONDS;
import static gregtech.api.util.GTRecipeConstants.ADDITIVE_AMOUNT;
import static gregtech.api.util.GTRecipeConstants.BlastFurnaceWithGas;
import static gregtech.api.util.GTRecipeConstants.COIL_HEAT;
import static gregtech.api.util.GTRecipeConstants.FUSION_THRESHOLD;
import static gregtech.api.util.GTRecipeConstants.NO_GAS;
import static gregtech.api.util.GTRecipeConstants.NO_GAS_CIRCUIT_CONFIG;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidRegistry;

import gregtech.GTMod;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Mods;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.TierEU;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.GTRecipeBuilder;
import gregtech.api.util.GTUtility;

/**
 * CoreMod-era dust→ingot production routes for IIS without NewHorizonsCoreMod.
 * Ordinary hatch crafts stay in {@link IISManufacturingRecipes#registerPowerHatches()}.
 */
final class IISProductionRecipes {

    private IISProductionRecipes() {}

    static void register() {
        if (Mods.AppliedEnergistics2.isModLoaded()) {
            GTValues.RA.stdBuilder()
                .itemInputs(get(OrePrefixes.gem, Materials.CertusQuartz, 1))
                .itemOutputs(getModItem(Mods.AppliedEnergistics2.ID, "item.ItemMultiMaterial", 1, 1))
                .duration(100 * SECONDS)
                .eut(TierEU.RECIPE_LV)
                .addTo(electrolyzerRecipes);
        }
        registerExtruderRecipes();
        registerIndustrialBiomass();
        registerOxygenPlasma();
        registerRocketFuel();
        registerAluminium();
        registerTitanium();
        registerStainlessSteel();
        registerKanthal();
        registerYttriumBariumCuprate();
        registerNaquadahAlloy();
        // Gas EBF (CoreMod BlastFurnaceWithGas circuit 11). NO_GAS also registers air circuit 1.
        gasEbf(Materials.Nichrome, 60 * SECONDS, TierEU.RECIPE_EV, 2_700, true);
        gasEbf(Materials.Tungsten, 8 * MINUTES + 20 * SECONDS, TierEU.RECIPE_EV, 3_000, true);
        gasEbf(Materials.TPV, 2 * MINUTES + 5 * SECONDS, TierEU.RECIPE_EV, 3_000, true);
        gasEbf(Materials.TungstenCarbide, 1 * MINUTES + 40 * SECONDS, TierEU.RECIPE_EV, 2_460, true);
        gasEbf(Materials.TungstenSteel, 2 * MINUTES + 5 * SECONDS, TierEU.RECIPE_EV, 4_000, true);
        gasEbf(Materials.HSSG, 1 * MINUTES + 30 * SECONDS, TierEU.RECIPE_EV, 4_200, true);
        gasEbf(Materials.HSSE, 2 * MINUTES + 5 * SECONDS, TierEU.RECIPE_EV, 5_000, true);
        gasEbf(Materials.HSSS, 2 * MINUTES + 30 * SECONDS, TierEU.RECIPE_EV, 5_000, true);
        gasEbf(Materials.Osmium, 50 * SECONDS, TierEU.RECIPE_LuV, 4_500, true);
        gasEbf(Materials.Iridium, 50 * SECONDS, TierEU.RECIPE_IV, 4_500, true);
        gasEbf(Materials.Osmiridium, 1 * MINUTES + 15 * SECONDS, TierEU.RECIPE_LuV, 4_500, false);
        gasEbf(Materials.VanadiumGallium, 3 * MINUTES + 20 * SECONDS, TierEU.RECIPE_HV, 4_500, true);
        gasEbf(Materials.NiobiumTitanium, 3 * MINUTES + 20 * SECONDS, TierEU.RECIPE_HV, 4_500, true);
        gasEbf(Materials.Naquadah, 30 * SECONDS, TierEU.RECIPE_IV, 5_000, false);
        gasEbf(Materials.NaquadahEnriched, 60 * SECONDS, TierEU.RECIPE_IV, 5_350, false);
        gasEbf(Materials.NaquadahAlloy, 60 * SECONDS, TierEU.RECIPE_ZPM / 2, 7_200, false);
        gasEbf(Materials.Naquadria, 30 * SECONDS, TierEU.RECIPE_ZPM, 9_000, false);
        gasEbf(Materials.Trinium, 70 * SECONDS, TierEU.RECIPE_LuV, 7_200, false);
        gasEbf(Materials.Tritanium, 6 * MINUTES, TierEU.RECIPE_ZPM, 9_900, true);

        // Vacuum freezer for hot→cold where auto VF is disabled. Skip Naquadah (GoodGenerator).
        freezer(Materials.Nichrome);
        freezer(Materials.Tungsten);
        freezer(Materials.TPV);
        freezer(Materials.TungstenCarbide);
        freezer(Materials.TungstenSteel);
        freezer(Materials.HSSG);
        freezer(Materials.HSSE);
        freezer(Materials.HSSS);
        freezer(Materials.Osmium);
        freezer(Materials.Iridium);
        freezer(Materials.Osmiridium);
        freezer(Materials.VanadiumGallium);
        freezer(Materials.NiobiumTitanium);
        freezer(Materials.NaquadahAlloy);
        freezer(Materials.NaquadahEnriched);
        freezer(Materials.Naquadria);
        freezer(Materials.Trinium);
        freezer(Materials.Tritanium);
        freezer(Materials.YttriumBariumCuprate);
    }

    // GTTweaker 2.3.4 builds the extruder recipe but never adds it to its map.
    private static void registerExtruderRecipes() {
        if (Mods.AppliedEnergistics2.isModLoaded()) {
            extrude(
                get(OrePrefixes.bolt, Materials.Iron, 1),
                ItemList.Shape_Extruder_Rod,
                getModItem(Mods.AppliedEnergistics2.ID, "item.ItemMultiPart", 1, 120),
                60,
                24);
        }
        if (!Mods.GalacticraftCore.isModLoaded()) return;
        String gc = Mods.GalacticraftCore.ID;
        extrude(
            getModItem(Mods.IndustrialCraft2.ID, "blockAlloyGlass", 1, 0),
            ItemList.Shape_Extruder_Pipe_Small,
            getModItem(gc, "tile.oxygenPipe", 2, 0),
            120,
            128);
        for (int meta = 0; meta <= 1; meta++) {
            extrude(
                getModItem(gc, "item.basicItem", 1, 7 - meta),
                ItemList.Shape_Extruder_Cell,
                getModItem(gc, "item.canister", 1, meta),
                120,
                32);
        }
        extrude(
            getModItem(gc, "item.basicItem", 2, 9),
            ItemList.Shape_Extruder_Bolt,
            getModItem(gc, "item.steelPole", 1, 0),
            600,
            32);
    }

    private static void extrude(ItemStack input, ItemList shape, ItemStack output, int ticks, int eu) {
        GTValues.RA.stdBuilder()
            .itemInputs(input, shape.get(0))
            .itemOutputs(output)
            .duration(ticks)
            .eut(eu)
            .addTo(extruderRecipes);
    }

    private static void registerIndustrialBiomass() {
        if (!FluidRegistry.isFluidRegistered("ic2biomass")) return;
        GTValues.RA.stdBuilder()
            .itemInputs(getModItem(Mods.IndustrialCraft2.ID, "itemBiochaff", 1, 0))
            .fluidInputs(Materials.Water.getFluid(1_000))
            .fluidOutputs(FluidRegistry.getFluidStack("ic2biomass", 1_000))
            .duration(20 * SECONDS)
            .eut(8)
            .addTo(mixerRecipes);
    }

    private static void registerOxygenPlasma() {
        // Carbon has NO_SMELTING in modern GT. Keep that restriction for ordinary furnace recipes.
        if (Materials.Carbon.mStandardMoltenFluid == null) {
            GTMod.proxy.addAutogeneratedMoltenFluid(Materials.Carbon);
            GTValues.RA.stdBuilder()
                .itemInputs(Materials.Carbon.getDust(1))
                .fluidOutputs(Materials.Carbon.getMolten(GTRecipeBuilder.INGOTS))
                .duration(24)
                .eut(TierEU.RECIPE_MV)
                .addTo(fluidExtractionRecipes);
        }

        GTValues.RA.stdBuilder()
            .fluidInputs(Materials.Carbon.getMolten(125), Materials.Helium3.getGas(125))
            .fluidOutputs(Materials.Oxygen.getPlasma(125))
            .duration(32)
            .eut(4_096)
            .metadata(FUSION_THRESHOLD, 80_000_000L)
            .addTo(fusionRecipes);
    }

    private static void registerRocketFuel() {
        // GT5-II circuit 24 route. Both products need their own output hatch.
        GTValues.RA.stdBuilder()
            .itemInputs(GTUtility.getIntegratedCircuit(24))
            .fluidInputs(
                Materials.HypochlorousAcid.getFluid(9_000),
                Materials.Ammonia.getGas(8_000),
                Materials.Methanol.getFluid(12_000))
            .fluidOutputs(
                Materials.Dimethylhydrazine.getFluid(12_000),
                Materials.DilutedHydrochloricAcid.getFluid(15_000))
            .duration(52 * SECONDS)
            .eut(TierEU.RECIPE_HV)
            .addTo(multiblockChemicalReactorRecipes);

        // Use the canonical Forge fluid shared with Ender IO.
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Dimethylhydrazine.getCells(1))
            .fluidInputs(Materials.DinitrogenTetroxide.getGas(1_000))
            .itemOutputs(Materials.Empty.getCells(1))
            .fluidOutputs(FluidRegistry.getFluidStack("rocket_fuel", 2_000))
            .duration(3 * SECONDS)
            .eut(16)
            .addTo(mixerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(Materials.DinitrogenTetroxide.getCells(1))
            .fluidInputs(Materials.Dimethylhydrazine.getFluid(1_000))
            .itemOutputs(Materials.Empty.getCells(1))
            .fluidOutputs(FluidRegistry.getFluidStack("rocket_fuel", 2_000))
            .duration(3 * SECONDS)
            .eut(16)
            .addTo(mixerRecipes);
    }

    private static void registerTitanium() {
        ilmenite(OrePrefixes.dust, OrePrefixes.dust, 4, 800);
        ilmenite(OrePrefixes.dustSmall, OrePrefixes.dustSmall, 1, 200);
        ilmenite(OrePrefixes.gem, OrePrefixes.dust, 4, 800);

        var titanium = Materials.Titanium;
        var hotIngot = get(OrePrefixes.ingotHot, titanium, 1);
        int heat = titanium.mBlastFurnaceTemp;
        long duration = Math.max(titanium.getMass() / 40L, 1L) * heat;
        for (var prefix : new OrePrefixes[] { OrePrefixes.dust, OrePrefixes.dustSmall, OrePrefixes.dustTiny }) {
            int amount = (int) (GTValues.M / prefix.getMaterialAmount());
            blast(duration, 120, heat).itemInputs(get(prefix, titanium, amount))
                .itemOutputs(hotIngot)
                .addTo(blastFurnaceRecipes);
        }

        blast(800, 480, heat + 200).itemInputs(Materials.Magnesium.getDust(2))
            .fluidInputs(Materials.Titaniumtetrachloride.getFluid(1_000))
            .itemOutputs(hotIngot, Materials.Magnesiumchloride.getDust(2))
            .addTo(blastFurnaceRecipes);

        freezer(titanium);
    }

    private static void ilmenite(OrePrefixes ore, OrePrefixes carbon, int amount, int duration) {
        var input = get(ore, Materials.Ilmenite, 1);
        if (input == null) return;
        blast(duration, 500, 1_700).itemInputs(input, get(carbon, Materials.Carbon, 1))
            .itemOutputs(
                get(OrePrefixes.nugget, Materials.WroughtIron, amount),
                get(OrePrefixes.dustTiny, Materials.Rutile, amount))
            .addTo(blastFurnaceRecipes);
    }

    private static void registerAluminium() {
        var aluminium = Materials.Aluminium;
        int heat = aluminium.mBlastFurnaceTemp;
        long duration = Math.max(aluminium.getMass() / 40L, 1L) * heat;
        for (var prefix : new OrePrefixes[] { OrePrefixes.dust, OrePrefixes.dustSmall, OrePrefixes.dustTiny }) {
            int amount = (int) (GTValues.M / prefix.getMaterialAmount());
            blast(duration, 120, heat).itemInputs(get(prefix, aluminium, amount))
                .itemOutputs(get(OrePrefixes.ingot, aluminium, 1))
                .addTo(blastFurnaceRecipes);
        }

        for (var gemstone : new Materials[] { Materials.Ruby, Materials.GreenSapphire, Materials.Sapphire }) {
            for (var prefix : new OrePrefixes[] { OrePrefixes.dust, OrePrefixes.gem }) {
                var recipe = blast(prefix == OrePrefixes.dust ? 400 : 320, 100, 1_200)
                    .itemInputs(get(prefix, gemstone, 1));
                var nuggets = get(OrePrefixes.nugget, aluminium, 3);
                if (gemstone == Materials.Sapphire) recipe.itemOutputs(nuggets);
                else recipe.itemOutputs(nuggets, get(OrePrefixes.dustTiny, Materials.AshDark, 1));
                recipe.addTo(blastFurnaceRecipes);
            }
        }
    }

    /** CoreMod mixer circuit 2 + air/oxygen EBF. */
    private static void registerStainlessSteel() {
        GTValues.RA.stdBuilder()
            .itemInputs(
                get(OrePrefixes.dust, Materials.Iron, 6),
                get(OrePrefixes.dust, Materials.Nickel, 1),
                get(OrePrefixes.dust, Materials.Manganese, 1),
                get(OrePrefixes.dust, Materials.Chrome, 1))
            .circuit(2)
            .itemOutputs(get(OrePrefixes.dust, Materials.StainlessSteel, 9))
            .duration(45 * SECONDS)
            .eut(TierEU.RECIPE_MV)
            .addTo(mixerRecipes);

        for (var prefix : new OrePrefixes[] { OrePrefixes.dust, OrePrefixes.dustSmall, OrePrefixes.dustTiny }) {
            int amount = (int) (GTValues.M / prefix.getMaterialAmount());
            var input = get(prefix, Materials.StainlessSteel, amount);
            if (input == null) continue;
            blast(1 * MINUTES + 25 * SECONDS, (int) TierEU.RECIPE_HV, 1_700).itemInputs(input)
                .circuit(1)
                .itemOutputs(get(OrePrefixes.ingot, Materials.StainlessSteel, 1))
                .addTo(blastFurnaceRecipes);
            blast(60 * SECONDS, (int) TierEU.RECIPE_HV, 1_700).itemInputs(input)
                .circuit(11)
                .fluidInputs(Materials.Oxygen.getGas(1_000L * amount))
                .itemOutputs(get(OrePrefixes.ingot, Materials.StainlessSteel, 1))
                .addTo(blastFurnaceRecipes);
        }
    }

    private static void registerKanthal() {
        blast(60 * SECONDS, (int) TierEU.RECIPE_HV, 1_800).itemInputs(get(OrePrefixes.dust, Materials.Kanthal, 1))
            .circuit(1)
            .itemOutputs(get(OrePrefixes.ingotHot, Materials.Kanthal, 1))
            .addTo(blastFurnaceRecipes);
        blast(45 * SECONDS, (int) TierEU.RECIPE_HV, 1_800).itemInputs(get(OrePrefixes.dust, Materials.Kanthal, 1))
            .circuit(11)
            .fluidInputs(Materials.Oxygen.getGas(1_000))
            .itemOutputs(get(OrePrefixes.ingotHot, Materials.Kanthal, 1))
            .addTo(blastFurnaceRecipes);
    }

    private static void registerYttriumBariumCuprate() {
        GTValues.RA.stdBuilder()
            .itemInputs(
                get(OrePrefixes.dust, Materials.Yttrium, 1),
                get(OrePrefixes.dust, Materials.Barium, 2),
                get(OrePrefixes.dust, Materials.AnyCopper, 3))
            .circuit(2)
            .itemOutputs(
                GTOreDictUnificator.getDust(Materials.YttriumBariumCuprate, 13L * OrePrefixes.dust.getMaterialAmount()))
            .fluidInputs(Materials.Oxygen.getGas(7_000))
            .duration(600)
            .eut(TierEU.RECIPE_EV)
            .addTo(mixerRecipes);
    }

    private static void registerNaquadahAlloy() {
        GTValues.RA.stdBuilder()
            .itemInputs(
                get(OrePrefixes.dust, Materials.Naquadah, 2),
                get(OrePrefixes.dust, Materials.Trinium, 1),
                get(OrePrefixes.dust, Materials.Carbon, 1))
            .circuit(2)
            .itemOutputs(
                GTOreDictUnificator.getDust(Materials.NaquadahAlloy, 4L * OrePrefixes.dust.getMaterialAmount()))
            .duration(400)
            .eut(TierEU.RECIPE_IV)
            .addTo(mixerRecipes);
    }

    private static void gasEbf(Materials material, int duration, long eut, int heat, boolean noGas) {
        var hot = get(OrePrefixes.ingotHot, material, 1);
        if (hot == null) return;
        for (var prefix : new OrePrefixes[] { OrePrefixes.dust, OrePrefixes.dustSmall, OrePrefixes.dustTiny }) {
            int amount = (int) (GTValues.M / prefix.getMaterialAmount());
            var input = get(prefix, material, amount);
            if (input == null) continue;
            var builder = GTValues.RA.stdBuilder()
                .itemInputs(input)
                .circuit(11)
                .itemOutputs(hot)
                .duration(duration)
                .eut(eut)
                .metadata(COIL_HEAT, heat)
                .metadata(ADDITIVE_AMOUNT, 1_000);
            if (noGas) {
                builder.metadata(NO_GAS, true)
                    .metadata(NO_GAS_CIRCUIT_CONFIG, 1);
            }
            builder.addTo(BlastFurnaceWithGas);
        }
    }

    private static void freezer(Materials material) {
        var hot = get(OrePrefixes.ingotHot, material, 1);
        var cold = get(OrePrefixes.ingot, material, 1);
        if (hot == null || cold == null) return;
        GTValues.RA.stdBuilder()
            .itemInputs(hot)
            .itemOutputs(cold)
            .duration(Math.max(material.getMass() * 3L, 1L))
            .eut(TierEU.RECIPE_MV)
            .addTo(vacuumFreezerRecipes);
    }

    private static GTRecipeBuilder blast(long duration, int eut, int heat) {
        return GTValues.RA.stdBuilder()
            .duration(duration)
            .eut(eut)
            .metadata(COIL_HEAT, heat);
    }
}
