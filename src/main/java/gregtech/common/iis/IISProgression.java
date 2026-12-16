package gregtech.common.iis;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import gregtech.api.GregTechAPI;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OreDictNames;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.VoltageIndex;
import gregtech.api.interfaces.IItemContainer;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.metatileentity.implementations.MTECable;
import gregtech.api.metatileentity.implementations.MTETieredMachineBlock;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTUtility;
import ic2.core.Ic2Items;
import tectech.recipe.TecTechRecipeMaps;

/** Pack progression boundary. Upstream voltage indices remain intact; MAX infrastructure uses the real MAX index. */
public final class IISProgression {

    private static final Set<String> TERMINAL_TYPES = new HashSet<>(
        Arrays.asList(
            "MTEBasicHull",
            "MTEBasicBatteryBuffer",
            "MTECharger",
            "MTEBatteryCharger",
            "MTELocker",
            "MTEHatchDynamo",
            "MTEHatchEnergy",
            "MTEHatchInput",
            "MTEHatchOutput",
            "MTEHatchInputBus",
            "MTEHatchOutputBus",
            "MTEHatchMuffler",
            "MTEChestBuffer",
            "MTEFilter",
            "MTETypeFilter",
            "MTERegulator",
            "MTESuperBuffer",
            "MTEItemDistributor"));
    private static final Set<Integer> TERMINAL_IDS = new HashSet<>();
    private static final Set<GTUtility.ItemId> DISABLED = new HashSet<>();
    /** Registered machines with broken NEI names and no manufacturing route. */
    private static final Set<GTUtility.ItemId> NAMELESS = new HashSet<>();
    private static final Pattern EXTRA_TIER = Pattern.compile("(?:^|_)(?:UHV|UEV|UIV|UMV|UXV|MAXV?)(?:_|$)");
    private static final Pattern EXTRA_CONDUCTOR = Pattern.compile("Superconductor(?:UEV|UIV|UMV)(?:Base)?");
    private static final Pattern UNTRANSLATED_MACHINE_KEY = Pattern
        .compile("^gt\\.blockmachines\\.[\\w.-]+\\.name$");
    /** Registered machine metas hidden for broken NEI names (excludes unused/null slots). */
    private static int lastNamelessRegisteredHidden;
    /** Unused/null gt.blockmachines metas covered by the nameless NEI rule. */
    private static int lastNamelessUnusedHidden;
    private static boolean namelessHideRuleInstalled;

    private IISProgression() {}

    /** Called only by registered prototypes, before their textures and voltage-dependent state are constructed. */
    public static int machineTier(int id, Class<?> type, int tier) {
        boolean fluidHatch = type.getSimpleName()
            .equals("MTEHatchInput")
            || type.getSimpleName()
                .equals("MTEHatchOutput");
        // Fluid hatches already have a native MAX registration; keep one terminal variant per family.
        if (fluidHatch && tier == VoltageIndex.MAX) {
            TERMINAL_IDS.add(id);
            return tier;
        }
        if (!fluidHatch && tier == VoltageIndex.UHV && TERMINAL_TYPES.contains(type.getSimpleName())) {
            TERMINAL_IDS.add(id);
            return VoltageIndex.MAX;
        }
        return tier;
    }

    public static long cableVoltage(Materials material, long voltage) {
        return material == Materials.SuperconductorUHV ? GTValues.V[VoltageIndex.MAX] : voltage;
    }

    public static int transformerHighTier(int lowTier) {
        return lowTier == VoltageIndex.UV ? VoltageIndex.MAX : lowTier + 1;
    }

    public static void collectDisabledItems() {
        for (int id = 1; id < GregTechAPI.METATILEENTITIES.length; id++) {
            var machine = GregTechAPI.METATILEENTITIES[id];
            if (machine instanceof MTETieredMachineBlock tiered && tiered.mTier > VoltageIndex.UV
                && !TERMINAL_IDS.contains(id)) {
                disable(machine.getStackForm(1));
            }
            if (machine instanceof MTECable cable && cable.mVoltage > GTValues.V[VoltageIndex.UV]
                && cable.mMaterial != Materials.SuperconductorUHV) {
                disable(machine.getStackForm(1));
            }
        }
        for (ItemList item : ItemList.values()) {
            if (!item.hasBeenSet()) continue;
            ItemStack stack = item.get(1);
            if (!hasItem(stack)) continue;
            boolean terminal = stack.getItem() == ItemList.Hull_UHV.getItem()
                && TERMINAL_IDS.contains(stack.getItemDamage());
            if (EXTRA_TIER.matcher(item.name())
                .find() && !terminal
                && item != ItemList.Casing_UHV
                && item != ItemList.Transformer_MAX_UV) disable(stack);
            if (item.name()
                .matches(".*(?:Exotic|Cosmic|Transcendent).*")) disable(stack);
            var data = GTOreDictUnificator.getItemData(stack);
            if (data != null && data.mPrefix == OrePrefixes.circuit
                && data.mMaterial != null
                && isExtraCircuit(data.mMaterial.mMaterial)
                && item != ItemList.Circuit_Wetwaremainframe) disable(stack);
        }
        collectExtraContainers(tectech.thing.CustomItemList.values());
        collectExtraContainers(gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList.values());
    }

    private static void collectExtraContainers(IItemContainer[] items) {
        for (IItemContainer item : items) {
            if (item.hasBeenSet() && !((Enum<?>) item).name()
                .endsWith("_MAX_UV")
                && EXTRA_TIER.matcher(((Enum<?>) item).name())
                    .find())
                disable(item.get(1));
        }
    }

    private static boolean isExtraCircuit(Materials material) {
        return material != null && material != Materials._NULL
            && (material == Materials.UHV || material == Materials.UEV
                || material == Materials.UIV
                || material == Materials.UMV
                || material == Materials.UXV
                || material == Materials.MAX);
    }

    private static void disable(ItemStack stack) {
        addIdentity(DISABLED, stack);
    }

    private static boolean hasItem(ItemStack stack) {
        // Some optional-mod recipes carry a stack whose item is absent. Zero-count catalysts still have identities.
        return stack != null && stack.getItem() != null;
    }

    private static void addIdentity(Set<GTUtility.ItemId> identities, ItemStack stack) {
        if (hasItem(stack)) identities.add(GTUtility.ItemId.createWithoutNBT(stack));
    }

    public static boolean isDisabled(ItemStack stack) {
        if (!hasItem(stack)) return false;
        if (DISABLED.contains(GTUtility.ItemId.createWithoutNBT(stack))) return true;
        if (IISContentPolicy.isDisabled(stack)) return true;
        if (IISContentPolicy.isHighPressurePipe(stack)) return false;
        var data = GTOreDictUnificator.getItemData(stack);
        if (data == null || data.mMaterial == null) return false;
        Materials material = data.mMaterial.mMaterial;
        if (material == null || material == Materials._NULL) return false;
        return EXTRA_CONDUCTOR.matcher(material.getName())
            .matches() || material.getProcessingMaterialTierEU() > GTValues.V[VoltageIndex.UV];
    }

    /** Shared by recipe cleanup and tests; catalysts (including stackSize=0) are also progression requirements. */
    public static boolean isDisabled(GTRecipe recipe) {
        ItemStack[][] alternatives = recipe instanceof GTRecipe.GTRecipe_WithAlt alt ? alt.mOreDictAlt : null;
        return recipe.mEUt > GTValues.V[VoltageIndex.UV] || blockedInputs(recipe.mInputs, alternatives)
            || containsDisabled(recipe.mOutputs)
            || containsDisabledFluids(recipe.mFluidInputs)
            || containsDisabledFluids(recipe.mFluidOutputs)
            || blockedIngredient(recipe.mSpecialItems);
    }

    public static boolean isDisabled(GTRecipe.RecipeAssemblyLine recipe) {
        return recipe.mEUt > GTValues.V[VoltageIndex.UV] || recipe.mResearchVoltage > GTValues.V[VoltageIndex.UV]
            || isDisabled(recipe.mResearchItem)
            || isDisabled(recipe.mOutput)
            || containsDisabledFluids(recipe.mFluidInputs)
            || blockedInputs(recipe.mInputs, recipe.mOreDictAlt);
    }

    private static boolean containsDisabledFluids(net.minecraftforge.fluids.FluidStack[] fluids) {
        if (fluids == null) return false;
        for (var stack : fluids) if (stack != null && IISContentPolicy.isDisabled(stack.getFluid())) return true;
        return false;
    }

    private static boolean blockedInputs(ItemStack[] inputs, ItemStack[][] alternatives) {
        if (inputs == null) return false;
        for (int i = 0; i < inputs.length; i++) {
            if (alternatives != null && i < alternatives.length
                && alternatives[i] != null
                && alternatives[i].length > 0) {
                if (blockedIngredient(Arrays.asList(alternatives[i]))) return true;
            } else if (isDisabled(inputs[i])) return true;
        }
        return false;
    }

    private static boolean containsDisabled(ItemStack[] stacks) {
        return stacks != null && Arrays.stream(stacks)
            .anyMatch(IISProgression::isDisabled);
    }

    private static boolean blockedIngredient(Object input) {
        if (input instanceof ItemStack stack) return isDisabled(stack);
        if (input instanceof List<?>alternatives) {
            // OreDictionary can supply list wrappers whose inherited spliterator does not expose their entries.
            // Read through List's indexed interface so a nonempty allowed ore list cannot look like an empty stream.
            boolean hasAlternative = false;
            for (int i = 0; i < alternatives.size(); i++) {
                Object alternative = alternatives.get(i);
                if (alternative == null || (alternative instanceof ItemStack stack && !hasItem(stack))) continue;
                hasAlternative = true;
                if (!blockedIngredient(alternative)) return false;
            }
            return hasAlternative;
        }
        return false;
    }

    public static boolean isDisabled(IRecipe recipe) {
        boolean disabledOutput = isDisabled(recipe.getRecipeOutput());
        Object[] inputs;
        if (recipe instanceof ShapedRecipes shaped) inputs = shaped.recipeItems;
        else if (recipe instanceof ShapelessRecipes shapeless) inputs = shapeless.recipeItems.toArray();
        else if (recipe instanceof ShapedOreRecipe shaped) inputs = shaped.getInput();
        else if (recipe instanceof ShapelessOreRecipe shapeless) inputs = shapeless.getInput()
            .toArray();
        else return disabledOutput;
        return disabledOutput || Arrays.stream(inputs)
            .anyMatch(IISProgression::blockedIngredient);
    }

    /** Run after buffered crafting and disassembly, and again after pack scripts at server start. */
    public static void removeDisabledRecipes() {
        collectDisabledItems();
        disableExclusiveDependents();
        GTRecipe.RecipeAssemblyLine.sAssemblylineRecipes.removeIf(IISProgression::isDisabled);
        TecTechRecipeMaps.researchableALRecipeList.removeIf(IISProgression::isDisabled);
        gregtech.api.util.AssemblyLineUtils.invalidateRecipeCache();
        for (RecipeMap<?> map : RecipeMap.ALL_RECIPE_MAPS.values()) {
            var removed = new ArrayList<GTRecipe>();
            for (GTRecipe recipe : map.getAllRecipes()) {
                if (IISContentPolicy.isDisabled(map) || isDisabled(recipe)) removed.add(recipe);
            }
            if (!removed.isEmpty()) map.getBackend()
                .removeRecipes(removed);
        }
        List<IRecipe> crafting = CraftingManager.getInstance()
            .getRecipeList();
        crafting.removeIf(IISProgression::isDisabled);
        FurnaceRecipes.smelting()
            .getSmeltingList()
            .entrySet()
            .removeIf(entry -> isDisabled(entry.getKey()) || isDisabled(entry.getValue()));
    }

    /** Hide controllers and components whose every registered manufacturing route crosses the boundary. */
    private static void disableExclusiveDependents() {
        Set<GTUtility.ItemId> tracked = new HashSet<>();
        for (ItemList item : ItemList.values()) {
            if (item.hasBeenSet()) addIdentity(tracked, item.get(1));
        }
        for (IItemContainer item : tectech.thing.CustomItemList.values()) {
            if (item.hasBeenSet()) addIdentity(tracked, item.get(1));
        }
        for (IItemContainer item : gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList.values()) {
            if (item.hasBeenSet()) addIdentity(tracked, item.get(1));
        }
        boolean changed;
        do {
            Set<GTUtility.ItemId> blocked = new HashSet<>();
            Set<GTUtility.ItemId> available = new HashSet<>();
            for (RecipeMap<?> map : RecipeMap.ALL_RECIPE_MAPS.values()) {
                // Recycling is not a manufacturing route for a component.
                if (map == IISRecipeMaps.DISASSEMBLER) continue;
                for (GTRecipe recipe : map.getAllRecipes()) {
                    if (recipe.mOutputs.length == 0 || !hasItem(recipe.mOutputs[0])) continue;
                    addIdentity(isDisabled(recipe) ? blocked : available, recipe.mOutputs[0]);
                }
            }
            for (var recipe : GTRecipe.RecipeAssemblyLine.sAssemblylineRecipes) {
                if (hasItem(recipe.mOutput)) addIdentity(isDisabled(recipe) ? blocked : available, recipe.mOutput);
            }
            for (var recipe : TecTechRecipeMaps.researchableALRecipeList) {
                if (hasItem(recipe.mOutput)) addIdentity(isDisabled(recipe) ? blocked : available, recipe.mOutput);
            }
            List<IRecipe> crafting = CraftingManager.getInstance()
                .getRecipeList();
            for (IRecipe recipe : crafting) {
                if (!hasItem(recipe.getRecipeOutput())) continue;
                addIdentity(isDisabled(recipe) ? blocked : available, recipe.getRecipeOutput());
            }
            FurnaceRecipes.smelting()
                .getSmeltingList()
                .forEach(
                    (input, output) -> {
                        addIdentity(isDisabled(input) || isDisabled(output) ? blocked : available, output);
                    });
            blocked.removeAll(available);
            blocked.removeIf(
                id -> !tracked.contains(id) && id.getItemStack()
                    .getItem() != ItemList.Hull_UHV.getItem());
            changed = DISABLED.addAll(blocked);
        } while (changed);
    }

    /** Original IIS MAX infrastructure recipes, using current item/material identities. */
    public static void registerTerminalRecipes() {
        collectDisabledItems();
        Set<GTUtility.ItemId> outputs = new HashSet<>();
        for (int id : TERMINAL_IDS) addIdentity(outputs, GregTechAPI.METATILEENTITIES[id].getStackForm(1));
        addIdentity(outputs, ItemList.Casing_UHV.get(1));
        addIdentity(outputs, ItemList.Transformer_MAX_UV.get(1));
        List<IRecipe> crafting = CraftingManager.getInstance()
            .getRecipeList();
        crafting.removeIf(
            recipe -> hasItem(recipe.getRecipeOutput())
                && outputs.contains(GTUtility.ItemId.createWithoutNBT(recipe.getRecipeOutput())));
        for (RecipeMap<?> map : RecipeMap.ALL_RECIPE_MAPS.values()) {
            var removed = new ArrayList<GTRecipe>();
            for (GTRecipe recipe : map.getAllRecipes()) {
                if (Arrays.stream(recipe.mOutputs)
                    .anyMatch(stack -> hasItem(stack) && outputs.contains(GTUtility.ItemId.createWithoutNBT(stack))))
                    removed.add(recipe);
            }
            if (!removed.isEmpty()) map.getBackend()
                .removeRecipes(removed);
        }
        long bits = GTModHandler.RecipeBits.NOT_REMOVABLE | GTModHandler.RecipeBits.REVERSIBLE;
        GTModHandler.addCraftingRecipe(
            ItemList.Casing_UHV.get(1),
            bits,
            new Object[] { "PPP", "PwP", "PPP", 'P', OrePrefixes.plate.get(Materials.Neutronium) });
        GTModHandler.addCraftingRecipe(
            ItemList.Hull_UHV.get(1),
            bits,
            new Object[] { "CMC", 'C', OrePrefixes.wireGt01.get(Materials.SuperconductorUHV), 'M',
                ItemList.Casing_UHV });
        GTModHandler.addCraftingRecipe(
            ItemList.Transformer_MAX_UV.get(1L),
            bits,
            new Object[] { "KBB", "CM ", "KBB", 'M', ItemList.Hull_UV, 'C',
                OrePrefixes.wireGt01.get(Materials.SuperconductorUHV), 'B',
                OrePrefixes.wireGt04.get(Materials.NaquadahAlloy), 'K', ItemList.Circuit_Chip_HPIC });
        GTModHandler.addCraftingRecipe(
            ItemList.Hatch_Dynamo_UHV.get(1L),
            bits,
            new Object[] { " MC", 'M', ItemList.Hull_UHV, 'C', OrePrefixes.wireGt01.get(Materials.SuperconductorUHV) });
        GTModHandler.addCraftingRecipe(
            ItemList.Hatch_Energy_UHV.get(1L),
            bits,
            new Object[] { "CM ", 'M', ItemList.Hull_UHV, 'C', OrePrefixes.wireGt01.get(Materials.SuperconductorUHV) });
        GTModHandler.addCraftingRecipe(
            ItemList.Hatch_Input_MAX.get(1L),
            bits,
            new Object[] { "G", "M", 'M', ItemList.Hull_UHV, 'G', Ic2Items.reinforcedGlass });
        GTModHandler.addCraftingRecipe(
            ItemList.Hatch_Output_MAX.get(1L),
            bits,
            new Object[] { "M", "G", 'M', ItemList.Hull_UHV, 'G', Ic2Items.reinforcedGlass });
        GTModHandler.addCraftingRecipe(
            ItemList.Hatch_Input_Bus_MAX.get(1L),
            bits,
            new Object[] { "C", "M", 'M', ItemList.Hull_UHV, 'C', OreDictNames.craftingChest });
        GTModHandler.addCraftingRecipe(
            ItemList.Hatch_Output_Bus_MAX.get(1L),
            bits,
            new Object[] { "M", "C", 'M', ItemList.Hull_UHV, 'C', OreDictNames.craftingChest });
        GTModHandler.addCraftingRecipe(
            ItemList.Hatch_Muffler_MAX.get(1L),
            bits,
            new Object[] { "M", "P", 'M', ItemList.Hull_UHV, 'P', OrePrefixes.pipeMedium.get(Materials.Steel) });
        GTModHandler.addCraftingRecipe(
            ItemList.Battery_Buffer_1by1_UHV.get(1L),
            bits,
            new Object[] { "WTW", "WMW", 'M', ItemList.Hull_UHV, 'W',
                OrePrefixes.wireGt01.get(Materials.SuperconductorUHV), 'T', OreDictNames.craftingChest });
        GTModHandler.addCraftingRecipe(
            ItemList.Battery_Buffer_2by2_UHV.get(1L),
            bits,
            new Object[] { "WTW", "WMW", 'M', ItemList.Hull_UHV, 'W',
                OrePrefixes.wireGt04.get(Materials.SuperconductorUHV), 'T', OreDictNames.craftingChest });
        GTModHandler.addCraftingRecipe(
            ItemList.Battery_Buffer_3by3_UHV.get(1L),
            bits,
            new Object[] { "WTW", "WMW", 'M', ItemList.Hull_UHV, 'W',
                OrePrefixes.wireGt08.get(Materials.SuperconductorUHV), 'T', OreDictNames.craftingChest });
        GTModHandler.addCraftingRecipe(
            ItemList.Battery_Buffer_4by4_UHV.get(1L),
            bits,
            new Object[] { "WTW", "WMW", 'M', ItemList.Hull_UHV, 'W',
                OrePrefixes.wireGt16.get(Materials.SuperconductorUHV), 'T', OreDictNames.craftingChest });
        GTModHandler.addCraftingRecipe(
            ItemList.Battery_Charger_4by4_UHV.get(1L),
            bits,
            new Object[] { "WTW", "WMW", "BCB", 'M', ItemList.Hull_UHV, 'W',
                OrePrefixes.wireGt16.get(Materials.SuperconductorUHV), 'T', OreDictNames.craftingChest, 'B',
                ItemList.ZPM2, 'C', OrePrefixes.circuit.get(Materials.UHV) });
        GTModHandler.addCraftingRecipe(
            ItemList.Locker_MAX.get(1L),
            bits,
            new Object[] { "T", "M", 'M', ItemList.Battery_Buffer_2by2_UHV, 'T', OreDictNames.craftingChest });
        GTModHandler.addCraftingRecipe(
            ItemList.Automation_ChestBuffer_UHV.get(1L),
            bits,
            new Object[] { "CMV", " X ", 'M', ItemList.Hull_UHV, 'V', ItemList.Conveyor_Module_UV, 'C',
                OreDictNames.craftingChest, 'X', OrePrefixes.circuit.get(Materials.LV) });
        GTModHandler.addCraftingRecipe(
            ItemList.Automation_Filter_MAX.get(1L),
            bits,
            new Object[] { " F ", "CMV", " X ", 'M', ItemList.Hull_UHV, 'V', ItemList.Conveyor_Module_UV, 'C',
                OreDictNames.craftingChest, 'F', OreDictNames.craftingFilter, 'X',
                OrePrefixes.circuit.get(Materials.LV) });
        GTModHandler.addCraftingRecipe(
            ItemList.Automation_TypeFilter_MAX.get(1L),
            bits,
            new Object[] { " F ", "CMV", " X ", 'M', ItemList.Hull_UHV, 'V', ItemList.Conveyor_Module_UV, 'C',
                OreDictNames.craftingChest, 'F', OreDictNames.craftingFilter, 'X',
                OrePrefixes.circuit.get(Materials.HV) });
        GTModHandler.addCraftingRecipe(
            ItemList.Automation_Regulator_MAX.get(1L),
            bits,
            new Object[] { "XFX", "VMV", "XCX", 'M', ItemList.Hull_UHV, 'V', ItemList.Robot_Arm_UV, 'C',
                OreDictNames.craftingChest, 'F', OreDictNames.craftingFilter, 'X',
                OrePrefixes.circuit.get(Materials.HV) });
        GTModHandler.addCraftingRecipe(
            ItemList.Automation_SuperBuffer_MAX.get(1L),
            bits,
            new Object[] { "DMV", 'M', ItemList.Hull_UHV, 'V', ItemList.Conveyor_Module_UV, 'D',
                ItemList.Tool_DataOrb });
        GTModHandler.addCraftingRecipe(
            ItemList.Automation_SuperBuffer_MAX.get(1L),
            bits,
            new Object[] { "DMV", "DDD", 'M', ItemList.Hull_UHV, 'V', ItemList.Conveyor_Module_UV, 'D',
                ItemList.Tool_DataStick });
        GTModHandler.addCraftingRecipe(
            ItemList.Automation_ItemDistributor_MAX.get(1L),
            bits,
            new Object[] { "XCX", "VMV", " V ", 'M', ItemList.Hull_UHV, 'V', ItemList.Conveyor_Module_UV, 'C',
                OreDictNames.craftingChest, 'X', OrePrefixes.circuit.get(Materials.MV) });
        // Original IIS terminal superconductor; no dependency on excluded post-UV components.
        GTModHandler.addCraftingRecipe(
            GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorUHV, 3L),
            GTModHandler.RecipeBits.NOT_REMOVABLE,
            new Object[] { "NPT", "CCC", "HPT", 'H', OrePrefixes.cell.get(Materials.Helium), 'N',
                OrePrefixes.cell.get(Materials.Nitrogen), 'T', OrePrefixes.pipeTiny.get(Materials.TungstenSteel), 'P',
                ItemList.Electric_Pump_LV, 'C', OrePrefixes.wireGt01.get(Materials.NiobiumTitanium) });
        GTModHandler.addCraftingRecipe(
            GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorUHV, 3L),
            GTModHandler.RecipeBits.NOT_REMOVABLE,
            new Object[] { "NPT", "CCC", "HPT", 'H', OrePrefixes.cell.get(Materials.Helium), 'N',
                OrePrefixes.cell.get(Materials.Nitrogen), 'T', OrePrefixes.pipeTiny.get(Materials.TungstenSteel), 'P',
                ItemList.Electric_Pump_LV, 'C', OrePrefixes.wireGt01.get(Materials.VanadiumGallium) });
        GTModHandler.addCraftingRecipe(
            GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorUHV, 3L),
            GTModHandler.RecipeBits.NOT_REMOVABLE,
            new Object[] { "NPT", "CCC", "NPT", 'N', OrePrefixes.cell.get(Materials.Nitrogen), 'T',
                OrePrefixes.pipeTiny.get(Materials.TungstenSteel), 'P', ItemList.Electric_Pump_LV, 'C',
                OrePrefixes.wireGt01.get(Materials.YttriumBariumCuprate) });
        GTModHandler.addCraftingRecipe(
            GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorUHV, 3L),
            GTModHandler.RecipeBits.NOT_REMOVABLE,
            new Object[] { "NPT", "CCC", "NPT", 'N', OrePrefixes.cell.get(Materials.Nitrogen), 'T',
                OrePrefixes.pipeTiny.get(Materials.TungstenSteel), 'P', ItemList.Electric_Pump_LV, 'C',
                OrePrefixes.wireGt01.get(Materials.Naquadah) });
    }

    public static void hideDisabledItems() {
        collectDisabledItems();
        for (var id : DISABLED) codechicken.nei.api.API.hideItem(id.getItemStack());
        hideNamelessMachines();
    }

    /**
     * Hide {@code gt.blockmachines} metas that show as literal {@code .name} (unused/null MTE) or as raw untranslated
     * keys, matching the disabled-item NEI hide path. Real craftable machines stay visible even if localization is
     * temporarily broken.
     *
     * @return registered metas hidden for broken names (unused/null slots are counted separately)
     */
    public static int hideNamelessMachines() {
        Item machineItem = machineItem();
        NAMELESS.clear();
        if (machineItem == null) {
            lastNamelessRegisteredHidden = 0;
            lastNamelessUnusedHidden = 0;
            return 0;
        }

        Set<GTUtility.ItemId> craftable = collectCraftableMachines(machineItem);
        List<ItemStack> kept = new ArrayList<>();
        int registeredHidden = 0;
        int unusedHidden = 0;

        for (int id = 1; id < GregTechAPI.METATILEENTITIES.length; id++) {
            IMetaTileEntity machine = GregTechAPI.METATILEENTITIES[id];
            ItemStack stack = new ItemStack(machineItem, 1, id);
            if (machine == null) {
                unusedHidden++;
                continue;
            }
            if (isDisabled(stack)) continue;
            GTUtility.ItemId identity = GTUtility.ItemId.createWithoutNBT(stack);
            if (isBrokenMachineName(machine) && !craftable.contains(identity)) {
                registeredHidden++;
                NAMELESS.add(identity);
                codechicken.nei.api.API.hideItem(stack);
                continue;
            }
            kept.add(stack);
        }

        codechicken.nei.api.API.setItemListEntries(machineItem, kept);
        // One rule covers unused/null metas (literal ".name") and cached broken uncraftable names.
        if (!namelessHideRuleInstalled) {
            codechicken.nei.api.ItemInfo.hiddenItemsRules.filters.add(IISProgression::isNamelessMachine);
            namelessHideRuleInstalled = true;
        }
        codechicken.nei.LayoutManager.markItemsDirty();

        lastNamelessRegisteredHidden = registeredHidden;
        lastNamelessUnusedHidden = unusedHidden;
        return registeredHidden;
    }

    public static int lastNamelessRegisteredHidden() {
        return lastNamelessRegisteredHidden;
    }

    public static int lastNamelessUnusedHidden() {
        return lastNamelessUnusedHidden;
    }

    /** True for unused machine metas and uncraftable machines whose NEI name is {@code .name} / an untranslated key. */
    public static boolean isNamelessMachine(ItemStack stack) {
        if (!hasItem(stack)) return false;
        Item machineItem = machineItem();
        if (machineItem == null || stack.getItem() != machineItem) return false;

        int meta = stack.getItemDamage();
        if (meta < 0 || meta >= GregTechAPI.METATILEENTITIES.length) return true;
        if (GregTechAPI.METATILEENTITIES[meta] == null) return true;
        return NAMELESS.contains(GTUtility.ItemId.createWithoutNBT(stack));
    }

    private static Item machineItem() {
        return GregTechAPI.sBlockMachines == null ? null : Item.getItemFromBlock(GregTechAPI.sBlockMachines);
    }

    private static boolean isBrokenMachineName(IMetaTileEntity machine) {
        String local = machine.getLocalName();
        if (!GTUtility.isStringValid(local) || ".name".equals(local)) return true;
        String key = machine.getLocalNameKey();
        if (local.equals(key)) return true;
        return UNTRANSLATED_MACHINE_KEY.matcher(local)
            .matches();
    }

    private static Set<GTUtility.ItemId> collectCraftableMachines(Item machineItem) {
        Set<GTUtility.ItemId> craftable = new HashSet<>();
        for (IRecipe recipe : CraftingManager.getInstance()
            .getRecipeList()) {
            addMachineIdentity(craftable, machineItem, recipe.getRecipeOutput());
        }
        for (RecipeMap<?> map : RecipeMap.ALL_RECIPE_MAPS.values()) {
            for (GTRecipe recipe : map.getAllRecipes()) {
                if (recipe.mOutputs == null) continue;
                for (ItemStack output : recipe.mOutputs) addMachineIdentity(craftable, machineItem, output);
            }
        }
        for (var recipe : GTRecipe.RecipeAssemblyLine.sAssemblylineRecipes) {
            addMachineIdentity(craftable, machineItem, recipe.mOutput);
        }
        for (var recipe : TecTechRecipeMaps.researchableALRecipeList) {
            addMachineIdentity(craftable, machineItem, recipe.mOutput);
        }
        FurnaceRecipes.smelting()
            .getSmeltingList()
            .values()
            .forEach(output -> addMachineIdentity(craftable, machineItem, (ItemStack) output));
        return craftable;
    }

    private static void addMachineIdentity(Set<GTUtility.ItemId> identities, Item machineItem, ItemStack stack) {
        if (hasItem(stack) && stack.getItem() == machineItem) addIdentity(identities, stack);
    }
}
