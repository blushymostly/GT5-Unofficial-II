package gregtech.common.iis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;

import org.junit.jupiter.api.Test;

import bartworks.system.material.WerkstoffLoader;
import goodgenerator.items.GGMaterial;
import gregtech.api.GregTechAPI;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Mods;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.TierEU;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.GTUtility;
import gregtech.common.items.IDMetaTool01;
import gregtech.common.items.MetaGeneratedTool01;
import gregtech.common.tileentities.machines.multi.MTEAirFilter1;
import gtPlusPlus.core.material.MaterialsAlloy;

class IISMassProductionTest {

    @Test
    void rareEarthSeparationAndAlloySmelting() {
        for (var material : List.of(Materials.Lanthanum, Materials.Cerium, Materials.Praseodymium, Materials.Neodymium,
            Materials.Gadolinium, Materials.Terbium, Materials.Dysprosium, Materials.Holmium, Materials.Erbium,
            Materials.Thulium, Materials.Ytterbium, Materials.Lutetium)) {
            assertTrue(converts(RecipeMaps.centrifugeRecipes, Materials.RareEarth.getDust(1), material.getDustSmall(1)),
                material.toString());
        }
        assertTrue(converts(RecipeMaps.mixerRecipes, Materials.RedstoneAlloy.getDust(1), Materials.PulsatingIron.getDust(3)));
        for (var material : List.of(Materials.PulsatingIron, Materials.ConductiveIron, Materials.ElectricalSteel,
            Materials.DarkSteel, Materials.EndSteel, Materials.Soularium, Materials.EnergeticAlloy,
            Materials.DamascusSteel, Materials.VanadiumSteel, Materials.Ytterbium)) {
            assertTrue(converts(RecipeMaps.blastFurnaceRecipes, material.getDust(1), material.getIngots(1)),
                material.toString());
        }
        for (var material : List.of(Materials.VibrantAlloy, Materials.EnderiumBase, Materials.Enderium, Materials.Thulium)) {
            var hot = GTOreDictUnificator.get(OrePrefixes.ingotHot, material, 1);
            assertTrue(converts(RecipeMaps.blastFurnaceRecipes, material.getDust(1), hot), material.toString());
            assertTrue(converts(RecipeMaps.vacuumFreezerRecipes, hot, material.getIngots(1)), material.toString());
        }
    }

    private static boolean converts(RecipeMap<?> map, ItemStack input, ItemStack output) {
        return map.getAllRecipes().stream().anyMatch(r -> r.mEnabled && !r.mFakeRecipe
            && java.util.Arrays.stream(r.mInputs).anyMatch(i -> GTUtility.areStacksEqual(i, input, true))
            && java.util.Arrays.stream(r.mOutputs).anyMatch(o -> GTUtility.areStacksEqual(o, output, true)));
    }

    private static void checkMetal(List<String> missing, ItemStack dust, ItemStack hot, ItemStack ingot,
        ItemStack plate) {
        if (hot != null) {
            if (!converts(RecipeMaps.blastFurnaceRecipes, dust, hot)) missing.add("blast " + dust);
            if (!converts(RecipeMaps.vacuumFreezerRecipes, hot, ingot)) missing.add("cool " + hot);
        } else if (!GTUtility.areStacksEqual(FurnaceRecipes.smelting().getSmeltingResult(dust), ingot, true)
            && !converts(RecipeMaps.alloySmelterRecipes, dust, ingot)) {
            missing.add("smelt " + dust);
        }
        if (!converts(RecipeMaps.benderRecipes, ingot, plate)) missing.add("roll " + ingot);
    }

    @Test
    void legacyFurnaceAndConcreteRecipes() {
        if (Mods.NewHorizonsCoreMod.isModLoaded()) return;
        for (var prefix : List.of(OrePrefixes.dust, OrePrefixes.ingot)) {
            var copper = GTOreDictUnificator.get(prefix, Materials.Copper, 1);
            assertTrue(RecipeMaps.blastFurnaceRecipes.getAllRecipes().stream().anyMatch(r ->
                r.mEnabled && !r.mFakeRecipe && r.mEUt == 120 && r.mDuration == 500 && r.mSpecialValue == 1200
                    && r.mFluidInputs.length == 1 && r.mFluidInputs[0].isFluidStackIdentical(Materials.Oxygen.getGas(1000))
                    && GTUtility.areStacksEqual(r.mInputs[0], copper, true)
                    && GTUtility.areStacksEqual(r.mOutputs[0], Materials.AnnealedCopper.getIngots(1), true)));
        }
        for (var metal : List.of(Materials.BlackSteel, Materials.RedSteel, Materials.BlueSteel, Materials.Osmium)) {
            int heat = metal == Materials.BlackSteel ? 1200 : metal == Materials.RedSteel ? 1300
                : metal == Materials.BlueSteel ? 1400 : 3306;
            var target = GTOreDictUnificator.get(metal == Materials.Osmium ? OrePrefixes.ingotHot : OrePrefixes.ingot,
                metal, 1);
            assertTrue(RecipeMaps.blastFurnaceRecipes.getAllRecipes().stream().anyMatch(r ->
                r.mEnabled && !r.mFakeRecipe && r.mEUt == 120 && r.mSpecialValue == heat && r.mFluidInputs.length == 0
                    && GTUtility.areStacksEqual(r.mInputs[0], metal.getDust(1), true)
                    && GTUtility.areStacksEqual(r.mOutputs[0], target, true)), metal::toString);
        }
        for (int meta : new int[] { 0, 8 }) {
            assertTrue(converts(RecipeMaps.hammerRecipes, new ItemStack(GregTechAPI.sBlockConcretes, 1, meta),
                new ItemStack(GregTechAPI.sBlockConcretes, 1, meta + 1)));
        }
    }

    @Test
    void alloysStartFromRawMaterials() {
        var missing = new ArrayList<String>();
        for (var alloy : IISIndustrialAlloys.ALLOYS) {
            var dust = alloy.getDust(1);
            if (!IISMassProduction.produces(RecipeMaps.mixerRecipes, dust)) missing.add("mix " + dust);
            if (alloy == MaterialsAlloy.EGLIN_STEEL_BASE) continue;
            checkMetal(missing, dust, alloy.requiresBlastFurnace() ? alloy.getHotIngot(1) : null,
                alloy.getIngot(1), alloy.getPlate(1));
        }
        for (var metal : IISIndustrialAlloys.METALS) {
            var dust = metal.get(OrePrefixes.dust, 1);
            if (metal != WerkstoffLoader.Zirconium && metal != WerkstoffLoader.Ruthenium
                && metal != WerkstoffLoader.Rhodium && metal != GGMaterial.marCeM200
                && !IISMassProduction.produces(RecipeMaps.mixerRecipes, dust)) missing.add("mix " + dust);
            if (metal == GGMaterial.marCeM200) dust = GGMaterial.marM200.get(OrePrefixes.ingot, 1);
            checkMetal(missing, dust, metal.get(OrePrefixes.ingotHot, 1), metal.get(OrePrefixes.ingot, 1),
                metal.get(OrePrefixes.plate, 1));
        }
        assertTrue(missing.isEmpty(), missing::toString);
    }

    @Test
    void retainedControllersAndPartsHaveForwardRecipes() {
        if (Mods.NewHorizonsCoreMod.isModLoaded()) return;
        List<ItemStack> outputs = new ArrayList<>();
        for (IRecipe recipe : CraftingManager.getInstance().getRecipeList()) {
            if (recipe.getRecipeOutput() != null) outputs.add(recipe.getRecipeOutput());
        }
        for (var map : gregtech.api.recipe.RecipeMap.ALL_RECIPE_MAPS.values()) {
            for (var recipe : map.getAllRecipes()) {
                if (recipe.mEnabled && !recipe.mFakeRecipe) java.util.Collections.addAll(outputs, recipe.mOutputs);
            }
        }
        var expansion = new ArrayList<>(IISMassProduction.expansionParts());
        expansion.add(ItemList.Laser_Plate.get(1));
        expansion.add(tectech.thing.CustomItemList.eM_dynamoTunnel1_IV.get(1));
        expansion.addAll(List.of(MaterialsAlloy.TANTALLOY_60.getGear(1), MaterialsAlloy.MARAGING250.getPlate(1),
            MaterialsAlloy.MARAGING300.getPlate(1), MaterialsAlloy.NITINOL_60.getPlate(1),
            MaterialsAlloy.NITINOL_60.getFrameBox(1), MaterialsAlloy.STELLITE.getPlate(1),
            MaterialsAlloy.STELLITE.getRotor(1), MaterialsAlloy.TUNGSTEN_TITANIUM_CARBIDE.getPlate(1),
            MaterialsAlloy.TUNGSTEN_TITANIUM_CARBIDE.getGear(1)));
        var missing = expansion.stream()
            .filter(s -> IISProgression.isDisabled(s) || outputs.stream().noneMatch(o -> GTUtility.areStacksEqual(o, s, true)))
            .toList();
        assertTrue(missing.isEmpty(), missing::toString);
        for (var stack : IISMassProduction.components()) {
            assertFalse(IISProgression.isDisabled(stack), stack::toString);
            if (GTUtility.areStacksEqual(stack, IISMassProduction.dirtyFilter())) continue;
            assertTrue(outputs.stream().anyMatch(o -> GTUtility.areStacksEqual(o, stack, true)), stack::toString);
        }
    }

    @Test
    void massProcessingHasManufacturingRoutes() {
        if (Mods.NewHorizonsCoreMod.isModLoaded()) return;
        var pending = IISMassProcessing.parts();
        var blocked = pending.stream().filter(IISProgression::isDisabled).toList();
        List<ItemStack> outputs = new ArrayList<>();
        for (IRecipe recipe : CraftingManager.getInstance().getRecipeList()) {
            if (recipe.getRecipeOutput() != null) outputs.add(recipe.getRecipeOutput());
        }
        for (var map : gregtech.api.recipe.RecipeMap.ALL_RECIPE_MAPS.values()) {
            if (map == IISRecipeMaps.DISASSEMBLER) continue;
            for (var recipe : map.getAllRecipes()) {
                if (recipe.mEnabled && !recipe.mFakeRecipe) java.util.Collections.addAll(outputs, recipe.mOutputs);
            }
        }
        for (var recipe : gregtech.api.util.GTRecipe.RecipeAssemblyLine.sAssemblylineRecipes) {
            outputs.add(recipe.mOutput);
        }
        pending.removeIf(stack -> outputs.stream().anyMatch(o -> GTUtility.areStacksEqual(o, stack, true)));
        assertTrue(pending.isEmpty() && blocked.isEmpty(), () -> "Missing " + pending + ", blocked " + blocked);
    }

    @Test
    void controllerResearchUsesTheCorrectMachineAndScanTime() {
        if (Mods.NewHorizonsCoreMod.isModLoaded()) return;
        // Output, scanner sample, seconds, total number of ingredients.
        for (int[] spec : new int[][] {
            { 15515, 1169, 60, 8 }, { 15516, 31021, 60, 8 }, { 15517, 1000, 140, 11 },
            { 15518, 1002, 140, 11 }, { 15564, 395, 150, 12 }, { 31150, 963, 140, 11 },
            { 1033, 15512, 60, 12 }, { 31050, 485, 150, 12 }
        }) {
            var recipes = gregtech.api.util.GTRecipe.RecipeAssemblyLine.sAssemblylineRecipes.stream()
                .filter(r -> r.mOutput.getItem() == ItemList.Hull_IV.getItem() && r.mOutput.getItemDamage() == spec[0])
                .toList();
            assertEquals(1, recipes.size(), "Controller " + spec[0]);
            var recipe = recipes.get(0);
            assertEquals(spec[1], recipe.mResearchItem.getItemDamage());
            assertEquals(spec[2] * 20, recipe.mResearchTime);
            assertEquals(spec[3], recipe.mInputs.length);
            assertFalse(java.util.Arrays.asList(recipe.mInputs).contains(null));
        }
    }

    @Test
    void reinforcedWoodenCasingMatchesHorizonsCore() {
        if (Mods.NewHorizonsCoreMod.isModLoaded()) return;
        var recipes = RecipeMaps.assemblerRecipes.getAllRecipes().stream()
            .filter(r -> r.mEnabled && !r.mFakeRecipe && r.mOutputs.length == 1
                && ItemList.Casing_Reinforced_Wood.isStackEqual(r.mOutputs[0], false, true))
            .toList();
        assertEquals(1, recipes.size());
        var recipe = recipes.get(0);
        assertEquals(50, recipe.mDuration);
        assertEquals(15, recipe.mEUt);
        assertEquals(1, recipe.mOutputs[0].stackSize);
        assertEquals(0, recipe.mFluidInputs.length);
        assertEquals(2, recipe.mInputs.length);
        var plates = gregtech.api.util.GTOreDictUnificator.get(
            gregtech.api.enums.OrePrefixes.plate, gregtech.api.enums.Materials.WoodSealed, 6);
        var frame = gregtech.api.util.GTOreDictUnificator.get(
            gregtech.api.enums.OrePrefixes.frameGt, gregtech.api.enums.Materials.StainlessSteel, 1);
        for (var input : List.of(plates, frame)) {
            assertTrue(java.util.Arrays.stream(recipe.mInputs)
                .anyMatch(stack -> GTUtility.areStacksEqual(stack, input, true) && stack.stackSize == input.stackSize));
        }
    }

    @Test
    void structuralRecipesHaveConcreteInputs() {
        if (Mods.NewHorizonsCoreMod.isModLoaded()) return;
        var parts = IISMassProcessing.parts();
        parts.addAll(IISMassProduction.components());
        for (var map : List.of(RecipeMaps.assemblerRecipes,
            goodgenerator.api.recipe.GoodGeneratorRecipeMaps.preciseAssemblerRecipes)) {
            for (var recipe : map.getAllRecipes()) {
                if (!recipe.mEnabled || recipe.mFakeRecipe || recipe.mOutputs.length != 1) continue;
                var output = recipe.mOutputs[0];
                if (parts.stream().noneMatch(part -> GTUtility.areStacksEqual(output, part, true))) continue;
                assertTrue(recipe.mInputs.length > 0, output::toString);
                for (var input : recipe.mInputs) {
                    assertTrue(input != null && input.getItem() != null, output::toString);
                }
                for (var fluid : recipe.mFluidInputs) {
                    assertTrue(fluid != null && fluid.getFluid() != null, output::toString);
                }
            }
        }
    }

    @Test
    void ordinarySmallRotorsWorkAtLowVoltage() {
        if (Mods.NewHorizonsCoreMod.isModLoaded()) return;
        var filter = new MTEAirFilter1("test.filter");
        int count = 0;
        for (var recipe : RecipeMaps.assemblerRecipes.getAllRecipes()) {
            if (recipe.mEUt != TierEU.RECIPE_LV || recipe.mDuration != 320 || recipe.mOutputs.length != 1) continue;
            var output = recipe.mOutputs[0];
            if (output == null || output.getItem() != MetaGeneratedTool01.INSTANCE
                || output.getItemDamage() != IDMetaTool01.TURBINE_SMALL.ID) continue;
            assertTrue(filter.isCorrectMachinePart(output));
            count++;
        }
        assertEquals(3, count);
        assertEquals(4, RecipeMaps.centrifugeRecipes.getAllRecipes().stream()
            .filter(r -> r.mInputs.length > 0 && GTUtility.areStacksEqual(r.mInputs[0], IISMassProduction.dirtyFilter()))
            .count());
    }
}
