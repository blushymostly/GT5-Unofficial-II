package gregtech.test;

import static gregtech.api.util.GTRecipeBuilder.WILDCARD;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;

import org.junit.jupiter.api.Test;

import gregtech.api.enums.Mods;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTUtility;

class IISQuantumSuitTest {

    @Test
    void quantumSuitPiecesHaveAssemblyLineRecipesAndNoCraftingTablePath() {
        assertTrue(Mods.IndustrialCraft2.isModLoaded());
        for (String piece : new String[] { "quantumHelmet", "quantumBodyarmor", "quantumLeggings", "quantumBoots" }) {
            ItemStack output = GTModHandler.getIC2Item(piece, 1L, WILDCARD);
            assertTrue(hasAssemblyLineRecipe(output), "Missing AL recipe for " + piece);
            assertFalse(hasCraftingRecipe(output), "IC2 crafting recipe must stay banned for " + piece);
        }
    }

    @Test
    void graviChestPlateUsesQuantumBodyarmorUpgradeWhenGraviSuitePresent() {
        if (!Mods.GraviSuite.isModLoaded()) return;
        ItemStack gravi = GTModHandler.getModItem(Mods.GraviSuite.ID, "graviChestPlate", 1, WILDCARD);
        assertTrue(hasCraftingRecipe(gravi), "GraviChestPlate must have the IIS crafting upgrade");
        assertTrue(
            hasCraftingRecipeUsing(gravi, GTModHandler.getIC2Item("quantumBodyarmor", 1L, WILDCARD)),
            "GraviChestPlate must consume QuantumSuit Bodyarmor");
    }

    private static boolean hasAssemblyLineRecipe(ItemStack output) {
        for (GTRecipe.RecipeAssemblyLine recipe : GTRecipe.RecipeAssemblyLine.sAssemblylineRecipes) {
            if (GTUtility.areStacksEqual(recipe.mOutput, output, true)) return true;
        }
        return false;
    }

    private static boolean hasCraftingRecipe(ItemStack output) {
        for (Object entry : CraftingManager.getInstance()
            .getRecipeList()) {
            IRecipe recipe = (IRecipe) entry;
            if (GTUtility.areStacksEqual(recipe.getRecipeOutput(), output, true)) return true;
        }
        return false;
    }

    private static boolean hasCraftingRecipeUsing(ItemStack output, ItemStack requiredInput) {
        List<IRecipe> matches = new ArrayList<>();
        for (Object entry : CraftingManager.getInstance()
            .getRecipeList()) {
            IRecipe recipe = (IRecipe) entry;
            if (GTUtility.areStacksEqual(recipe.getRecipeOutput(), output, true)) matches.add(recipe);
        }
        for (IRecipe recipe : matches) {
            Object[] inputs;
            if (recipe instanceof net.minecraft.item.crafting.ShapedRecipes shaped) inputs = shaped.recipeItems;
            else if (recipe instanceof net.minecraftforge.oredict.ShapedOreRecipe shaped) inputs = shaped.getInput();
            else continue;
            for (Object input : inputs) {
                if (input instanceof ItemStack stack && GTUtility.areStacksEqual(stack, requiredInput, true)) {
                    return true;
                }
                if (input instanceof List<?>list) {
                    for (Object entry : list) {
                        if (entry instanceof ItemStack stack && GTUtility.areStacksEqual(stack, requiredInput, true)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }
}
