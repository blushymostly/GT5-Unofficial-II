package gregtech.test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;

import org.junit.jupiter.api.Test;

import gregtech.api.enums.ItemList;
import gregtech.api.enums.Mods;
import gregtech.api.enums.TierEU;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTUtility;
import gregtech.api.util.GTUtility.ItemId;
import gregtech.common.iis.IISProgression;
import gregtech.common.iis.IISRecipeMaps;
import tectech.recipe.TecTechRecipeMaps;
import tectech.thing.CustomItemList;

class IISManufacturingRecipesTest {

    @Test
    void retainedItemsHaveTheirManufacturingRecipes() throws Exception {
        Set<ItemId> products = new HashSet<>();
        Set<ItemId> assemblerProducts = new HashSet<>();
        for (IRecipe recipe : CraftingManager.getInstance()
            .getRecipeList()) {
            add(products, recipe.getRecipeOutput());
        }
        FurnaceRecipes.smelting()
            .getSmeltingList()
            .values()
            .forEach(stack -> add(products, stack));
        for (RecipeMap<?> map : RecipeMap.ALL_RECIPE_MAPS.values()) {
            if (map == IISRecipeMaps.DISASSEMBLER) continue;
            for (GTRecipe recipe : map.getAllRecipes()) {
                if (!recipe.mEnabled || recipe.mFakeRecipe) continue;
                for (ItemStack output : recipe.mOutputs) {
                    add(products, output);
                    if (map == RecipeMaps.assemblerRecipes) add(assemblerProducts, output);
                }
            }
        }
        for (var recipe : GTRecipe.RecipeAssemblyLine.sAssemblylineRecipes) add(products, recipe.mOutput);
        for (var recipe : TecTechRecipeMaps.researchableALRecipeList) add(products, recipe.mOutput);
        List<String> missing = new ArrayList<>();
        List<String> audit = new ArrayList<>();
        for (ItemList item : ItemList.values()) {
            String name = item.name();
            boolean machineOrMold = name.matches(
                "OilDrill[1-3]|OreDrill[1-4]|Casing_(Firebricks|Pyrolyse|Vent)|Shape_Mold_"
                    + "(Anvil|Arrow|Ball|Baguette|Block|Bottle|Bread|Bun|Casing|Credit|Cylinder|Gear|Gear_Small|Ingot|Name|Nugget|Plate)");
            String component = "(Electric_Motor|Electric_Pump|Electric_Piston|Conveyor_Module|Robot_Arm|Emitter|Sensor|Field_Generator)_";
            boolean requiresAssembler = name.matches(component + "(LV|MV|HV|EV|IV)") || name.matches(
                "Casing_Coil_(Cupronickel|Kanthal|Nichrome|TungstenSteel|HSSG|Naquadah|NaquadahAlloy|Superconductor)");
            boolean requiresRecipe = machineOrMold || name.matches(component + "(LuV|ZPM|UV)")
                || name.matches(
                    "Machine_(LV|MV|HV|EV|IV)_(FluidCanner|PlasmaArcFurnace)|Cover_SolarPanel(?:_(8V|LV|MV|HV|EV|IV|LuV|ZPM|UV))?"
                        + "|HPSteamTurbine|PlasmaTurbine|Generator_Plasma_ZPMV|Casing_Motor"
                        + "|Generator_Naquadah_Mark_(I|II|III)|FR_Casing_Hardened|Neutron_Reflector"
                        + "|IC2_Shaft(Iron|Steel)|Circuit_Parts_(Crystal_Chip_Elite|GlassFiber)|Cover_RedstoneTransmitterInternal|ControllerCircuit|ReceiverCircuit|SignalCircuit"
                        + "|WetTransformer_(LV_ULV|MV_LV|HV_MV|EV_HV|IV_EV|LuV_IV|ZPM_LuV|UV_ZPM)|ZPM2|ModificationTable");
            ItemStack stack = item.hasBeenSet() ? item.get(1) : null;
            if (stack == null || stack.getItem() == null) {
                if (requiresAssembler || requiresRecipe) missing.add(name);
                continue;
            }
            ItemId id = ItemId.createWithoutNBT(stack);
            if (!IISProgression.isDisabled(stack) && !products.contains(id)) audit.add(name);
            if ((requiresAssembler && !assemblerProducts.contains(id)) || (requiresRecipe && !products.contains(id))) {
                missing.add(name);
            }
        }
        audit.sort(String::compareTo);
        Files.write(Path.of("junit-out/iis-manufacturing-without-primary-recipe.txt"), audit);
        assertTrue(missing.isEmpty(), missing.toString());
    }

    @Test
    void itemAndFluidHatchesRequireAssemblerAndDirectionCircuit() {
        for (String tier : new String[] { "ULV", "LV", "MV", "HV", "EV", "IV", "LuV", "ZPM", "UV", "MAX" }) {
            boolean low = tier.equals("ULV") || tier.equals("LV");
            for (String family : new String[] { "Input", "Output", "Input_Bus", "Output_Bus" }) {
                ItemList hatch = ItemList.valueOf("Hatch_" + family + "_" + tier);
                assertFalse(
                    CraftingManager.getInstance()
                        .getRecipeList()
                        .stream()
                        .anyMatch(recipe -> hatch.isStackEqual(recipe.getRecipeOutput())),
                    hatch.name() + " table");

                // The development server can run without the pack's tank and chest mods.
                if (family.endsWith("_Bus")) {
                    if (!low && !Mods.IronChests.isModLoaded()) continue;
                } else {
                    if (!tier.equals("ULV") && !Mods.BuildCraftFactory.isModLoaded()) continue;
                    if (!low && !Mods.IronTanks.isModLoaded()) continue;
                }
                ItemStack circuit = GTUtility.getIntegratedCircuit(family.startsWith("Input") ? 1 : 2);
                var routes = RecipeMaps.assemblerRecipes.getAllRecipes()
                    .stream()
                    .filter(r -> r.mOutputs.length > 0 && hatch.isStackEqual(r.mOutputs[0]))
                    .toList();
                assertFalse(routes.isEmpty(), hatch.name());
                for (var r : routes) {
                    assertTrue(r.mInputs.length == 3 && r.mFluidInputs.length == 1, hatch.name() + " ingredients");
                    assertTrue(
                        Arrays.stream(r.mInputs)
                            .anyMatch(circuit::isItemEqual),
                        hatch.name() + " circuit");
                    assertTrue(r.mDuration == 480 && r.mEUt <= TierEU.RECIPE_UV, hatch.name() + " cost");
                }
            }
        }
    }

    @Test
    void highAmperageHatchesUseAssembler() {
        for (CustomItemList hatch : CustomItemList.values()) {
            if (!hatch.name()
                .matches("eM_(energy|dynamo)Multi[0-9]+_(HV|EV|IV|LuV|ZPM|UV)")) continue;
            assertTrue(hatch.hasBeenSet(), hatch.name());
            assertTrue(
                RecipeMaps.assemblerRecipes.getAllRecipes()
                    .stream()
                    .anyMatch(
                        r -> r.mOutputs.length > 0 && hatch.isStackEqual(r.mOutputs[0], false, true)
                            && r.mInputs.length >= 3
                            && r.mFluidInputs.length == 1),
                hatch.name());
        }
    }

    @Test
    void powerHatchesFollowIisMachinePathsNotLeftoverTableCrafts() {
        List<IRecipe> crafting = CraftingManager.getInstance()
            .getRecipeList();
        // ULV–MV and MAX: historical IIS hull+cable table crafts.
        for (ItemList item : new ItemList[] { ItemList.Hatch_Energy_ULV, ItemList.Hatch_Energy_LV,
            ItemList.Hatch_Energy_MV, ItemList.Hatch_Dynamo_ULV, ItemList.Hatch_Dynamo_LV, ItemList.Hatch_Dynamo_MV,
            ItemList.Hatch_Energy_UHV, ItemList.Hatch_Dynamo_UHV }) {
            assertTrue(
                crafting.stream()
                    .anyMatch(recipe -> item.isStackEqual(recipe.getRecipeOutput())),
                item.name() + " table");
        }
        // HV–IV: assembler only (no leftover table crafts).
        for (ItemList item : new ItemList[] { ItemList.Hatch_Energy_HV, ItemList.Hatch_Energy_EV,
            ItemList.Hatch_Energy_IV, ItemList.Hatch_Dynamo_HV, ItemList.Hatch_Dynamo_EV, ItemList.Hatch_Dynamo_IV }) {
            assertFalse(
                crafting.stream()
                    .anyMatch(recipe -> item.isStackEqual(recipe.getRecipeOutput())),
                item.name() + " must not be table-craftable");
            assertTrue(
                RecipeMaps.assemblerRecipes.getAllRecipes()
                    .stream()
                    .anyMatch(
                        recipe -> recipe.mOutputs.length > 0 && item.isStackEqual(recipe.mOutputs[0], false, true)),
                item.name() + " assembler");
        }
        // LuV–UV: Assembly Line only (scanner/AL data must match real craft).
        for (ItemList item : new ItemList[] { ItemList.Hatch_Energy_LuV, ItemList.Hatch_Energy_ZPM,
            ItemList.Hatch_Energy_UV, ItemList.Hatch_Dynamo_LuV, ItemList.Hatch_Dynamo_ZPM,
            ItemList.Hatch_Dynamo_UV }) {
            assertFalse(
                crafting.stream()
                    .anyMatch(recipe -> item.isStackEqual(recipe.getRecipeOutput())),
                item.name() + " must not be table-craftable");
            assertTrue(
                GTRecipe.RecipeAssemblyLine.sAssemblylineRecipes.stream()
                    .anyMatch(recipe -> item.isStackEqual(recipe.mOutput)),
                item.name() + " assembly line");
        }
    }

    @Test
    void legacyComponentAssemblerParametersArePreserved() {
        for (var motor : new ItemList[] { ItemList.Electric_Motor_LV, ItemList.Electric_Motor_MV,
            ItemList.Electric_Motor_HV, ItemList.Electric_Motor_EV, ItemList.Electric_Motor_IV }) {
            int voltage = switch (motor) {
                case Electric_Motor_LV, Electric_Motor_MV -> 30;
                case Electric_Motor_HV -> 120;
                case Electric_Motor_EV -> 240;
                case Electric_Motor_IV -> 480;
                default -> throw new AssertionError(motor);
            };
            assertTrue(
                RecipeMaps.assemblerRecipes.getAllRecipes()
                    .stream()
                    .anyMatch(
                        recipe -> recipe.mDuration == 80 && recipe.mEUt == voltage
                            && recipe.mOutputs.length > 0
                            && motor.isStackEqual(recipe.mOutputs[0], false, true)
                            && java.util.Arrays.stream(recipe.mInputs)
                                .anyMatch(
                                    input -> input != null && input.getItem() == ItemList.Circuit_Integrated.getItem()
                                        && input.getItemDamage() == 5
                                        && input.stackSize == 0)),
                motor.name());
        }
    }

    private static void add(Set<ItemId> products, ItemStack stack) {
        if (stack != null && stack.getItem() != null && stack.stackSize > 0) {
            products.add(ItemId.createWithoutNBT(stack));
        }
    }
}
