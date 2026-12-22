package gregtech.common.iis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;

import org.junit.jupiter.api.Test;

import gregtech.api.enums.Mods;
import gregtech.api.enums.TierEU;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTUtility;
import gregtech.common.items.IDMetaTool01;
import gregtech.common.items.MetaGeneratedTool01;
import gregtech.common.tileentities.machines.multi.MTEAirFilter1;

class IISMassProductionTest {

    @Test
    void retainedControllersAndPartsHaveForwardRecipes() {
        if (Mods.NewHorizonsCoreMod.isModLoaded()) return;
        List<ItemStack> outputs = new ArrayList<>();
        for (IRecipe recipe : CraftingManager.getInstance().getRecipeList()) {
            if (recipe.getRecipeOutput() != null) outputs.add(recipe.getRecipeOutput());
        }
        for (var map : List.of(RecipeMaps.assemblerRecipes, RecipeMaps.cannerRecipes)) {
            for (var recipe : map.getAllRecipes()) {
                if (recipe.mEnabled && !recipe.mFakeRecipe) java.util.Collections.addAll(outputs, recipe.mOutputs);
            }
        }
        for (var stack : IISMassProduction.components()) {
            assertFalse(IISProgression.isDisabled(stack), stack::toString);
            if (GTUtility.areStacksEqual(stack, IISMassProduction.dirtyFilter())) continue;
            assertTrue(outputs.stream().anyMatch(o -> GTUtility.areStacksEqual(o, stack, true)), stack::toString);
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
