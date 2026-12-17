package gregtech.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraftforge.fluids.FluidContainerRegistry;

import org.junit.jupiter.api.Test;

import gregtech.api.GregTechAPI;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.metatileentity.implementations.MTEBasicGenerator;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.common.iis.IISContentPolicy;
import gregtech.common.iis.IISProgression;

class IISContentPolicyTest {

    @Test
    void classicNaquadahFuelsReturnSpentMetal() {
        OrePrefixes[] forms = { OrePrefixes.bolt, OrePrefixes.ingot, OrePrefixes.cell };
        long[] energy = { 20_000_000L, 180_000_000L, 1_400_000_000L };
        for (int i = 0; i < forms.length; i++) {
            var reactor = (MTEBasicGenerator) GregTechAPI.METATILEENTITIES[1190 + i];
            ItemStack input = GTOreDictUnificator.get(forms[i], Materials.NaquadahEnriched, 1);
            ItemStack output = reactor.getEmptyContainer(input);
            assertEquals(energy[i], reactor.getFuelValue(input, true));
            assertTrue(ItemStack.areItemStacksEqual(GTOreDictUnificator.get(forms[i], Materials.Naquadah, 1), output));
            if (forms[i] == OrePrefixes.cell) {
                assertTrue(Materials.NaquadahEnriched.getMolten(1000)
                    .isFluidStackIdentical(FluidContainerRegistry.getFluidForFilledItem(input)));
                assertTrue(Materials.Naquadah.getMolten(1000)
                    .isFluidStackIdentical(FluidContainerRegistry.getFluidForFilledItem(output)));
            }
        }
        assertTrue(GregTechAPI.METATILEENTITIES[15537] == null);
    }

    @Test
    void retainedArmorUpgradesHaveAssemblerRoutes() {
        for (ItemList upgrade : new ItemList[] { ItemList.Augment_Magnet, ItemList.Augment_SwimSpeed,
            ItemList.Augment_JumpBoost, ItemList.Augment_MilkInfusion, ItemList.Augment_FireImmunity }) {
            assertFalse(IISProgression.isDisabled(upgrade.get(1)));
            assertTrue(
                RecipeMaps.assemblerRecipes.getAllRecipes()
                    .stream()
                    .anyMatch(recipe -> ItemStack.areItemStacksEqual(recipe.getOutput(0), upgrade.get(1))),
                upgrade.name());
        }
        for (ItemList item : new ItemList[] { ItemList.Augment_CreativeFlight, ItemList.Augment_ForceField,
            ItemList.Augment_HoloInventory, ItemList.Augment_SpaceSuit, ItemList.Armor_Chip_T3,
            ItemList.Generator_Naquadah_Mark_IV, ItemList.Generator_Naquadah_Mark_V, ItemList.NaquadahFuelRefinery }) {
            assertTrue(IISProgression.isDisabled(item.get(1)), item.name());
        }
    }


    @Test
    void absentModMaterialsAndUnrequestedSystemsAreExcluded() {
        for (Materials material : new Materials[] { Materials.Thaumium, Materials.InfusedGold, Materials.HSLA,
            Materials.Infinity, Materials.CosmicNeutronium, Materials.Draconium, Materials.Terrasteel }) {
            assertTrue(IISContentPolicy.isDisabledMaterial(material), material.getName());
            ItemStack dust = GTOreDictUnificator.get(OrePrefixes.dust, material, 1);
            if (dust != null) assertTrue(IISProgression.isDisabled(dust), material.getName());
        }
        assertTrue(IISContentPolicy.isDisabled(RecipeMaps.algaePondRecipes));
        assertTrue(IISContentPolicy.isDisabled(RecipeMaps.flotationCellRecipes));
        assertTrue(IISProgression.isDisabled(ItemList.Circuit_OpticalProcessor.get(1)));
        assertTrue(IISProgression.isDisabled(GTOreDictUnificator.get(OrePrefixes.nanite, Materials.Carbon, 1)));
    }

    @Test
    void rawOreRemainsProcessableInFurnaceAndMacerator() {
        ItemStack rawIron = GTOreDictUnificator.get(OrePrefixes.rawOre, Materials.Iron, 1);
        assertNotNull(rawIron, "rawIron");
        assertFalse(IISProgression.isDisabled(rawIron), "rawIron disabled");
        assertNotNull(
            FurnaceRecipes.smelting()
                .getSmeltingResult(rawIron),
            "rawIron furnace");
        assertNotNull(
            RecipeMaps.maceratorRecipes.findRecipeQuery()
                .items(rawIron)
                .find(),
            "rawIron macerator");
    }

    @Test
    void originalMachinesAndSelectedReplacementsRemainAvailable() {
        for (ItemList item : new ItemList[] { ItemList.Machine_LV_Assembler, ItemList.AssemblingMachineUV,
            ItemList.GasTurbine, ItemList.BronzeBoilerLarge, ItemList.TungstensteelBoilerLarge, ItemList.Hull_UHV,
            ItemList.Circuit_Wetwaremainframe, ItemList.Electric_Motor_UV, ItemList.Mechanical_Helmet,
            ItemList.ModificationTable, ItemList.Armor_Frame_Light, ItemList.Augment_Hazmat,
            ItemList.Seismic_Prospector_Adv_LV, ItemList.Generator_Naquadah_Mark_I }) {
            assertFalse(IISProgression.isDisabled(item.get(1)), item.name());
        }
        for (Materials material : new Materials[] { Materials.Iron, Materials.Bronze, Materials.Neutronium,
            Materials.Radon, Materials.DarkSteel, Materials.RedstoneAlloy }) {
            assertFalse(IISContentPolicy.isDisabledMaterial(material), material.getName());
        }
        assertFalse(IISContentPolicy.isDisabled(RecipeMaps.assemblerRecipes));
        assertFalse(IISContentPolicy.isDisabled(RecipeMaps.circuitAssemblerRecipes));
        assertFalse(IISProgression.isDisabled(tectech.thing.CustomItemList.Machine_Multi_Transformer.get(1)));
        assertFalse(IISProgression.isDisabled(tectech.thing.CustomItemList.eM_Power.get(1)));
        assertFalse(IISProgression.isDisabled(gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList.WaterPump.get(1)));
        assertFalse(
            IISProgression
                .isDisabled(gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList.Transformer_HA_MAX_UV.get(1)));
        Object combItem = net.minecraft.item.Item.itemRegistry.getObject("gregtech:gt.comb");
        if (combItem instanceof gregtech.common.items.ItemComb comb)
            assertFalse(IISProgression.isDisabled(comb.getStackForType(gregtech.common.items.CombType.STICKY)));
    }

    @Test
    void coreModProductionRoutesRemainForProgressionAlloys() {
        assertFalse(IISContentPolicy.isDisabledMaterial(Materials.StainlessSteel));
        assertFalse(IISContentPolicy.isDisabledMaterial(Materials.NaquadahAlloy));
        assertFalse(IISContentPolicy.isDisabledMaterial(Materials.Trinium));
        assertFalse(IISContentPolicy.isDisabledMaterial(Materials.Osmium));
        assertFalse(IISContentPolicy.isDisabledMaterial(Materials.Iridium));
        assertFalse(IISContentPolicy.isDisabledMaterial(Materials.TungstenSteel));
        assertFalse(IISContentPolicy.isDisabledMaterial(Materials.TPV));

        ItemStack stainlessCasing = GTOreDictUnificator.get(OrePrefixes.itemCasing, Materials.StainlessSteel, 1);
        assertNotNull(stainlessCasing, "stainless itemCasing");
        assertFalse(IISProgression.isDisabled(stainlessCasing), "stainless itemCasing disabled");

        ItemStack stainlessDust = GTOreDictUnificator.get(OrePrefixes.dust, Materials.StainlessSteel, 1);
        assertNotNull(
            RecipeMaps.mixerRecipes.findRecipeQuery()
                .items(
                    GTOreDictUnificator.get(OrePrefixes.dust, Materials.Iron, 6),
                    GTOreDictUnificator.get(OrePrefixes.dust, Materials.Nickel, 1),
                    GTOreDictUnificator.get(OrePrefixes.dust, Materials.Manganese, 1),
                    GTOreDictUnificator.get(OrePrefixes.dust, Materials.Chrome, 1),
                    gregtech.api.util.GTUtility.getIntegratedCircuit(2))
                .find(),
            "stainless mixer circuit 2");
        assertNotNull(
            RecipeMaps.blastFurnaceRecipes.findRecipeQuery()
                .items(stainlessDust, gregtech.api.util.GTUtility.getIntegratedCircuit(1))
                .find(),
            "stainless EBF air");
        assertNotNull(
            RecipeMaps.blastFurnaceRecipes.findRecipeQuery()
                .items(stainlessDust, gregtech.api.util.GTUtility.getIntegratedCircuit(11))
                .fluids(Materials.Oxygen.getGas(1_000))
                .find(),
            "stainless EBF oxygen");

        ItemStack alloyDust = GTOreDictUnificator.get(OrePrefixes.dust, Materials.NaquadahAlloy, 1);
        assertNotNull(
            RecipeMaps.mixerRecipes.findRecipeQuery()
                .items(
                    GTOreDictUnificator.get(OrePrefixes.dust, Materials.Naquadah, 2),
                    GTOreDictUnificator.get(OrePrefixes.dust, Materials.Trinium, 1),
                    GTOreDictUnificator.get(OrePrefixes.dust, Materials.Carbon, 1),
                    gregtech.api.util.GTUtility.getIntegratedCircuit(2))
                .find(),
            "naquadah alloy mixer");
        assertNotNull(
            RecipeMaps.blastFurnaceRecipes.findRecipeQuery()
                .items(alloyDust, gregtech.api.util.GTUtility.getIntegratedCircuit(11))
                .find(),
            "naquadah alloy EBF");
        assertNotNull(
            RecipeMaps.vacuumFreezerRecipes.findRecipeQuery()
                .items(GTOreDictUnificator.get(OrePrefixes.ingotHot, Materials.NaquadahAlloy, 1))
                .find(),
            "naquadah alloy VF");

        for (Materials material : new Materials[] { Materials.Osmium, Materials.Iridium, Materials.TungstenSteel,
            Materials.TPV, Materials.HSSG, Materials.Nichrome }) {
            ItemStack dust = GTOreDictUnificator.get(OrePrefixes.dust, material, 1);
            ItemStack hot = GTOreDictUnificator.get(OrePrefixes.ingotHot, material, 1);
            assertNotNull(
                RecipeMaps.blastFurnaceRecipes.findRecipeQuery()
                    .items(dust, gregtech.api.util.GTUtility.getIntegratedCircuit(11))
                    .find(),
                material.getName() + " EBF");
            assertNotNull(
                RecipeMaps.vacuumFreezerRecipes.findRecipeQuery()
                    .items(hot)
                    .find(),
                material.getName() + " VF");
        }

        assertFalse(IISProgression.isDisabled(ItemList.UV_Coil.get(1)), "UV coil");
        assertFalse(IISProgression.isDisabled(ItemList.Large_Fluid_Cell_Osmium.get(1)), "osmium cell");
        assertFalse(IISProgression.isDisabled(ItemList.Large_Fluid_Cell_Iridium.get(1)), "iridium cell");
        assertFalse(IISProgression.isDisabled(ItemList.Field_Generator_ZPM.get(1)), "ZPM field gen");
        assertFalse(IISProgression.isDisabled(ItemList.Field_Generator_UV.get(1)), "UV field gen");
    }

    @Test
    void exportRetainedContentWithDependencyReasons() throws Exception {
        var lines = new ArrayList<String>();
        lines.add("resource\treason");
        IISContentPolicy.retainedContent()
            .entrySet()
            .stream()
            .sorted(Comparator.comparing(e -> e.getKey()))
            .forEach(entry -> lines.add(entry.getKey() + "\t" + entry.getValue()));
        Files.write(Path.of("../../scratch/iis-retained-content.tsv"), lines, StandardCharsets.UTF_8);
        Files.write(
            Path.of("../../scratch/iis-unresolved-replacements.txt"),
            IISContentPolicy.unresolvedReplacements()
                .stream()
                .sorted()
                .toList(),
            StandardCharsets.UTF_8);
        Files.write(
            Path.of("../../scratch/iis-missing-dependencies.txt"),
            IISContentPolicy.missingDependencies()
                .entrySet()
                .stream()
                .map(e -> e.getKey() + "\t" + e.getValue())
                .toList(),
            StandardCharsets.UTF_8);
        assertTrue(lines.size() > 500);
    }
}
