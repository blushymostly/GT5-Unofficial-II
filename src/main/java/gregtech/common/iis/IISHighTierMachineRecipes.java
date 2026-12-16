package gregtech.common.iis;

import static gregtech.api.recipe.RecipeMaps.assemblerRecipes;
import static gregtech.api.util.GTRecipeConstants.AssemblyLine;
import static gregtech.api.util.GTRecipeConstants.RESEARCH_ITEM;
import static gregtech.api.util.GTRecipeConstants.SCANNING;

import net.minecraft.item.ItemStack;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OreDictNames;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.TierEU;
import gregtech.api.metatileentity.implementations.MTEBasicMachineWithRecipe.X;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.GTUtility;
import gregtech.api.util.recipe.Scanning;

/** Restores IIS crafting patterns for the LuV, ZPM and UV single-block machines. */
public final class IISHighTierMachineRecipes {

    private IISHighTierMachineRecipes() {}

    public static void register() {
        add(
            ItemList.AlloySmelterLuV,
            ItemList.AlloySmelterZPM,
            ItemList.AlloySmelterUV,
            "ECE",
            "CMC",
            "WCW",
            'M',
            X.HULL,
            'E',
            X.CIRCUIT,
            'W',
            X.WIRE,
            'C',
            X.COIL_HEATING_DOUBLE);
        add(
            ItemList.AssemblingMachineLuV,
            ItemList.AssemblingMachineZPM,
            ItemList.AssemblingMachineUV,
            "ACA",
            "VMV",
            "WCW",
            'M',
            X.HULL,
            'V',
            X.CONVEYOR,
            'A',
            X.ROBOT_ARM,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE);
        add(
            ItemList.BendingMachineLuV,
            ItemList.BendingMachineZPM,
            ItemList.BendingMachineUV,
            "PwP",
            "CMC",
            "EWE",
            'M',
            X.HULL,
            'E',
            X.MOTOR,
            'P',
            X.PISTON,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE);
        add(
            ItemList.CanningMachineLuV,
            ItemList.CanningMachineZPM,
            ItemList.CanningMachineUV,
            "WPW",
            "CMC",
            "GGG",
            'M',
            X.HULL,
            'P',
            X.PUMP,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE,
            'G',
            X.GLASS);
        add(
            ItemList.CompressorLuV,
            ItemList.CompressorZPM,
            ItemList.CompressorUV,
            " C ",
            "PMP",
            "WCW",
            'M',
            X.HULL,
            'P',
            X.PISTON,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE);
        add(
            ItemList.CuttingMachineLuV,
            ItemList.CuttingMachineZPM,
            ItemList.CuttingMachineUV,
            "WCG",
            "VMB",
            "CWE",
            'M',
            X.HULL,
            'E',
            X.MOTOR,
            'V',
            X.CONVEYOR,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE,
            'G',
            X.GLASS,
            'B',
            OreDictNames.craftingDiamondBlade);
        add(
            ItemList.ElectricFurnaceLuV,
            ItemList.ElectricFurnaceZPM,
            ItemList.ElectricFurnaceUV,
            "ECE",
            "CMC",
            "WCW",
            'M',
            X.HULL,
            'E',
            X.CIRCUIT,
            'W',
            X.WIRE,
            'C',
            X.COIL_HEATING);
        add(
            ItemList.ExtractorLuV,
            ItemList.ExtractorZPM,
            ItemList.ExtractorUV,
            "GCG",
            "EMP",
            "WCW",
            'M',
            X.HULL,
            'E',
            X.PISTON,
            'P',
            X.PUMP,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE,
            'G',
            X.GLASS);
        add(
            ItemList.ExtruderLuV,
            ItemList.ExtruderZPM,
            ItemList.ExtruderUV,
            "CCE",
            "XMP",
            "CCE",
            'M',
            X.HULL,
            'X',
            X.PISTON,
            'E',
            X.CIRCUIT,
            'P',
            X.PIPE,
            'C',
            X.COIL_HEATING_DOUBLE);
        add(
            ItemList.LatheLuV,
            ItemList.LatheZPM,
            ItemList.LatheUV,
            "WCW",
            "EMD",
            "CWP",
            'M',
            X.HULL,
            'E',
            X.MOTOR,
            'P',
            X.PISTON,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE,
            'D',
            OreDictNames.craftingIndustrialDiamond);
        add(
            ItemList.MaceratorLuV,
            ItemList.MaceratorZPM,
            ItemList.MaceratorUV,
            "PEG",
            "WWM",
            "CCW",
            'M',
            X.HULL,
            'E',
            X.MOTOR,
            'P',
            X.PISTON,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE,
            'G',
            OreDictNames.craftingGrinder);
        add(
            ItemList.MicrowaveLuV,
            ItemList.MicrowaveZPM,
            ItemList.MicrowaveUV,
            "LWC",
            "LMR",
            "LEC",
            'M',
            X.HULL,
            'E',
            X.MOTOR,
            'R',
            X.EMITTER,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE,
            'L',
            OrePrefixes.plate.get(Materials.Lead));
        add(
            ItemList.RecyclerLuV,
            ItemList.RecyclerZPM,
            ItemList.RecyclerUV,
            "GCG",
            "PMP",
            "WCW",
            'M',
            X.HULL,
            'P',
            X.PISTON,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE,
            'G',
            OrePrefixes.dust.get(Materials.Glowstone));
        add(
            ItemList.ScannerLuV,
            ItemList.ScannerZPM,
            ItemList.ScannerUV,
            "CTC",
            "WMW",
            "CRC",
            'M',
            X.HULL,
            'T',
            X.EMITTER,
            'R',
            X.SENSOR,
            'C',
            X.BETTER_CIRCUIT,
            'W',
            X.WIRE);
        add(
            ItemList.WiremillLuV,
            ItemList.WiremillZPM,
            ItemList.WiremillUV,
            "EWE",
            "CMC",
            "EWE",
            'M',
            X.HULL,
            'E',
            X.MOTOR,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE);
        add(
            ItemList.CentrifugeLuV,
            ItemList.CentrifugeZPM,
            ItemList.CentrifugeUV,
            "CEC",
            "WMW",
            "CEC",
            'M',
            X.HULL,
            'E',
            X.MOTOR,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE);
        add(
            ItemList.ElectrolyzerLuV,
            ItemList.ElectrolyzerZPM,
            ItemList.ElectrolyzerUV,
            "IGI",
            "IMI",
            "CWC",
            'M',
            X.HULL,
            'E',
            X.MOTOR,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE,
            'I',
            OrePrefixes.wireGt01.get(Materials.Osmium),
            'G',
            X.GLASS);
        add(
            ItemList.ThermalCentrifugeLuV,
            ItemList.ThermalCentrifugeZPM,
            ItemList.ThermalCentrifugeUV,
            "CEC",
            "OMO",
            "WEW",
            'M',
            X.HULL,
            'E',
            X.MOTOR,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE,
            'O',
            X.COIL_HEATING_DOUBLE);
        add(
            ItemList.OreWashingPlantLuV,
            ItemList.OreWashingPlantZPM,
            ItemList.OreWashingPlantUV,
            "RGR",
            "CEC",
            "WMW",
            'M',
            X.HULL,
            'R',
            X.ROTOR,
            'E',
            X.MOTOR,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE,
            'G',
            X.GLASS);
        add(
            ItemList.ChemicalReactorLuV,
            ItemList.ChemicalReactorZPM,
            ItemList.ChemicalReactorUV,
            "GRG",
            "WEW",
            "CMC",
            'M',
            X.HULL,
            'R',
            X.ROTOR,
            'E',
            X.MOTOR,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE,
            'G',
            OrePrefixes.pipeHuge.get(Materials.Polyethylene));
        add(
            ItemList.FluidCannerLuV,
            ItemList.FluidCannerZPM,
            ItemList.FluidCannerUV,
            "GCG",
            "GMG",
            "WPW",
            'M',
            X.HULL,
            'P',
            X.PUMP,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE,
            'G',
            X.GLASS);
        add(
            ItemList.RockBreakerLuV,
            ItemList.RockBreakerZPM,
            ItemList.RockBreakerUV,
            "PED",
            "WMW",
            "GCG",
            'M',
            X.HULL,
            'D',
            OreDictNames.craftingGrinder,
            'E',
            X.MOTOR,
            'P',
            X.PISTON,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE,
            'G',
            X.GLASS);
        add(
            ItemList.MassFabricatorLuV,
            ItemList.MassFabricatorZPM,
            ItemList.MassFabricatorUV,
            "CFC",
            "WMW",
            "CFC",
            'M',
            X.HULL,
            'F',
            X.FIELD_GENERATOR,
            'C',
            X.BETTER_CIRCUIT,
            'W',
            X.WIRE4);
        add(
            ItemList.AmplifabricatorLuV,
            ItemList.AmplifabricatorZPM,
            ItemList.AmplifabricatorUV,
            "WPW",
            "PMP",
            "CPC",
            'M',
            X.HULL,
            'P',
            X.PUMP,
            'C',
            X.BETTER_CIRCUIT,
            'W',
            X.WIRE4);
        add(
            ItemList.ReplicatorLuV,
            ItemList.ReplicatorZPM,
            ItemList.ReplicatorUV,
            "EFE",
            "CMC",
            "EWE",
            'M',
            X.HULL,
            'F',
            X.FIELD_GENERATOR,
            'E',
            X.EMITTER,
            'C',
            X.BETTER_CIRCUIT,
            'W',
            X.WIRE4);
        add(
            ItemList.BreweryLuV,
            ItemList.BreweryZPM,
            ItemList.BreweryUV,
            "GPG",
            "WMW",
            "CBC",
            'M',
            X.HULL,
            'P',
            X.PUMP,
            'B',
            OrePrefixes.stick.get(Materials.Blaze),
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE,
            'G',
            X.GLASS);
        add(
            ItemList.FermenterLuV,
            ItemList.FermenterZPM,
            ItemList.FermenterUV,
            "WPW",
            "GMG",
            "WCW",
            'M',
            X.HULL,
            'P',
            X.PUMP,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE,
            'G',
            X.GLASS);
        add(
            ItemList.FluidExtractorLuV,
            ItemList.FluidExtractorZPM,
            ItemList.FluidExtractorUV,
            "GCG",
            "PME",
            "WCW",
            'M',
            X.HULL,
            'E',
            X.PISTON,
            'P',
            X.PUMP,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE,
            'G',
            X.GLASS);
        add(
            ItemList.FluidSolidifierLuV,
            ItemList.FluidSolidifierZPM,
            ItemList.FluidSolidifierUV,
            "PGP",
            "WMW",
            "CBC",
            'M',
            X.HULL,
            'P',
            X.PUMP,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE,
            'G',
            X.GLASS,
            'B',
            OreDictNames.craftingChest);
        add(
            ItemList.DistilleryLuV,
            ItemList.DistilleryZPM,
            ItemList.DistilleryUV,
            "GBG",
            "CMC",
            "WPW",
            'M',
            X.HULL,
            'P',
            X.PUMP,
            'B',
            X.STICK_DISTILLATION,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE,
            'G',
            X.GLASS);
        add(
            ItemList.ChemicalBathLuV,
            ItemList.ChemicalBathZPM,
            ItemList.ChemicalBathUV,
            "VGW",
            "PGV",
            "CMC",
            'M',
            X.HULL,
            'P',
            X.PUMP,
            'V',
            X.CONVEYOR,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE,
            'G',
            X.GLASS);
        add(
            ItemList.PolarizerLuV,
            ItemList.PolarizerZPM,
            ItemList.PolarizerUV,
            "ZSZ",
            "WMW",
            "ZSZ",
            'M',
            X.HULL,
            'S',
            X.STICK_ELECTROMAGNETIC,
            'Z',
            X.COIL_ELECTRIC,
            'W',
            X.WIRE);
        add(
            ItemList.ElectromagneticSeparatorLuV,
            ItemList.ElectromagneticSeparatorZPM,
            ItemList.ElectromagneticSeparatorUV,
            "VWZ",
            "WMS",
            "CWZ",
            'M',
            X.HULL,
            'S',
            X.STICK_ELECTROMAGNETIC,
            'Z',
            X.COIL_ELECTRIC,
            'V',
            X.CONVEYOR,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE);
        add(
            ItemList.AutoclaveLuV,
            ItemList.AutoclaveZPM,
            ItemList.AutoclaveUV,
            "IGI",
            "IMI",
            "CPC",
            'M',
            X.HULL,
            'P',
            X.PUMP,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE,
            'I',
            X.PLATE,
            'G',
            X.GLASS);
        add(
            ItemList.MixerLuV,
            ItemList.MixerZPM,
            ItemList.MixerUV,
            "GRG",
            "GEG",
            "CMC",
            'M',
            X.HULL,
            'E',
            X.MOTOR,
            'R',
            X.ROTOR,
            'C',
            X.CIRCUIT,
            'G',
            X.GLASS);
        add(
            ItemList.PrecisionLaserEngraverLuV,
            ItemList.PrecisionLaserEngraverZPM,
            ItemList.PrecisionLaserEngraverUV,
            "PEP",
            "CMC",
            "WCW",
            'M',
            X.HULL,
            'E',
            X.EMITTER,
            'P',
            X.PISTON,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE);
        add(
            ItemList.FormingPressLuV,
            ItemList.FormingPressZPM,
            ItemList.FormingPressUV,
            "WPW",
            "CMC",
            "WPW",
            'M',
            X.HULL,
            'P',
            X.PISTON,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE);
        add(
            ItemList.ForgeHammerLuV,
            ItemList.ForgeHammerZPM,
            ItemList.ForgeHammerUV,
            "WPW",
            "CMC",
            "WAW",
            'M',
            X.HULL,
            'P',
            X.PISTON,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE,
            'O',
            X.COIL_HEATING_DOUBLE,
            'A',
            OreDictNames.craftingAnvil);
        add(
            ItemList.FluidHeaterLuV,
            ItemList.FluidHeaterZPM,
            ItemList.FluidHeaterUV,
            "OGO",
            "PMP",
            "WCW",
            'M',
            X.HULL,
            'P',
            X.PUMP,
            'O',
            X.COIL_HEATING_DOUBLE,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE,
            'G',
            X.GLASS);
        add(
            ItemList.SiftingMachineLuV,
            ItemList.SiftingMachineZPM,
            ItemList.SiftingMachineUV,
            "WFW",
            "PMP",
            "CFC",
            'M',
            X.HULL,
            'P',
            X.PISTON,
            'F',
            OreDictNames.craftingFilter,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE);
        add(
            ItemList.ArcFurnaceLuV,
            ItemList.ArcFurnaceZPM,
            ItemList.ArcFurnaceUV,
            "WGW",
            "CMC",
            "PPP",
            'M',
            X.HULL,
            'P',
            X.PLATE,
            'C',
            X.CIRCUIT,
            'W',
            X.WIRE4,
            'G',
            OrePrefixes.dust.get(Materials.Graphite));
        add(
            ItemList.PlasmaArcFurnaceLuV,
            ItemList.PlasmaArcFurnaceZPM,
            ItemList.PlasmaArcFurnaceUV,
            "WGW",
            "CMC",
            "TPT",
            'M',
            X.HULL,
            'P',
            X.PLATE,
            'C',
            X.BETTER_CIRCUIT,
            'W',
            X.WIRE4,
            'T',
            X.PUMP,
            'G',
            OrePrefixes.dust.get(Materials.Graphite));

    }

    public static void registerSupportingRecipes() {
        registerFieldGenerators();
        registerFusionControllers();
        registerInfrastructure();
    }

    private static void registerFieldGenerators() {
        fieldGenerator(
            ItemList.Field_Generator_LV,
            ore(OrePrefixes.dust, Materials.EnderPearl, 1),
            OrePrefixes.wireGt01,
            Materials.LV,
            TierEU.RECIPE_LV);
        fieldGenerator(
            ItemList.Field_Generator_MV,
            ore(OrePrefixes.dust, Materials.EnderEye, 1),
            OrePrefixes.wireGt02,
            Materials.MV,
            TierEU.RECIPE_MV);
        fieldGenerator(
            ItemList.Field_Generator_HV,
            ItemList.QuantumEye.get(1),
            OrePrefixes.wireGt04,
            Materials.HV,
            TierEU.RECIPE_HV);
        fieldGenerator(
            ItemList.Field_Generator_EV,
            ore(OrePrefixes.dust, Materials.NetherStar, 1),
            OrePrefixes.wireGt08,
            Materials.EV,
            TierEU.RECIPE_EV);
        fieldGenerator(
            ItemList.Field_Generator_IV,
            ItemList.QuantumStar.get(1),
            OrePrefixes.wireGt16,
            Materials.IV,
            TierEU.RECIPE_IV);

        ItemStack osmiumWire = GTOreDictUnificator.get(OrePrefixes.wireFine, Materials.Osmium, 64);
        GTValues.RA.stdBuilder()
            .metadata(RESEARCH_ITEM, ItemList.Field_Generator_IV.get(1))
            .metadata(SCANNING, new Scanning(144000, TierEU.RECIPE_EV))
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.HSSG, 1),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.HSSG, 6),
                ItemList.QuantumStar.get(1),
                ItemList.Emitter_LuV.get(4),
                new Object[] { OrePrefixes.circuit.get(Materials.LuV), 8 },
                osmiumWire,
                osmiumWire,
                osmiumWire,
                osmiumWire,
                GTOreDictUnificator.get(OrePrefixes.cableGt01, Materials.YttriumBariumCuprate, 8))
            .fluidInputs(Materials.SolderingAlloy.getMolten(576))
            .itemOutputs(ItemList.Field_Generator_LuV.get(1))
            .duration(600)
            .eut(6000)
            .addTo(AssemblyLine);

        // Ideal IIS Osmium fine-wire ZPM/UV field gens (stock UV uses banned UHV circuits / ElectrumFlux path).
        GTValues.RA.stdBuilder()
            .metadata(RESEARCH_ITEM, ItemList.Field_Generator_LuV.get(1))
            .metadata(SCANNING, new Scanning(144000, TierEU.RECIPE_IV))
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.HSSE, 1),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.HSSE, 6),
                ItemList.QuantumStar.get(2),
                ItemList.Emitter_ZPM.get(4),
                new Object[] { OrePrefixes.circuit.get(Materials.ZPM), 8 },
                osmiumWire,
                osmiumWire,
                osmiumWire,
                osmiumWire,
                osmiumWire,
                osmiumWire,
                osmiumWire,
                osmiumWire,
                GTOreDictUnificator.get(OrePrefixes.cableGt01, Materials.VanadiumGallium, 8))
            .fluidInputs(Materials.SolderingAlloy.getMolten(1152))
            .itemOutputs(ItemList.Field_Generator_ZPM.get(1))
            .duration(600)
            .eut(24000)
            .addTo(AssemblyLine);

        GTValues.RA.stdBuilder()
            .metadata(RESEARCH_ITEM, ItemList.Field_Generator_ZPM.get(1))
            .metadata(SCANNING, new Scanning(144000, TierEU.RECIPE_LuV))
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.Neutronium, 1),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Neutronium, 6),
                ItemList.Gravistar.get(2),
                ItemList.Emitter_UV.get(4),
                new Object[] { OrePrefixes.circuit.get(Materials.UV), 8 },
                osmiumWire,
                osmiumWire,
                osmiumWire,
                osmiumWire,
                osmiumWire,
                osmiumWire,
                osmiumWire,
                osmiumWire,
                GTOreDictUnificator.get(OrePrefixes.cableGt01, Materials.NaquadahAlloy, 8))
            .fluidInputs(Materials.SolderingAlloy.getMolten(2304))
            .itemOutputs(ItemList.Field_Generator_UV.get(1))
            .duration(600)
            .eut(100000)
            .addTo(AssemblyLine);
    }

    private static void fieldGenerator(ItemList output, ItemStack core, OrePrefixes wire, Materials circuitTier,
        long voltage) {
        for (ItemStack circuit : GTOreDictUnificator.getOres(OrePrefixes.circuit.get(circuitTier))) {
            GTValues.RA.stdBuilder()
                .itemInputs(core, ore(wire, Materials.Osmium, 4), GTUtility.copyAmount(4, circuit))
                .itemOutputs(output.get(1))
                .duration(1800)
                .eut(voltage)
                .addTo(assemblerRecipes);
        }
    }

    private static void registerInfrastructure() {
        craft(
            ItemList.Transformer_UV_ZPM,
            "KBB",
            "CM ",
            "KBB",
            'M',
            ItemList.Hull_ZPM,
            'C',
            OrePrefixes.wireGt04.get(Materials.NaquadahAlloy),
            'B',
            OrePrefixes.cableGt01.get(Materials.Naquadah),
            'K',
            ItemList.Circuit_Chip_HPIC);
        craft(
            ItemList.Generator_Plasma_LuV,
            "UCU",
            "FMF",
            "WCW",
            'M',
            ItemList.Hull_ZPM,
            'F',
            ItemList.Field_Generator_EV,
            'C',
            OrePrefixes.circuit.get(Materials.LuV),
            'W',
            OrePrefixes.wireGt04.get(Materials.VanadiumGallium),
            'U',
            OrePrefixes.stick.get(Materials.Europium));
    }

    private static void registerFusionControllers() {
        craft(
            ItemList.Casing_Coil_Superconductor,
            "PPP",
            "PwP",
            "PPP",
            'P',
            OrePrefixes.wireGt02.get(Materials.SuperconductorLuV));
        ItemStack starterWire = ore(OrePrefixes.wireGt01, Materials.SuperconductorLuV, 1);
        fusion(
            ItemList.FusionComputer_LuV,
            starterWire,
            144000,
            TierEU.RECIPE_IV,
            Materials.ZPM,
            ore(OrePrefixes.plate, Materials.Plutonium241, 1),
            ore(OrePrefixes.plate, Materials.NetherStar, 1),
            ItemList.Field_Generator_IV,
            32,
            ore(OrePrefixes.wireGt01, Materials.SuperconductorLuV, 32),
            30000);
        fusion(
            ItemList.FusionComputer_ZPMV,
            ore(OrePrefixes.block, Materials.Europium, 1),
            288000,
            TierEU.RECIPE_LuV,
            Materials.UV,
            ore(OrePrefixes.plate, Materials.Europium, 4),
            null,
            ItemList.Field_Generator_LuV,
            48,
            ore(OrePrefixes.wireGt02, Materials.SuperconductorZPM, 32),
            60000);
        fusion(
            ItemList.FusionComputer_UV,
            ore(OrePrefixes.block, Materials.Americium, 1),
            432000,
            TierEU.RECIPE_ZPM,
            Materials.UV,
            ore(OrePrefixes.plate, Materials.Americium, 4),
            null,
            ItemList.Field_Generator_ZPM,
            64,
            ore(OrePrefixes.wireGt04, Materials.SuperconductorUV, 32),
            90000);
    }

    private static void fusion(ItemList output, ItemStack research, int researchTime, long researchVoltage,
        Materials circuitTier, ItemStack plate, ItemStack additionalPlate, ItemList fieldGenerator, int wafers,
        ItemStack wire, int voltage) {
        Object[] circuit = { OrePrefixes.circuit.get(circuitTier), 1 };
        java.util.List<Object> ingredients = new java.util.ArrayList<>(
            java.util.Arrays.asList(
                ItemList.Casing_Fusion_Coil.get(1),
                circuit,
                circuit,
                circuit,
                circuit,
                plate,
                fieldGenerator.get(2),
                ItemList.Circuit_Wafer_HPIC.get(wafers),
                wire));
        if (additionalPlate != null) ingredients.add(6, additionalPlate);
        GTValues.RA.stdBuilder()
            .metadata(RESEARCH_ITEM, research)
            .metadata(SCANNING, new Scanning(researchTime, researchVoltage))
            .itemInputs(ingredients.toArray())
            .fluidInputs(Materials.SolderingAlloy.getMolten(2880))
            .itemOutputs(output.get(1))
            .duration(1000)
            .eut(voltage)
            .addTo(AssemblyLine);
    }

    private static ItemStack ore(OrePrefixes prefix, Materials material, int amount) {
        return GTOreDictUnificator.get(prefix, material, amount);
    }

    private static void craft(ItemList output, Object... pattern) {
        GTModHandler.addCraftingRecipe(
            output.get(1),
            GTModHandler.RecipeBits.NOT_REMOVABLE | GTModHandler.RecipeBits.REVERSIBLE
                | GTModHandler.RecipeBits.DO_NOT_CHECK_FOR_COLLISIONS,
            pattern);
    }

    private static void add(ItemList luv, ItemList zpm, ItemList uv, Object... pattern) {
        add(luv, 6, pattern);
        add(zpm, 7, pattern);
        add(uv, 8, pattern);
    }

    private static void add(ItemList output, int tier, Object... pattern) {
        Object[] ingredients = pattern.clone();
        for (int slot = 4; slot < ingredients.length; slot += 2) {
            // Use a registered fluid pipe for the former high-tier plastic pipe.
            if (ingredients[slot] == X.PIPE) ingredients[slot] = OrePrefixes.pipeMedium.get(Materials.Polyethylene);
        }
        GTModHandler.addMachineCraftingRecipe(output.get(1), ingredients, tier);
    }
}
