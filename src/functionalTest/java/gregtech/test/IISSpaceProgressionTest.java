package gregtech.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

import gregtech.api.enums.ItemList;
import gregtech.api.enums.Mods;
import gregtech.api.enums.OreMixes;
import gregtech.api.enums.SmallOres;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTUtility;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;

class IISSpaceProgressionTest {

    @Test
    void nasaWorkbenchHasAllCargoLayouts() {
        if (!Mods.GalacticraftMars.isModLoaded() || Mods.NewHorizonsCoreMod.isModLoaded()) return;
        for (var recipes : Arrays.asList(
            GalacticraftRegistry.getRocketT1Recipes(),
            GalacticraftRegistry.getRocketT2Recipes(),
            GalacticraftRegistry.getRocketT3Recipes())) {
            assertEquals(8, recipes.size());
            var cargo = new int[4];
            for (var recipe : recipes) {
                int slots = recipe.getRecipeInput()
                    .size();
                int chests = 0;
                for (int i = slots - 2; i <= slots; i++) {
                    if (recipe.getRecipeInput()
                        .get(i) != null) chests++;
                }
                assertEquals(chests, recipe.getRecipeOutput().getItemDamage());
                cargo[chests]++;
            }
            assertTrue(Arrays.equals(cargo, new int[] { 1, 3, 3, 1 }));
        }
    }

    @Test
    void restoredProfilesAreRegistered() {
        assertEquals(
            20,
            Arrays.stream(OreMixes.VALUES)
                .filter(m -> m.oreMixBuilder.oreMixName.startsWith("ore.mix.iis."))
                .count());
        assertEquals(
            24,
            Arrays.stream(SmallOres.values())
                .filter(m -> m.smallOreBuilder.smallOreName.startsWith("ore.small.iis."))
                .count());
    }

    @Test
    void bothRocketFuelCellOrientationsSurviveFiltering() {
        var recipes = RecipeMaps.mixerRecipes.getAllRecipes()
            .stream()
            .filter(r -> r.mFluidOutputs.length == 1 && r.mFluidOutputs[0].getFluid()
                .getName()
                .equals("rocket_fuel"))
            .toList();
        assertEquals(2, recipes.size());
        for (var recipe : recipes) {
            assertEquals(60, recipe.mDuration);
            assertEquals(16, recipe.mEUt);
            assertEquals(1000, recipe.mFluidInputs[0].amount);
            assertEquals(2000, recipe.mFluidOutputs[0].amount);
        }
    }

    @Test
    void heavyDutyAssemblersRequireEveryComponent() {
        if (!Mods.GalacticraftMars.isModLoaded()) return;
        var tiers = new ItemList[] { ItemList.Ingot_Heavy1, ItemList.Ingot_Heavy2, ItemList.Ingot_Heavy3 };
        for (var item : tiers) {
            var recipes = RecipeMaps.assemblerRecipes.getAllRecipes()
                .stream()
                .filter(r -> GTUtility.areStacksEqual(item.get(1), r.mOutputs[0]))
                .toList();
            assertEquals(1, recipes.size());
            var recipe = recipes.get(0);
            assertEquals(300, recipe.mDuration);
            assertEquals(72, recipe.mFluidInputs[0].amount);
            assertEquals(item == ItemList.Ingot_Heavy1 ? 3 : 2, recipe.mInputs.length);
            if (item != ItemList.Ingot_Heavy1) {
                assertEquals(item == ItemList.Ingot_Heavy2 ? 2 : 4, recipe.mInputs[1].stackSize);
            }
            assertTrue(Arrays.stream(recipe.mInputs).allMatch(input -> input != null && input.stackSize > 0));
        }
    }
}
