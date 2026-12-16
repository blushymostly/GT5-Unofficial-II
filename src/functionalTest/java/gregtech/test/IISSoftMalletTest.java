package gregtech.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;

import org.junit.jupiter.api.Test;

import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.items.MetaGeneratedTool;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.common.iis.IISContentPolicy;
import gregtech.common.iis.IISProgression;
import gregtech.common.items.IDMetaTool01;
import gregtech.common.items.MetaGeneratedTool01;

class IISSoftMalletTest {

    @Test
    void originalSoftMalletFamilyRemainsEnabled() {
        ItemStack mallet = MetaGeneratedTool01.INSTANCE
            .getToolWithStats(IDMetaTool01.SOFTMALLET.ID, 1, Materials.Wood, Materials.Wood, null);
        assertFalse(IISContentPolicy.isDisabled(mallet), "Original IIS soft hammer is the modern soft mallet");
        assertFalse(IISProgression.isDisabled(mallet));
    }

    @Test
    void woodenAndRubberMalletsCanBeCrafted() {
        for (int wood = 0; wood < 6; wood++) {
            assertMalletRecipe(new ItemStack(Blocks.planks, 1, wood), Materials.Wood);
        }
        assertMalletRecipe(GTOreDictUnificator.get(OrePrefixes.ingot, Materials.Rubber, 1), Materials.Rubber);
    }

    private static void assertMalletRecipe(ItemStack head, Materials expected) {
        assertNotNull(head);
        InventoryCrafting grid = malletGrid(head);
        ItemStack result = CraftingManager.getInstance()
            .findMatchingRecipe(grid, null);
        assertNotNull(result, "Missing Soft Mallet recipe for " + expected);
        assertTrue(isSoftMallet(result));
        assertEquals(expected, MetaGeneratedTool.getPrimaryMaterial(result));
        assertEquals(Materials.Wood, MetaGeneratedTool.getSecondaryMaterial(result));
    }

    private static InventoryCrafting malletGrid(ItemStack head) {
        InventoryCrafting grid = new InventoryCrafting(new Container() {

            @Override
            public boolean canInteractWith(net.minecraft.entity.player.EntityPlayer player) {
                return true;
            }
        }, 3, 3);
        for (int row = 0; row < 3; row++) {
            grid.setInventorySlotContents(row * 3, head.copy());
            grid.setInventorySlotContents(row * 3 + 1, head.copy());
        }
        grid.setInventorySlotContents(5, new ItemStack(Items.stick));
        return grid;
    }

    @Test
    void woodenMalletHasOnlyOneMatchingPlankRecipe() {
        InventoryCrafting grid = malletGrid(new ItemStack(Blocks.planks));
        long matching = CraftingManager.getInstance()
            .getRecipeList()
            .stream()
            .filter(recipe -> isSoftMallet(recipe.getRecipeOutput()) && recipe.matches(grid, null))
            .count();
        assertEquals(1, matching, "Duplicate Soft Mallet recipes from wooden planks");
    }

    @Test
    void steeleafIsExcludedFromIisMaterials() {
        assertTrue(IISContentPolicy.isDisabledMaterial(Materials.Steeleaf));
        ItemStack ingot = GTOreDictUnificator.get(OrePrefixes.ingot, Materials.Steeleaf, 1);
        assertNotNull(ingot);
        assertTrue(IISProgression.isDisabled(ingot));
    }

    @Test
    void steeleafMalletAndItsRecipesAreExcluded() {
        ItemStack mallet = MetaGeneratedTool01.INSTANCE
            .getToolWithStats(IDMetaTool01.SOFTMALLET.ID, 1, Materials.Steeleaf, Materials.Wood, null);
        assertTrue(IISContentPolicy.isDisabled(mallet), "Steeleaf tool material must be excluded");
        ItemStack handle = MetaGeneratedTool01.INSTANCE
            .getToolWithStats(IDMetaTool01.SOFTMALLET.ID, 1, Materials.Wood, Materials.Steeleaf, null);
        assertTrue(IISContentPolicy.isDisabled(handle), "Steeleaf handle material must be excluded");
        assertFalse(
            CraftingManager.getInstance()
                .getRecipeList()
                .stream()
                .map(IRecipe::getRecipeOutput)
                .anyMatch(
                    stack -> isSoftMallet(stack) && MetaGeneratedTool.getPrimaryMaterial(stack) == Materials.Steeleaf),
            "Steeleaf Soft Mallet crafting recipes must be removed");
    }

    @Test
    void softMalletHasCraftingRecipes() {
        assertTrue(
            CraftingManager.getInstance()
                .getRecipeList()
                .stream()
                .map(IRecipe::getRecipeOutput)
                .anyMatch(IISSoftMalletTest::isSoftMallet),
            "No Soft Mallet crafting recipes registered");
    }

    private static boolean isSoftMallet(ItemStack stack) {
        return stack != null && stack.getItem() == MetaGeneratedTool01.INSTANCE
            && stack.getItemDamage() == IDMetaTool01.SOFTMALLET.ID;
    }
}
