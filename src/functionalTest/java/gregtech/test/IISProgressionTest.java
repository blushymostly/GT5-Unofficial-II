package gregtech.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.Test;

import gregtech.api.GregTechAPI;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.VoltageIndex;
import gregtech.api.metatileentity.implementations.MTETieredMachineBlock;
import gregtech.api.metatileentity.implementations.MTETransformer;
import gregtech.api.recipe.RecipeMap;
import gregtech.common.iis.IISProgression;

class IISProgressionTest {

    @Test
    void recipeIngredientWithoutAnItemDoesNotCrashProgressionCleanup() {
        ItemStack missingItem = new ItemStack((net.minecraft.item.Item) null, 1, 0);
        var recipe = new net.minecraft.item.crafting.ShapedRecipes(
            1,
            1,
            new ItemStack[] { missingItem },
            new ItemStack(net.minecraft.init.Items.apple));
        assertFalse(IISProgression.isDisabled(recipe));
        var missingOutput = new net.minecraft.item.crafting.ShapedRecipes(
            1,
            1,
            new ItemStack[] { new ItemStack(net.minecraft.init.Items.apple) },
            missingItem);
        List<IRecipe> crafting = CraftingManager.getInstance()
            .getRecipeList();
        crafting.add(recipe);
        crafting.add(missingOutput);
        try {
            IISProgression.removeDisabledRecipes();
            assertTrue(crafting.contains(recipe));
            assertTrue(crafting.contains(missingOutput));
        } finally {
            crafting.remove(recipe);
            crafting.remove(missingOutput);
        }
    }

    @Test
    void missingAlternativeDoesNotPermitBannedComponentsOrZeroCountCatalysts() {
        ItemStack missingItem = new ItemStack((net.minecraft.item.Item) null, 1, 0);
        var recipe = new net.minecraftforge.oredict.ShapedOreRecipe(
            new ItemStack(net.minecraft.init.Items.apple),
            "M",
            'M',
            ItemList.Electric_Motor_UV.get(1));
        recipe.getInput()[0] = java.util.Arrays.asList(missingItem, ItemList.Electric_Motor_UHV.get(1));
        assertTrue(IISProgression.isDisabled(recipe));
        recipe.getInput()[0] = java.util.Arrays.asList(missingItem, ItemList.Electric_Motor_UV.get(1));
        assertFalse(IISProgression.isDisabled(recipe));
        ItemStack catalyst = ItemList.Electric_Motor_UHV.get(1);
        catalyst.stackSize = 0;
        recipe.getInput()[0] = catalyst;
        assertTrue(IISProgression.isDisabled(recipe));
    }

    @Test
    void oreDictionaryAlternativesKeepAllowedCraftsAvailable() {
        assertFalse(
            net.minecraftforge.oredict.OreDictionary.getOres("gearGtStone")
                .isEmpty());
        var stoneGear = new net.minecraftforge.oredict.ShapedOreRecipe(
            new ItemStack(net.minecraft.init.Items.apple),
            "G",
            'G',
            "gearGtStone");
        assertFalse(IISProgression.isDisabled(stoneGear));
        net.minecraftforge.oredict.OreDictionary
            .registerOre("iisProgressionTestAlternative", ItemList.Electric_Motor_UHV.get(1));
        net.minecraftforge.oredict.OreDictionary
            .registerOre("iisProgressionTestAlternative", ItemList.Electric_Motor_UV.get(1));
        var mixed = new net.minecraftforge.oredict.ShapedOreRecipe(
            new ItemStack(net.minecraft.init.Items.apple),
            "M",
            'M',
            "iisProgressionTestAlternative");
        assertFalse(IISProgression.isDisabled(mixed));
        net.minecraftforge.oredict.OreDictionary
            .registerOre("iisProgressionTestBlockedAlternative", ItemList.Electric_Motor_UHV.get(1));
        var blocked = new net.minecraftforge.oredict.ShapedOreRecipe(
            new ItemStack(net.minecraft.init.Items.apple),
            "M",
            'M',
            "iisProgressionTestBlockedAlternative");
        assertTrue(IISProgression.isDisabled(blocked));
    }

    @Test
    void unusedMachineMetasAppearAsDotNameAndAreNameless() {
        ItemStack unused = new ItemStack(GregTechAPI.sBlockMachines, 1, 797);
        assertTrue(
            GregTechAPI.METATILEENTITIES[797] == null,
            "Meta 797 is reserved unused in MetaTileEntityIDs");
        assertEquals(".name", unused.getDisplayName());
        assertTrue(IISProgression.isNamelessMachine(unused));
        assertFalse(IISProgression.isNamelessMachine(ItemList.Hull_LV.get(1)));
    }

    @Test
    void hideNamelessMachinesCuratesNeiMachineList() {
        int registeredHidden = IISProgression.hideNamelessMachines();
        assertTrue(IISProgression.lastNamelessUnusedHidden() > 0);
        assertTrue(registeredHidden >= 0);
        assertTrue(IISProgression.isNamelessMachine(new ItemStack(GregTechAPI.sBlockMachines, 1, 797)));
        assertFalse(IISProgression.isNamelessMachine(ItemList.Hull_LV.get(1)));
        assertFalse(IISProgression.isDisabled(ItemList.Hull_LV.get(1)));
    }

    @Test
    void extraTiersAndTheirComponentsAreUnavailableEvenWithNbt() {
        assertFalse(
            IISProgression.isDisabled(
                gregtech.api.util.GTOreDictUnificator
                    .get(gregtech.api.enums.OrePrefixes.gearGt, gregtech.api.enums.Materials.Stone, 1)),
            "Stone gear");
        assertFalse(
            IISProgression.isDisabled(new ItemStack(net.minecraft.init.Blocks.piston, 1, 32767)),
            "Piston wildcard");
        for (ItemList item : new ItemList[] { ItemList.AssemblingMachineUHV, ItemList.AssemblingMachineUEV,
            ItemList.AssemblingMachineUIV, ItemList.AssemblingMachineUMV, ItemList.Hull_UEV, ItemList.Hull_UXV,
            ItemList.Hull_MAXV, ItemList.Electric_Motor_UHV, ItemList.Electric_Motor_MAX,
            ItemList.Circuit_Biowaresupercomputer, ItemList.Circuit_TranscendentMainframe }) {
            ItemStack stack = item.get(1);
            assertTrue(IISProgression.isDisabled(stack), item.name());
            stack.setTagCompound(new NBTTagCompound());
            stack.getTagCompound()
                .setString("display", "Charged or renamed");
            assertTrue(IISProgression.isDisabled(stack), item.name() + " with NBT");
        }
        assertFalse(IISProgression.isDisabled(ItemList.AssemblingMachineUV.get(1)));
        assertFalse(IISProgression.isDisabled(ItemList.Electric_Motor_UV.get(1)));
        assertFalse(IISProgression.isDisabled(ItemList.Circuit_Wetwaremainframe.get(1)));
    }

    @Test
    void terminalInfrastructureHasMaxVoltageAndSurvivalRecipes() {
        List<IRecipe> crafting = CraftingManager.getInstance()
            .getRecipeList();
        for (ItemList item : new ItemList[] { ItemList.Hull_UHV, ItemList.Hatch_Energy_UHV, ItemList.Hatch_Dynamo_UHV,
            ItemList.Hatch_Input_MAX, ItemList.Hatch_Output_MAX, ItemList.Hatch_Input_Bus_MAX,
            ItemList.Hatch_Output_Bus_MAX, ItemList.Hatch_Muffler_MAX, ItemList.Battery_Buffer_1by1_UHV,
            ItemList.Battery_Buffer_2by2_UHV, ItemList.Battery_Buffer_3by3_UHV, ItemList.Battery_Buffer_4by4_UHV,
            ItemList.Battery_Charger_4by4_UHV, ItemList.Locker_MAX, ItemList.Automation_ChestBuffer_UHV,
            ItemList.Automation_Filter_MAX, ItemList.Automation_TypeFilter_MAX, ItemList.Automation_Regulator_MAX,
            ItemList.Automation_SuperBuffer_MAX, ItemList.Automation_ItemDistributor_MAX }) {
            ItemStack stack = item.get(1);
            assertFalse(IISProgression.isDisabled(stack), item.name());
            var prototype = (MTETieredMachineBlock) GregTechAPI.METATILEENTITIES[stack.getItemDamage()];
            assertEquals(VoltageIndex.MAX, prototype.mTier, item.name());
            assertEquals(VoltageIndex.MAX, ((MTETieredMachineBlock) prototype.newMetaEntity(null)).mTier, item.name());
            assertTrue(
                crafting.stream()
                    .anyMatch(recipe -> item.isStackEqual(recipe.getRecipeOutput())),
                item.name());
        }
        assertFalse(IISProgression.isDisabled(ItemList.Casing_UHV.get(1)));
        assertTrue(
            crafting.stream()
                .anyMatch(recipe -> ItemList.Casing_UHV.isStackEqual(recipe.getRecipeOutput())));
        ItemStack wire = gregtech.api.util.GTOreDictUnificator
            .get(gregtech.api.enums.OrePrefixes.wireGt01, gregtech.api.enums.Materials.SuperconductorUHV, 1);
        assertFalse(IISProgression.isDisabled(wire));
        var cable = (gregtech.api.metatileentity.implementations.MTECable) GregTechAPI.METATILEENTITIES[wire
            .getItemDamage()];
        assertEquals(GTValues.V[VoltageIndex.MAX], cable.mVoltage);
        assertEquals(
            GTValues.V[VoltageIndex.MAX],
            ((gregtech.api.metatileentity.implementations.MTECable) cable.newMetaEntity(null)).mVoltage);
        assertEquals(
            4,
            crafting.stream()
                .filter(recipe -> gregtech.api.util.GTUtility.areStacksEqual(wire, recipe.getRecipeOutput()))
                .filter(recipe -> recipe.getRecipeOutput().stackSize == 3)
                .count());
    }

    @Test
    void uvTransformerConnectsDirectlyToMaxInBothDirections() {
        var prototype = (MTETransformer) GregTechAPI.METATILEENTITIES[ItemList.Transformer_MAX_UV.get(1)
            .getItemDamage()];
        var transformer = (MTETransformer) prototype.newMetaEntity(null);
        var tile = GregTechAPI.constructBaseMetaTileEntity();
        transformer.setBaseMetaTileEntity(tile);
        tile.enableWorking();
        assertEquals(GTValues.V[VoltageIndex.MAX], transformer.maxEUInput());
        assertEquals(GTValues.V[VoltageIndex.UV], transformer.maxEUOutput());
        tile.disableWorking();
        assertEquals(GTValues.V[VoltageIndex.UV], transformer.maxEUInput());
        assertEquals(GTValues.V[VoltageIndex.MAX], transformer.maxEUOutput());
    }

    @Test
    void registeredManufacturingAndRecyclingCannotReturnDisabledItems() {
        int recipes = 0;
        for (RecipeMap<?> map : RecipeMap.ALL_RECIPE_MAPS.values()) {
            for (var recipe : map.getAllRecipes()) {
                assertFalse(IISProgression.isDisabled(recipe), map.unlocalizedName);
                recipes++;
            }
        }
        assertTrue(recipes > 1000);
        for (var recipe : gregtech.api.util.GTRecipe.RecipeAssemblyLine.sAssemblylineRecipes) {
            assertFalse(IISProgression.isDisabled(recipe));
            assertTrue(
                gregtech.api.util.AssemblyLineUtils.findALRecipeByOutput(recipe.mOutput)
                    .contains(recipe));
        }
        for (var recipe : tectech.recipe.TecTechRecipeMaps.researchableALRecipeList) {
            assertFalse(IISProgression.isDisabled(recipe));
        }
        for (Object entry : CraftingManager.getInstance()
            .getRecipeList()) {
            var recipe = (IRecipe) entry;
            assertFalse(IISProgression.isDisabled(recipe));
        }
        for (int id = 1; id < GregTechAPI.METATILEENTITIES.length; id++) {
            var machine = GregTechAPI.METATILEENTITIES[id];
            if (machine instanceof MTETieredMachineBlock tiered && tiered.mTier > VoltageIndex.UV
                && !IISProgression.isDisabled(machine.getStackForm(1))) {
                assertEquals(VoltageIndex.MAX, tiered.mTier, "Active intermediate tier: " + id);
                assertNotNull(tiered.newMetaEntity(null));
            }
        }
    }
}
