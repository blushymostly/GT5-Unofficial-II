package gregtech.common.iis;

import static gregtech.api.util.GTRecipeBuilder.INGOTS;
import static gregtech.api.util.GTRecipeBuilder.MINUTES;
import static gregtech.api.util.GTRecipeBuilder.SECONDS;
import static gregtech.api.util.GTRecipeBuilder.WILDCARD;
import static gregtech.api.util.GTRecipeConstants.AssemblyLine;
import static gregtech.api.util.GTRecipeConstants.RESEARCH_ITEM;
import static gregtech.api.util.GTRecipeConstants.SCANNING;
import static gregtech.api.util.GTUtility.copyAmount;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Mods;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.TierEU;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.recipe.Scanning;

/**
 * IIS Assembly Line recipes for IC2 QuantumSuit (questbook Q885/888/890/892: AL with IV+ energy hatch).
 * Follows the pack Nano → AdvNano → Quantum progression instead of CoreMod QuantumParts.
 */
final class IISQuantumSuitRecipes {

    private static final long CRAFTING_BITS = GTModHandler.RecipeBits.NOT_REMOVABLE | GTModHandler.RecipeBits.BUFFERED
        | GTModHandler.RecipeBits.DO_NOT_CHECK_FOR_COLLISIONS;

    private IISQuantumSuitRecipes() {}

    static void register() {
        if (!Mods.IndustrialCraft2.isModLoaded()) return;

        banIc2QuantumSuitCrafting();
        registerAssemblyLineRecipes();
        if (Mods.GraviSuite.isModLoaded()) {
            restoreGraviChestPlate();
        }
    }

    /** Remove IC2 shaped (and any other crafting-table) QuantumSuit recipes. */
    private static void banIc2QuantumSuitCrafting() {
        GTModHandler.removeRecipeByOutputDelayed(GTModHandler.getIC2Item("quantumHelmet", 1, WILDCARD));
        GTModHandler.removeRecipeByOutputDelayed(GTModHandler.getIC2Item("quantumBodyarmor", 1, WILDCARD));
        GTModHandler.removeRecipeByOutputDelayed(GTModHandler.getIC2Item("quantumLeggings", 1, WILDCARD));
        GTModHandler.removeRecipeByOutputDelayed(GTModHandler.getIC2Item("quantumBoots", 1, WILDCARD));
    }

    private static void registerAssemblyLineRecipes() {
        ItemStack nanoHelmet = GTModHandler.getIC2Item("nanoHelmet", 1L, WILDCARD);
        ItemStack nanoChest = GTModHandler.getIC2Item("nanoBodyarmor", 1L, WILDCARD);
        ItemStack nanoLegs = GTModHandler.getIC2Item("nanoLeggings", 1L, WILDCARD);
        ItemStack nanoBoots = GTModHandler.getIC2Item("nanoBoots", 1L, WILDCARD);
        ItemStack lapotron = GTModHandler.getIC2Item("lapotronCrystal", 1L, WILDCARD);
        ItemStack iridium = GTOreDictUnificator.get(OrePrefixes.plateAlloy, Materials.Iridium, 1L);
        ItemStack advancedAlloy = GTOreDictUnificator.get(OrePrefixes.plateAlloy, Materials.HV, 1L);

        // Helmet — IC2 QuantumSuit Helmet ingredients escalated onto AL IV.
        GTValues.RA.stdBuilder()
            .metadata(RESEARCH_ITEM, nanoHelmet)
            .metadata(SCANNING, new Scanning(1 * MINUTES, TierEU.RECIPE_EV))
            .itemInputs(
                nanoHelmet,
                GTModHandler.getIC2Item("hazmatHelmet", 1L),
                GTModHandler.getIC2Item("reinforcedGlass", 2L),
                copyAmount(4, iridium),
                lapotron,
                ItemList.Sensor_IV.get(1),
                ItemList.Field_Generator_EV.get(1),
                GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.TungstenSteel, 2),
                new Object[] { OrePrefixes.circuit.get(Materials.IV), 2L })
            .fluidInputs(Materials.SolderingAlloy.getMolten(4 * INGOTS))
            .itemOutputs(GTModHandler.getIC2Item("quantumHelmet", 1L, 26))
            .duration(75 * SECONDS)
            .eut(TierEU.RECIPE_IV)
            .addTo(AssemblyLine);

        // Bodyarmor — pack scripts/GraviSuite.zs commented shaped recipe, AL-gated.
        ItemStack chestBase = Mods.GraviSuite.isModLoaded()
            ? GTModHandler.getModItem(Mods.GraviSuite.ID, "advNanoChestPlate", 1, WILDCARD)
            : nanoChest;
        GTValues.RA.stdBuilder()
            .metadata(RESEARCH_ITEM, chestBase)
            .metadata(SCANNING, new Scanning(1 * MINUTES, TierEU.RECIPE_EV))
            .itemInputs(
                chestBase,
                copyAmount(4, advancedAlloy),
                copyAmount(6, iridium),
                lapotron,
                ItemList.Field_Generator_EV.get(2),
                ItemList.Electric_Motor_IV.get(2),
                GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.TungstenSteel, 4),
                new Object[] { OrePrefixes.circuit.get(Materials.IV), 2L })
            .fluidInputs(Materials.SolderingAlloy.getMolten(8 * INGOTS))
            .itemOutputs(GTModHandler.getIC2Item("quantumBodyarmor", 1L, 26))
            .duration(75 * SECONDS)
            .eut(TierEU.RECIPE_IV)
            .addTo(AssemblyLine);

        // Leggings
        GTValues.RA.stdBuilder()
            .metadata(RESEARCH_ITEM, nanoLegs)
            .metadata(SCANNING, new Scanning(1 * MINUTES, TierEU.RECIPE_EV))
            .itemInputs(
                nanoLegs,
                ItemList.Hull_HV.get(1),
                copyAmount(4, iridium),
                lapotron,
                new ItemStack(Items.glowstone_dust, 8),
                ItemList.Electric_Motor_IV.get(4),
                ItemList.Field_Generator_EV.get(1),
                GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.TungstenSteel, 4),
                new Object[] { OrePrefixes.circuit.get(Materials.IV), 2L })
            .fluidInputs(Materials.SolderingAlloy.getMolten(6 * INGOTS))
            .itemOutputs(GTModHandler.getIC2Item("quantumLeggings", 1L, 26))
            .duration(75 * SECONDS)
            .eut(TierEU.RECIPE_IV)
            .addTo(AssemblyLine);

        // Boots
        GTValues.RA.stdBuilder()
            .metadata(RESEARCH_ITEM, nanoBoots)
            .metadata(SCANNING, new Scanning(1 * MINUTES, TierEU.RECIPE_EV))
            .itemInputs(
                nanoBoots,
                GTModHandler.getIC2Item("rubberBoots", 1L),
                copyAmount(2, iridium),
                lapotron,
                ItemList.Electric_Piston_IV.get(2),
                ItemList.Field_Generator_EV.get(1),
                GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.TungstenSteel, 2),
                new Object[] { OrePrefixes.circuit.get(Materials.IV), 2L })
            .fluidInputs(Materials.SolderingAlloy.getMolten(4 * INGOTS))
            .itemOutputs(GTModHandler.getIC2Item("quantumBoots", 1L, 26))
            .duration(75 * SECONDS)
            .eut(TierEU.RECIPE_IV)
            .addTo(AssemblyLine);
    }

    /**
     * Pack GraviSuite.zs left the IIS GraviChestPlate upgrade commented out while the jar default stayed on.
     * Restore that upgrade in GT once QuantumSuit is craftable via AL.
     */
    private static void restoreGraviChestPlate() {
        GTModHandler
            .removeRecipeByOutputDelayed(GTModHandler.getModItem(Mods.GraviSuite.ID, "graviChestPlate", 1, WILDCARD));
        GTModHandler.addCraftingRecipe(
            GTModHandler.getModItem(Mods.GraviSuite.ID, "graviChestPlate", 1, 26),
            CRAFTING_BITS,
            new Object[] { "SQS", "GFG", "SUS", 'S',
                GTModHandler.getModItem(Mods.GraviSuite.ID, "itemSimpleItem", 1, 1), 'Q',
                GTModHandler.getIC2Item("quantumBodyarmor", 1L, WILDCARD), 'G',
                GTModHandler.getModItem(Mods.GraviSuite.ID, "itemSimpleItem", 1, 3), 'F',
                ItemList.Field_Generator_MV.get(1), 'U',
                GTModHandler.getModItem(Mods.GraviSuite.ID, "ultimateLappack", 1, WILDCARD) });
    }
}
