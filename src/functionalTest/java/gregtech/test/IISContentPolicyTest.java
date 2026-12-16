package gregtech.test;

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

import org.junit.jupiter.api.Test;

import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.common.iis.IISContentPolicy;
import gregtech.common.iis.IISProgression;

class IISContentPolicyTest {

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
