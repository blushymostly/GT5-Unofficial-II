package gregtech.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.oredict.OreDictionary;

import org.junit.jupiter.api.Test;

import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Mods;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.common.iis.IISCokeOvenItems;
import gregtech.common.items.IDMetaTool01;
import gregtech.common.items.MetaGeneratedTool01;

class IISFurnaceCraftingTest {

    @Test
    void woodenFormCraftsFromKnifeAndPlank() {
        InventoryCrafting grid = emptyGrid();
        grid.setInventorySlotContents(
            0,
            MetaGeneratedTool01.INSTANCE
                .getToolWithStats(IDMetaTool01.KNIFE.ID, 1, Materials.Flint, Materials.Flint, null));
        grid.setInventorySlotContents(3, new ItemStack(Blocks.planks));
        ItemStack result = CraftingManager.getInstance()
            .findMatchingRecipe(grid, null);
        assertNotNull(result, "Wooden Form (Brick) recipe missing");
        assertSame(IISCokeOvenItems.woodenBrickForm, result.getItem());
        assertEquals(1, result.stackSize);
        assertFalse(
            OreDictionary.getOres("craftingToolKnife")
                .isEmpty(),
            "craftingToolKnife ore dict is empty");
        assertFalse(
            OreDictionary.getOres("plankWood")
                .isEmpty(),
            "plankWood ore dict is empty");

        InventoryCrafting bowls = emptyGrid();
        bowls.setInventorySlotContents(
            0,
            MetaGeneratedTool01.INSTANCE
                .getToolWithStats(IDMetaTool01.KNIFE.ID, 1, Materials.Flint, Materials.Flint, null));
        bowls.setInventorySlotContents(1, new ItemStack(Blocks.planks));
        ItemStack bowl = CraftingManager.getInstance()
            .findMatchingRecipe(bowls, null);
        assertNotNull(bowl, "Knife-beside-plank bowl recipe missing");
        assertSame(Items.bowl, bowl.getItem());
    }

    @Test
    void cokeOvenCraftsAreUnique() {
        assertEquals(1, countCraftingOutputs(IISCokeOvenItems.woodenForm(1)), "duplicate wooden form recipes");
        assertEquals(2, countCraftingOutputs(IISCokeOvenItems.unfired(3)), "clay dust and clay ball molds");
        assertEquals(1, countCraftingOutputs(ItemList.CokeOvenCasing.get(1)), "duplicate coke oven casing recipes");
        assertEquals(1, countCraftingOutputs(ItemList.CokeOvenController.get(1)), "duplicate coke oven controller recipes");
        int furnace = 0;
        for (var entry : FurnaceRecipes.smelting()
            .getSmeltingList()
            .entrySet()) {
            if (entry.getValue() != null && IISCokeOvenItems.cokeOvenBrick == entry.getValue()
                .getItem()) {
                furnace++;
            }
        }
        assertEquals(1, furnace, "duplicate coke oven brick furnace recipes");
    }

    @Test
    void clayDustAcceptsUsedForm() {
        checkForm(GTOreDictUnificator.get(OrePrefixes.dust, Materials.Clay, 1));
    }

    @Test
    void clayBallsAcceptUsedForm() {
        checkForm(new ItemStack(Items.clay_ball));
    }

    private static InventoryCrafting emptyGrid() {
        return new InventoryCrafting(new Container() {

            @Override
            public boolean canInteractWith(EntityPlayer player) {
                return true;
            }
        }, 3, 3);
    }

    private static void checkForm(ItemStack clay) {
        InventoryCrafting grid = emptyGrid();
        for (int i = 0; i < 9; i++) {
            grid.setInventorySlotContents(i, i < 3 ? clay.copy() : new ItemStack(Blocks.sand));
        }
        ItemStack form = IISCokeOvenItems.woodenForm(1);
        for (int damage = 0; damage < 300; damage++) {
            assertNotNull(form);
            assertEquals(damage, form.getItemDamage());
            grid.setInventorySlotContents(4, form);
            ItemStack result = CraftingManager.getInstance()
                .findMatchingRecipe(grid, null);
            assertNotNull(result, "Missing coke brick craft at damage " + damage);
            assertSame(IISCokeOvenItems.unfiredCokeOvenBrick, result.getItem());
            assertEquals(3, result.stackSize);
            form = form.getItem()
                .getContainerItem(form);
        }
        assertNull(form);
    }

    @Test
    void bronzeFurnaceRequiresPlatedBricksAndBlastFurnaces() {
        InventoryCrafting grid = emptyGrid();
        grid.setInventorySlotContents(
            4,
            MetaGeneratedTool01.INSTANCE
                .getToolWithStats(IDMetaTool01.WRENCH.ID, 1, Materials.Bronze, Materials.Bronze, null));
        ItemStack plate = GTOreDictUnificator.get(OrePrefixes.plate, Materials.Bronze, 1);
        ItemStack casing = ItemList.Casing_BronzePlatedBricks.get(1);
        assertFalse(craftsBronzeFurnace(grid, plate, new ItemStack(Blocks.furnace)));
        assertFalse(craftsBronzeFurnace(grid, casing, new ItemStack(Blocks.furnace)));
        if (Mods.EtFuturumRequiem.isModLoaded()) {
            ItemStack blast = GTModHandler.getModItem(Mods.EtFuturumRequiem.ID, "blast_furnace", 1);
            assertNotNull(blast);
            assertFalse(craftsBronzeFurnace(grid, plate, blast));
            assertTrue(craftsBronzeFurnace(grid, casing, blast));
        }
    }

    private static boolean craftsBronzeFurnace(InventoryCrafting grid, ItemStack corner, ItemStack furnace) {
        for (int i = 0; i < 9; i++) {
            if (i != 4) grid.setInventorySlotContents(i, i % 2 == 0 ? corner.copy() : furnace.copy());
        }
        ItemStack result = CraftingManager.getInstance()
            .findMatchingRecipe(grid, null);
        return result != null && ItemList.Machine_Bronze_BlastFurnace.isStackEqual(result);
    }

    private static int countCraftingOutputs(ItemStack output) {
        int count = 0;
        List<IRecipe> recipes = new ArrayList<>(
            CraftingManager.getInstance()
                .getRecipeList());
        for (IRecipe recipe : recipes) {
            ItemStack recipeOutput = recipe.getRecipeOutput();
            if (recipeOutput != null && recipeOutput.getItem() == output.getItem()
                && recipeOutput.getItemDamage() == output.getItemDamage()
                && recipeOutput.stackSize == output.stackSize) {
                count++;
            }
        }
        return count;
    }
}
