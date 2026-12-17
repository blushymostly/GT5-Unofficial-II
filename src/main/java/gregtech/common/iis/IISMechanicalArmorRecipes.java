package gregtech.common.iis;

import static gregtech.api.util.GTOreDictUnificator.get;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import bartworks.system.material.WerkstoffLoader;
import goodgenerator.items.GGMaterial;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Mods;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.TierEU;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTModHandler;
import gtPlusPlus.core.material.MaterialsAlloy;

/** The IIS profile uses the current modular armor system. Its recipes normally come from CoreMod. */
final class IISMechanicalArmorRecipes {

    private IISMechanicalArmorRecipes() {}

    static void register() {
        GTValues.RA.stdBuilder()
            .circuit(1)
            .itemInputs(
                get(OrePrefixes.plate, Materials.StainlessSteel, 20),
                GTModHandler.getModItem(Mods.IndustrialCraft2.ID, "itemPartCarbonPlate", 5, 0))
            .fluidInputs(new FluidStack(FluidRegistry.getFluid("ic2coolant"), 2000))
            .itemOutputs(ItemList.Mechanical_Helmet.get(1))
            .duration(400)
            .eut(TierEU.RECIPE_HV)
            .addTo(RecipeMaps.formingPressRecipes);

        GTValues.RA.stdBuilder()
            .circuit(2)
            .itemInputs(
                get(OrePrefixes.plate, Materials.StainlessSteel, 32),
                GTModHandler.getModItem(Mods.IndustrialCraft2.ID, "itemPartCarbonPlate", 8, 0))
            .fluidInputs(new FluidStack(FluidRegistry.getFluid("ic2coolant"), 2000))
            .itemOutputs(ItemList.Mechanical_Chestplate.get(1))
            .duration(400)
            .eut(TierEU.RECIPE_HV)
            .addTo(RecipeMaps.formingPressRecipes);

        GTValues.RA.stdBuilder()
            .circuit(3)
            .itemInputs(
                get(OrePrefixes.plate, Materials.StainlessSteel, 28),
                GTModHandler.getModItem(Mods.IndustrialCraft2.ID, "itemPartCarbonPlate", 7, 0))
            .fluidInputs(new FluidStack(FluidRegistry.getFluid("ic2coolant"), 2000))
            .itemOutputs(ItemList.Mechanical_Leggings.get(1))
            .duration(400)
            .eut(TierEU.RECIPE_HV)
            .addTo(RecipeMaps.formingPressRecipes);

        GTValues.RA.stdBuilder()
            .circuit(4)
            .itemInputs(
                get(OrePrefixes.plate, Materials.StainlessSteel, 16),
                GTModHandler.getModItem(Mods.IndustrialCraft2.ID, "itemPartCarbonPlate", 4, 0))
            .fluidInputs(new FluidStack(FluidRegistry.getFluid("ic2coolant"), 2000))
            .itemOutputs(ItemList.Mechanical_Boots.get(1))
            .duration(400)
            .eut(TierEU.RECIPE_HV)
            .addTo(RecipeMaps.formingPressRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.IC2_EnergyCrystal.getWildcard(1),
                get(OrePrefixes.wireFine, Materials.EnergeticAlloy, 64),
                get(OrePrefixes.circuit, Materials.HV, 1))
            .fluidInputs(Materials.RedstoneAlloy.getMolten(1440))
            .itemOutputs(ItemList.Armor_Core_T1.get(1))
            .duration(200)
            .eut(TierEU.RECIPE_HV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Energy_LapotronicOrb.get(1),
                get(OrePrefixes.wireFine, Materials.HSSG, 64),
                ItemList.Field_Generator_EV.get(2))
            .fluidInputs(Materials.VanadiumGallium.getMolten(1440))
            .itemOutputs(ItemList.Armor_Core_T2.get(1))
            .duration(200)
            .eut(TierEU.RECIPE_IV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Energy_Module.get(1),
                get(OrePrefixes.wireGt04, Materials.SuperconductorLuV, 16),
                ItemList.Field_Generator_ZPM.get(2))
            .fluidInputs(Materials.Tritanium.getMolten(1440))
            .itemOutputs(ItemList.Armor_Core_T3.get(1))
            .duration(200)
            .eut(TierEU.RECIPE_ZPM)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .circuit(10)
            .itemInputs(
                get(OrePrefixes.stick, Materials.StainlessSteel, 2),
                ItemList.Electric_Piston_HV.get(1),
                GTModHandler.getModItem(Mods.IndustrialCraft2.ID, "itemPartCarbonPlate", 8, 0),
                get(OrePrefixes.foil, Materials.Aluminium, 16))
            .fluidInputs(Materials.StainlessSteel.getMolten(288))
            .itemOutputs(ItemList.Armor_Frame_Light.get(1))
            .duration(200)
            .eut(TierEU.RECIPE_HV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .circuit(10)
            .itemInputs(
                get(OrePrefixes.stick, Materials.StainlessSteel, 2),
                ItemList.Electric_Piston_HV.get(1),
                get(OrePrefixes.plate, Materials.DarkSteel, 8),
                get(OrePrefixes.foil, Materials.Aluminium, 16))
            .fluidInputs(Materials.StainlessSteel.getMolten(288))
            .itemOutputs(ItemList.Armor_Frame_Medium.get(1))
            .duration(200)
            .eut(TierEU.RECIPE_HV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .circuit(10)
            .itemInputs(
                get(OrePrefixes.stick, Materials.StainlessSteel, 2),
                ItemList.Electric_Piston_HV.get(1),
                get(OrePrefixes.plate, Materials.DarkSteel, 8),
                get(OrePrefixes.foil, Materials.EnergeticAlloy, 16))
            .fluidInputs(Materials.StainlessSteel.getMolten(288))
            .itemOutputs(ItemList.Armor_Frame_Heavy.get(1))
            .duration(200)
            .eut(TierEU.RECIPE_HV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .circuit(10)
            .itemInputs(
                ItemList.Armor_Frame_Light.get(1),
                ItemList.Electric_Piston_IV.get(1),
                WerkstoffLoader.Rhodium.get(OrePrefixes.plate, 8),
                get(OrePrefixes.foil, Materials.Polybenzimidazole, 32))
            .fluidInputs(Materials.TungstenSteel.getMolten(576))
            .itemOutputs(ItemList.Armor_Frame_Nimble.get(1))
            .duration(200)
            .eut(TierEU.RECIPE_IV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .circuit(10)
            .itemInputs(
                ItemList.Armor_Frame_Medium.get(1),
                ItemList.Electric_Piston_IV.get(1),
                get(OrePrefixes.plate, Materials.Iridium, 8),
                get(OrePrefixes.foil, Materials.Polybenzimidazole, 32))
            .fluidInputs(Materials.TungstenSteel.getMolten(576))
            .itemOutputs(ItemList.Armor_Frame_Adaptive.get(1))
            .duration(200)
            .eut(TierEU.RECIPE_IV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .circuit(10)
            .itemInputs(
                ItemList.Armor_Frame_Heavy.get(1),
                ItemList.Electric_Piston_IV.get(1),
                get(OrePrefixes.plate, Materials.Iridium, 8),
                get(OrePrefixes.foil, Materials.TungstenCarbide, 32))
            .fluidInputs(Materials.TungstenSteel.getMolten(576))
            .itemOutputs(ItemList.Armor_Frame_Tough.get(1))
            .duration(200)
            .eut(TierEU.RECIPE_IV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .circuit(10)
            .itemInputs(
                ItemList.Armor_Frame_Nimble.get(1),
                ItemList.Electric_Piston_ZPM.get(1),
                get(OrePrefixes.plate, Materials.PrismaticNaquadah, 8),
                get(OrePrefixes.foil, Materials.Americium, 64))
            .fluidInputs(Materials.Osmiridium.getMolten(1152))
            .itemOutputs(ItemList.Armor_Frame_Lightning.get(1))
            .duration(200)
            .eut(TierEU.RECIPE_ZPM)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .circuit(10)
            .itemInputs(
                ItemList.Armor_Frame_Adaptive.get(1),
                ItemList.Electric_Piston_ZPM.get(1),
                get(OrePrefixes.plate, Materials.Neutronium, 8),
                get(OrePrefixes.foil, Materials.Americium, 64))
            .fluidInputs(Materials.Osmiridium.getMolten(1152))
            .itemOutputs(ItemList.Armor_Frame_Morphic.get(1))
            .duration(200)
            .eut(TierEU.RECIPE_ZPM)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .circuit(10)
            .itemInputs(
                ItemList.Armor_Frame_Tough.get(1),
                ItemList.Electric_Piston_ZPM.get(1),
                get(OrePrefixes.plate, Materials.Neutronium, 8),
                get(OrePrefixes.foil, Materials.Bedrockium, 64))
            .fluidInputs(Materials.Osmiridium.getMolten(1152))
            .itemOutputs(ItemList.Armor_Frame_Bulwark.get(1))
            .duration(200)
            .eut(TierEU.RECIPE_ZPM)
            .addTo(RecipeMaps.assemblerRecipes);

        GTModHandler.addCraftingRecipe(
            ItemList.ModificationTable.get(1),
            new Object[] { "PCP", "RWR", "PHP", 'P', OrePrefixes.plate.get(Materials.EnergeticAlloy), 'C',
                ItemList.Cover_Screen, 'R', ItemList.Robot_Arm_HV, 'W',
                GTModHandler.getModItem(Mods.Forestry.ID, "factory2", 1, 2), 'H', ItemList.Hull_HV });

        GTValues.RA.stdBuilder()
            .circuit(10)
            .itemInputs(
                get(OrePrefixes.plate, Materials.StainlessSteel, 4),
                get(OrePrefixes.cableGt02, Materials.Electrum, 2),
                get(OrePrefixes.circuit, Materials.HV, 1))
            .fluidInputs(Materials.Gold.getMolten(576))
            .itemOutputs(ItemList.Armor_Chip_T1.get(1))
            .duration(100)
            .eut(TierEU.RECIPE_HV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .circuit(10)
            .itemInputs(
                get(OrePrefixes.plate, Materials.NiobiumTitanium, 8),
                ItemList.Electric_Motor_IV.get(2),
                get(OrePrefixes.circuit, Materials.LuV, 2))
            .fluidInputs(Materials.Tungsten.getMolten(1152))
            .itemOutputs(ItemList.Armor_Chip_T2.get(1))
            .duration(100)
            .eut(TierEU.RECIPE_IV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTModHandler.addCraftingRecipe(
            ItemList.Augment_Soulbound.get(1),
            new Object[] { "DCD", "BPO", "DCD", 'D', OrePrefixes.plate.get(Materials.DarkSteel), 'C',
                GTModHandler.getModItem(Mods.EnderIO.ID, "itemMaterial", 1, 8), 'P', ItemList.Armor_Chip_T1.get(1), 'B',
                new ItemStack(Items.writable_book, 1), 'O',
                GTModHandler.getModItem(Mods.EnderIO.ID, "itemBasicCapacitor", 1, 2) });

        GTModHandler.addCraftingRecipe(
            ItemList.Augment_Hazmat.get(1),
            new Object[] { "HPC", "PRP", "LPB", 'H',
                GTModHandler.getModItem(Mods.IndustrialCraft2.ID, "itemArmorHazmatHelmet", 1, 0), 'C',
                GTModHandler.getModItem(Mods.IndustrialCraft2.ID, "itemArmorHazmatChestplate", 1, 0), 'L',
                GTModHandler.getModItem(Mods.IndustrialCraft2.ID, "itemArmorHazmatLeggings", 1, 0), 'B',
                GTModHandler.getModItem(Mods.IndustrialCraft2.ID, "itemArmorRubBoots", 1, 0), 'P',
                OrePrefixes.plate.get(Materials.Lead), 'R', ItemList.Armor_Chip_T1.get(1) });

        GTModHandler.addCraftingRecipe(
            ItemList.Augment_WaterBreathing.get(1),
            new Object[] { "TST", "PRP", "FCF", 'S',
                GTModHandler.getModItem(Mods.IndustrialCraft2.ID, "itemArmorHazmatHelmet", 1, 0), 'P',
                ItemList.Electric_Pump_HV.get(1), 'F', new ItemStack(Items.fish, 1, 3), 'C',
                OrePrefixes.circuit.get(Materials.HV), 'T', OrePrefixes.pipeSmall.get(Materials.StainlessSteel), 'R',
                ItemList.Armor_Chip_T1.get(1) });

        GTModHandler.addCraftingRecipe(
            ItemList.Augment_Apiarist.get(1),
            new Object[] { "HDC", "MRM", "LDB", 'H', GTModHandler.getModItem(Mods.Forestry.ID, "apiaristHelmet", 1, 0),
                'C', GTModHandler.getModItem(Mods.Forestry.ID, "apiaristChest", 1, 0), 'L',
                GTModHandler.getModItem(Mods.Forestry.ID, "apiaristLegs", 1, 0), 'B',
                GTModHandler.getModItem(Mods.Forestry.ID, "apiaristBoots", 1, 0), 'D',
                GTModHandler.getModItem(Mods.Forestry.ID, "honeyDrop", 1, 0), 'M', ItemList.Electric_Motor_HV.get(1),
                'R', ItemList.Armor_Chip_T1.get(1) });

        GTModHandler.addCraftingRecipe(
            ItemList.Augment_NightVision.get(1),
            new Object[] { "PGP", "ORO", "PCP", 'G',
                GTModHandler.getModItem(Mods.IndustrialCraft2.ID, "itemNightvisionGoggles", 1, 32767), 'P',
                OrePrefixes.plate.get(Materials.StainlessSteel), 'O', OrePrefixes.stick.get(Materials.StainlessSteel),
                'C', OrePrefixes.circuit.get(Materials.HV), 'R', ItemList.Armor_Chip_T1.get(1) });

        GTModHandler.addCraftingRecipe(
            ItemList.Augment_Jetpack.get(1),
            new Object[] { "PJP", "ORO", "PCP", 'J',
                GTModHandler.getModItem(Mods.GraviSuite.ID, "advJetpack", 1, 32767), 'P',
                OrePrefixes.plate.get(Materials.TungstenSteel), 'O', OrePrefixes.stick.get(Materials.TungstenSteel),
                'C', OrePrefixes.circuit.get(Materials.EV), 'R', ItemList.Armor_Chip_T1.get(1) });

        GTModHandler.addCraftingRecipe(
            ItemList.Augment_FallProtection.get(1),
            new Object[] { "FWF", "PRP", "FWF", 'P', ItemList.Electric_Piston_HV.get(1), 'W',
                new ItemStack(Blocks.wool, 1, 32767), 'F', OrePrefixes.frameGt.get(Materials.Electrum), 'R',
                ItemList.Armor_Chip_T1.get(1) });

        GTModHandler.addCraftingRecipe(
            ItemList.Augment_OmniMovement.get(1),
            new Object[] { "TCT", "CRC", "TCT", 'T', OrePrefixes.plate.get(Materials.TungstenSteel), 'C',
                ItemList.Conveyor_Module_HV.get(1), 'R', ItemList.Armor_Chip_T2.get(1) });

        GTModHandler.addCraftingRecipe(
            ItemList.Augment_SpeedBoost.get(1),
            new Object[] { "VDV", "MRM", "CDC", 'V', OrePrefixes.plate.get(Materials.VibrantAlloy), 'D',
                OrePrefixes.plate.get(Materials.DarkSteel), 'M', ItemList.Electric_Motor_IV.get(1), 'C',
                OrePrefixes.circuit.get(Materials.IV), 'R', ItemList.Armor_Chip_T2.get(1) });

        GTValues.RA.stdBuilder()
            .circuit(10)
            .itemInputs(
                ItemList.Armor_Chip_T2.get(1),
                ItemList.Augment_Jetpack.get(1),
                ItemList.Electric_Motor_IV.get(4),
                ItemList.Field_Generator_IV.get(1),
                get(OrePrefixes.rotor, Materials.HSSS, 4))
            .fluidInputs(MaterialsAlloy.STELLITE.getFluidStack(2304))
            .itemOutputs(ItemList.Augment_VectoredJetpack.get(1))
            .duration(300)
            .eut(TierEU.RECIPE_IV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .circuit(10)
            .itemInputs(
                ItemList.Armor_Chip_T2.get(1),
                get(OrePrefixes.rotor, Materials.Iridium, 4),
                ItemList.Sensor_IV.get(4),
                ItemList.Field_Generator_IV.get(2))
            .fluidInputs(Materials.HSSG.getMolten(4608))
            .itemOutputs(ItemList.Augment_InertiaCanceling.get(1))
            .duration(300)
            .eut(TierEU.RECIPE_IV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .circuit(10)
            .itemInputs(
                ItemList.Armor_Chip_T2.get(1),
                get(OrePrefixes.plateDense, Materials.TungstenCarbide, 4),
                ItemList.Sensor_IV.get(1))
            .fluidInputs(Materials.HSSS.getMolten(576))
            .itemOutputs(ItemList.Augment_KnockbackResistance.get(1))
            .duration(300)
            .eut(TierEU.RECIPE_IV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .circuit(10)
            .itemInputs(
                ItemList.Armor_Chip_T2.get(1),
                GGMaterial.marM200.get(OrePrefixes.spring, 4),
                ItemList.Electric_Piston_IV.get(4),
                ItemList.Sensor_IV.get(1),
                get(OrePrefixes.circuit, Materials.ZPM, 1))
            .fluidInputs(Materials.Palladium.getMolten(1152))
            .itemOutputs(ItemList.Augment_StepAssist.get(1))
            .duration(300)
            .eut(TierEU.RECIPE_IV)
            .addTo(RecipeMaps.assemblerRecipes);

        // Optional IIS upgrades use the same chips and voltage as the other modules in each tier.
        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Armor_Chip_T1.get(1),
                ItemList.Sensor_HV.get(1),
                get(OrePrefixes.stick, Materials.SteelMagnetic, 4),
                get(OrePrefixes.wireGt02, Materials.Copper, 8))
            .fluidInputs(Materials.SolderingAlloy.getMolten(144))
            .itemOutputs(ItemList.Augment_Magnet.get(1))
            .duration(200)
            .eut(TierEU.RECIPE_HV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Armor_Chip_T1.get(1),
                ItemList.Electric_Pump_HV.get(2),
                get(OrePrefixes.plate, Materials.Rubber, 4))
            .fluidInputs(Materials.SolderingAlloy.getMolten(144))
            .itemOutputs(ItemList.Augment_SwimSpeed.get(1))
            .duration(200)
            .eut(TierEU.RECIPE_HV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Armor_Chip_T2.get(1),
                ItemList.Electric_Piston_IV.get(2),
                get(OrePrefixes.spring, Materials.TungstenSteel, 4))
            .fluidInputs(Materials.Tungsten.getMolten(288))
            .itemOutputs(ItemList.Augment_JumpBoost.get(1))
            .duration(400)
            .eut(TierEU.RECIPE_IV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Armor_Chip_T2.get(1),
                ItemList.Electric_Pump_IV.get(1),
                ItemList.FluidRegulator_IV.get(1))
            .fluidInputs(Materials.Milk.getFluid(1_000))
            .itemOutputs(ItemList.Augment_MilkInfusion.get(1))
            .duration(400)
            .eut(TierEU.RECIPE_IV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Armor_Chip_T2.get(1),
                get(OrePrefixes.plate, Materials.TungstenSteel, 4),
                GTModHandler.getModItem(Mods.IndustrialCraft2.ID, "itemPartCarbonPlate", 4, 0),
                ItemList.Electric_Pump_IV.get(2))
            .fluidInputs(new FluidStack(FluidRegistry.getFluid("ic2coolant"), 2_000))
            .itemOutputs(ItemList.Augment_FireImmunity.get(1))
            .duration(400)
            .eut(TierEU.RECIPE_IV)
            .addTo(RecipeMaps.assemblerRecipes);
    }
}
