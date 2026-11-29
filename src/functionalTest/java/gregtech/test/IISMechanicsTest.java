package gregtech.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;

import org.junit.jupiter.api.Test;

import gregtech.api.GregTechAPI;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.MetaTileEntityIDs;
import gregtech.api.items.MetaGeneratedTool;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTUtility;
import gregtech.common.iis.IISAutocanning;
import gregtech.common.iis.IISContent;
import gregtech.common.iis.IISRecipeMaps;
import gregtech.common.items.IDMetaTool01;
import gregtech.common.items.MetaGeneratedTool01;

class IISMechanicsTest {

    @Test
    void flintStarterToolRecipesProduceDistinctToolsWithLegacyStats() {
        assertFlintRecipe(IDMetaTool01.IIS_FLINT_SWORD, " F ", " F ", " S ");
        assertFlintRecipe(IDMetaTool01.IIS_FLINT_PICKAXE, "FFF", " S ", " S ");
        assertFlintRecipe(IDMetaTool01.IIS_FLINT_SHOVEL, " F ", " S ", " S ");
        assertFlintRecipe(IDMetaTool01.IIS_FLINT_AXE, "FF ", "FS ", " S ");
        assertFlintRecipe(IDMetaTool01.IIS_FLINT_AXE, " FF", " SF", " S ");
        assertFlintRecipe(IDMetaTool01.IIS_FLINT_HOE, "FF ", " S ", " S ");
        assertFlintRecipe(IDMetaTool01.IIS_FLINT_HOE, " FF", " S ", " S ");

        ItemStack sword = MetaGeneratedTool01.INSTANCE
            .getToolWithStats(IDMetaTool01.IIS_FLINT_SWORD.ID, 1, Materials.Flint, Materials.Wood, null);
        assertEquals(1, EnchantmentHelper.getEnchantmentLevel(Enchantment.fireAspect.effectId, sword));
        ItemStack pickaxe = MetaGeneratedTool01.INSTANCE
            .getToolWithStats(IDMetaTool01.IIS_FLINT_PICKAXE.ID, 1, Materials.Flint, Materials.Wood, null);
        assertTrue(pickaxe.getItem().canHarvestBlock(Blocks.stone, pickaxe));
        assertFalse(pickaxe.getItem().canHarvestBlock(Blocks.diamond_ore, pickaxe));
    }

    private static void assertFlintRecipe(IDMetaTool01 expected, String... pattern) {
        Container container = new Container() {

            @Override
            public boolean canInteractWith(net.minecraft.entity.player.EntityPlayer player) {
                return true;
            }
        };
        InventoryCrafting grid = new InventoryCrafting(container, 3, 3);
        for (int slot = 0; slot < 9; slot++) {
            char ingredient = pattern[slot / 3].charAt(slot % 3);
            if (ingredient == 'F') grid.setInventorySlotContents(slot, new ItemStack(Items.flint));
            if (ingredient == 'S') grid.setInventorySlotContents(slot, new ItemStack(Items.stick));
        }
        ItemStack result = CraftingManager.getInstance().findMatchingRecipe(grid, null);
        assertNotNull(result, expected.name());
        assertEquals(MetaGeneratedTool01.INSTANCE, result.getItem());
        assertEquals(expected.ID, result.getItemDamage());
        assertEquals(Materials.Flint, MetaGeneratedTool.getPrimaryMaterial(result));
        assertEquals(Materials.Wood, MetaGeneratedTool.getSecondaryMaterial(result));
        assertEquals(6400L, MetaGeneratedTool.getToolMaxDamage(result));
    }

    @Test
    void organicReplicationPreservesSampleAndCopiesGeneticNbt() {
        var prototype = (gregtech.common.iis.MTEOrganicReplicator) GregTechAPI.METATILEENTITIES[MetaTileEntityIDs.IIS_OrganicReplicator_UV.ID];
        var machine = (gregtech.common.iis.MTEOrganicReplicator) prototype.newMetaEntity(null);
        machine.setBaseMetaTileEntity(GregTechAPI.constructBaseMetaTileEntity());
        var crop = ic2.api.crops.Crops.instance.getCropCard("IC2", "wheat");
        assertNotNull(crop);
        ItemStack seed = ic2.core.item.ItemCropSeed
            .generateItemStackFromValues(crop, (byte) 3, (byte) 5, (byte) 7, (byte) 4);
        net.minecraft.nbt.NBTTagCompound originalTag = (net.minecraft.nbt.NBTTagCompound) seed.getTagCompound()
            .copy();
        machine.setInventorySlotContents(machine.getInputSlot(), seed);
        machine.mFluid = Materials.UUMatter.getFluid(1000);
        assertEquals(2, machine.checkRecipe());
        assertEquals(1, seed.stackSize);
        assertEquals(originalTag, seed.getTagCompound());
        assertEquals(originalTag, machine.mOutputItems[0].getTagCompound());
        assertEquals(1000 - 2 * (4 * crop.tier() + 3 + 5 + 7), machine.mFluid.amount);
        machine.mOutputItems[0].getTagCompound()
            .setByte("growth", (byte) 0);
        assertEquals(originalTag, seed.getTagCompound());
    }

    @Test
    void oxygenAssistDoublesFuelForTriplePowerAndDecaysWithoutOxygen() {
        var turbine = new TestGasTurbine();
        ItemStack rotor = gregtech.common.items.MetaGeneratedTool01.INSTANCE.getToolWithStats(
            gregtech.common.items.IDMetaTool01.TURBINE_LARGE.ID,
            1,
            Materials.Steel,
            Materials.Steel,
            null);
        var stats = new gregtech.api.util.TurbineStatCalculator(
            (gregtech.api.items.MetaGeneratedTool) rotor.getItem(),
            rotor);
        var fluids = new java.util.ArrayList<net.minecraftforge.fluids.FluidStack>();
        fluids.add(Materials.Oxygen.getGas(1_000_000));
        fluids.add(Materials.Methane.getGas(1_000_000));
        turbine.mEfficiency = 10000;
        int normalPower = turbine.fluidIntoPower(fluids, stats);
        long normalFuel = turbine.fuelConsumed;
        assertTrue(normalPower > 0);
        turbine.oxygen = true;
        int boostedPower = 0;
        long boostedFuel = 0;
        for (int i = 0; i < 1000; i++) {
            long before = turbine.fuelConsumed;
            boostedPower = turbine.fluidIntoPower(fluids, stats);
            boostedFuel = turbine.fuelConsumed - before;
        }
        assertEquals(normalFuel * 2, boostedFuel);
        assertTrue(Math.abs(boostedPower - 3L * normalPower) <= 2);
        turbine.oxygen = false;
        int cooledPower = 0;
        for (int i = 0; i < 1000; i++) cooledPower = turbine.fluidIntoPower(fluids, stats);
        assertEquals(normalPower, cooledPower);
    }

    private static final class TestGasTurbine
        extends gregtech.common.tileentities.machines.multi.turbines.MTELargeTurbineGas {

        boolean oxygen;
        long fuelConsumed;

        TestGasTurbine() {
            super("iis.test.gas_turbine");
        }

        @Override
        public int getFuelValue(net.minecraftforge.fluids.FluidStack fluid) {
            return fluid.isFluidEqual(Materials.Methane.getGas(1)) ? 100 : 0;
        }

        @Override
        public boolean depleteInput(net.minecraftforge.fluids.FluidStack fluid) {
            if (fluid.isFluidEqual(Materials.Oxygen.getGas(1))) return oxygen;
            fuelConsumed += fluid.amount;
            return true;
        }

        @Override
        public long getMaximumOutput() {
            return Integer.MAX_VALUE;
        }
    }

    @Test
    void registeredMachinesUseDistinctModernIdsAndCanBeCloned() {
        Set<Integer> ids = new HashSet<>();
        for (MetaTileEntityIDs id : MetaTileEntityIDs.values()) {
            if (!id.name()
                .startsWith("IIS_")) continue;
            assertTrue(ids.add(id.ID));
            var machine = GregTechAPI.METATILEENTITIES[id.ID];
            assertNotNull(machine, id.name());
            assertEquals(
                machine.getClass(),
                machine.newMetaEntity(null)
                    .getClass());
        }
        assertEquals(28, ids.size());
    }

    @Test
    void everyAddedMachineHasASurvivalCraftingRecipe() {
        java.util.List<ItemStack> machines = new java.util.ArrayList<>();
        machines.add(IISContent.mineDigger);
        machines.add(IISContent.miner);
        machines.add(IISContent.well);
        machines.add(IISContent.advancedProcessingArray);
        for (int tier = 1; tier <= 8; tier++) {
            machines.add(IISContent.FILTERS[tier]);
            machines.add(IISContent.ORGANIC_REPLICATORS[tier]);
            machines.add(IISContent.DISASSEMBLERS[tier]);
        }
        java.util.List<?> recipes = net.minecraft.item.crafting.CraftingManager.getInstance()
            .getRecipeList();
        for (ItemStack machine : machines) {
            assertTrue(
                recipes.stream()
                    .filter(net.minecraft.item.crafting.IRecipe.class::isInstance)
                    .map(net.minecraft.item.crafting.IRecipe.class::cast)
                    .anyMatch(recipe -> GTUtility.areStacksEqual(machine, recipe.getRecipeOutput())),
                machine.getDisplayName());
        }
    }

    @Test
    void dirtyWaterCanBeRecoveredWithOrWithoutMinerals() {
        for (int circuit = 1; circuit <= 2; circuit++) {
            GTRecipe recipe = IISRecipeMaps.FILTER.findRecipeQuery()
                .items(GTUtility.getIntegratedCircuit(circuit))
                .fluids(IISContent.dirtyWater(1000))
                .voltage(32)
                .find();
            assertNotNull(recipe);
            assertEquals(1000, recipe.mFluidInputs[0].amount);
            assertEquals(900, recipe.mFluidOutputs[0].amount);
            assertTrue(recipe.mFluidOutputs[0].isFluidEqual(Materials.Water.getFluid(1)));
            assertEquals(circuit == 1 ? 4 : 0, recipe.mOutputs.length);
        }
    }

    @Test
    void oreWashingProducesWasteWaterAndQuickWashKeepsCircuitNonConsumed() {
        assertTrue(
            RecipeMaps.oreWasherRecipes.getAllRecipes()
                .stream()
                .anyMatch(
                    recipe -> recipe.mFluidOutputs.length > 0
                        && recipe.mFluidOutputs[0].isFluidEqual(IISContent.muddyWater(1))));
        assertTrue(
            RecipeMaps.oreWasherRecipes.getAllRecipes()
                .stream()
                .anyMatch(
                    recipe -> recipe.mFluidOutputs.length > 0
                        && recipe.mFluidOutputs[0].isFluidEqual(IISContent.dirtyWater(1))));
        assertTrue(
            RecipeMaps.oreWasherRecipes.getAllRecipes()
                .stream()
                .anyMatch(
                    recipe -> recipe.mDuration == 4 && recipe.mFluidInputs[0].amount == 10
                        && java.util.Arrays.stream(recipe.mInputs)
                            .anyMatch(stack -> stack.stackSize == 0)));
    }

    @Test
    void disassemblerHasActualComponentRecoveryRecipes() {
        assertTrue(
            IISRecipeMaps.DISASSEMBLER.getAllRecipes()
                .size() > 100);
        assertTrue(IISRecipeMaps.DISASSEMBLER.containsInput(ItemList.Hull_LV.get(1)));
        for (GTRecipe recipe : IISRecipeMaps.DISASSEMBLER.getAllRecipes()) {
            assertEquals(1, recipe.mInputs.length);
            assertTrue(recipe.mInputs[0].stackSize > 0);
            assertTrue(recipe.mOutputs.length <= 9);
            for (ItemStack output : recipe.mOutputs) {
                assertTrue(output.stackSize > 0);
                assertFalse(GTUtility.areStacksEqual(recipe.mInputs[0], output));
            }
        }
    }

    @Test
    void autocanningBuildsFluidRecipesWithoutMutatingOriginals() {
        GTRecipe[] originals = RecipeMaps.electrolyzerRecipes.getAllRecipes()
            .toArray(new GTRecipe[0]);
        int[] inputCounts = java.util.Arrays.stream(originals)
            .mapToInt(recipe -> recipe.mInputs.length)
            .toArray();
        var converted = IISAutocanning.recipes(RecipeMaps.electrolyzerRecipes);
        assertFalse(converted.isEmpty());
        assertTrue(
            converted.stream()
                .anyMatch(recipe -> recipe.mFluidOutputs.length > 0));
        for (int i = 0; i < originals.length; i++) assertEquals(inputCounts[i], originals[i].mInputs.length);
        assertTrue(
            IISAutocanning.recipes(RecipeMaps.fusionRecipes)
                .isEmpty());
    }
}
