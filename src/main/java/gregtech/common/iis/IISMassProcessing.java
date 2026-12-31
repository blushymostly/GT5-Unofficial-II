package gregtech.common.iis;

import static gregtech.api.util.GTOreDictUnificator.get;
import static gregtech.common.iis.IISMassProduction.assemble;
import static gregtech.common.iis.IISMassProduction.craft;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import cpw.mods.fml.common.registry.GameRegistry;
import bartworks.system.material.WerkstoffLoader;
import goodgenerator.api.recipe.GoodGeneratorRecipeMaps;
import goodgenerator.items.GGMaterial;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.TierEU;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTRecipeConstants;
import gregtech.api.util.recipe.Scanning;
import gtPlusPlus.core.material.MaterialsAlloy;
import gtPlusPlus.core.material.MaterialsElements;
import gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList;

/** GTNH 2.9.3 Mass Processing. Keep the existing machines and adapt missing NH Core recipes to IIS through UV. */
final class IISMassProcessing {

    private IISMassProcessing() {}

    static List<ItemStack> parts() {
        List<ItemStack> result = new ArrayList<>();
        result.add(ItemList.ThermalBoiler.get(1));
        result.add(ItemList.Component_LavaFilter.get(1));
        result.add(kubatech.api.enums.ItemList.ExtremeIndustrialGreenhouse.get(1));
        result.add(goodgenerator.loader.Loaders.YFT.copy());
        result.add(goodgenerator.loader.Loaders.YFH.copy());
        result.add(goodgenerator.util.ItemRefer.YOTTank_Casing.get(1));
        result.add(goodgenerator.util.ItemRefer.YOTTank_Cell_T1.get(1));
        result.add(goodgenerator.util.ItemRefer.Fluid_Storage_Core_T1.get(1));
        add(result, "GoodGenerator", "impreciseUnitCasing", 0);
        add(result, "GoodGenerator", "supercriticalFluidTurbineCasing", 0);
        add(result, "bartworks", "bw.werkstoffblockscasing.01", 32090);
        add(result, "bartworks", "bw.werkstoffblockscasingadvanced.01", 32100);
        add(result, "gregtech", "gt.blockcasings10", 0);
        add(result, "gregtech", "gt.blockcasings10", 13);
        add(result, "gregtech", "gt.blockcasings10", 14);
        add(result, "gregtech", "gt.blockcasings10", 15);
        add(result, "gregtech", "gt.blockcasings10", 3);
        add(result, "gregtech", "gt.blockcasings10", 4);
        add(result, "gregtech", "gt.blockcasings10", 5);
        add(result, "gregtech", "gt.blockcasings10", 9);
        add(result, "gregtech", "gt.blockcasings11", 7);
        add(result, "gregtech", "gt.blockcasings12", 9);
        add(result, "gregtech", "gt.blockcasings13", 2);
        add(result, "gregtech", "gt.blockcasings13", 4);
        add(result, "gregtech", "gt.blockcasings14", 3);
        add(result, "gregtech", "gt.blockcasings14", 4);
        add(result, "gregtech", "gt.blockcasings14", 5);
        add(result, "gregtech", "gt.blockcasings9", 0);
        add(result, "gregtech", "gt.blockfencemetal", 0);
        add(result, "gregtech", "gt.blockframes", 389);
        add(result, "gregtech", "gt.blockglass1", 10);
        add(result, "gregtech", "gt.blockglass1", 6);
        add(result, "gregtech", "gt.blockmachines", 1033);
        add(result, "gregtech", "gt.blockmachines", 12735);
        add(result, "gregtech", "gt.blockmachines", 13532);
        add(result, "gregtech", "gt.blockmachines", 15513);
        add(result, "gregtech", "gt.blockmachines", 15515);
        add(result, "gregtech", "gt.blockmachines", 15516);
        add(result, "gregtech", "gt.blockmachines", 15517);
        add(result, "gregtech", "gt.blockmachines", 15518);
        add(result, "gregtech", "gt.blockmachines", 15538);
        add(result, "gregtech", "gt.blockmachines", 15543);
        add(result, "gregtech", "gt.blockmachines", 15544);
        add(result, "gregtech", "gt.blockmachines", 15547);
        add(result, "gregtech", "gt.blockmachines", 15548);
        add(result, "gregtech", "gt.blockmachines", 15551);
        add(result, "gregtech", "gt.blockmachines", 15554);
        add(result, "gregtech", "gt.blockmachines", 15555);
        add(result, "gregtech", "gt.blockmachines", 15556);
        add(result, "gregtech", "gt.blockmachines", 15563);
        add(result, "gregtech", "gt.blockmachines", 15564);
        add(result, "gregtech", "gt.blockmachines", 15565);
        add(result, "gregtech", "gt.blockmachines", 15569);
        add(result, "gregtech", "gt.blockmachines", 15752);
        add(result, "gregtech", "gt.blockmachines", 30010);
        add(result, "gregtech", "gt.blockmachines", 3005);
        add(result, "gregtech", "gt.blockmachines", 3010);
        add(result, "gregtech", "gt.blockmachines", 3011);
        add(result, "gregtech", "gt.blockmachines", 31021);
        add(result, "gregtech", "gt.blockmachines", 31023);
        add(result, "gregtech", "gt.blockmachines", 31050);
        add(result, "gregtech", "gt.blockmachines", 31051);
        add(result, "gregtech", "gt.blockmachines", 31071);
        add(result, "gregtech", "gt.blockmachines", 31077);
        add(result, "gregtech", "gt.blockmachines", 31150);
        add(result, "gregtech", "gt.blockmachines", 31778);
        add(result, "gregtech", "gt.blockmachines", 31779);
        add(result, "gregtech", "gt.blockmachines", 31780);
        add(result, "gregtech", "gt.blockmachines", 31781);
        add(result, "gregtech", "gt.blockmachines", 31782);
        add(result, "gregtech", "gt.blockmachines", 31783);
        add(result, "gregtech", "gt.blockmachines", 31784);
        add(result, "gregtech", "gt.blockmachines", 32018);
        add(result, "gregtech", "gt.blockmachines", 358);
        add(result, "gregtech", "gt.blockmachines", 359);
        add(result, "gregtech", "gt.blockmachines", 360);
        add(result, "gregtech", "gt.blockmachines", 368);
        add(result, "gregtech", "gt.blockmachines", 687);
        add(result, "gregtech", "gt.blockmachines", 799);
        add(result, "gregtech", "gt.blockmachines", 876);
        add(result, "gregtech", "gt.blockmachines", 963);
        add(result, "gregtech", "gt.blockmachines", 967);
        add(result, "gregtech", "gt.blockmachines", 968);
        add(result, "gregtech", "gt.blockmachines", 995);
        add(result, "gregtech", "gt.blockreinforced", 10);
        add(result, "gregtech", "gt.blocktintedglass", 0);
        add(result, "gregtech", "gt.metaitem.01", 32345);
        add(result, "gregtech", "gt.metaitem.01", 32346);
        add(result, "gregtech", "gt.metaitem.01", 32347);
        add(result, "gregtech", "gt.metaitem.01", 32348);
        add(result, "gregtech", "gt.metaitem.01", 32349);
        add(result, "gregtech", "gt.sheetmetal", 306);
        add(result, "gregtech", "gt.sheetmetal", 324);
        add(result, "gregtech", "gt.sheetmetal", 390);
        add(result, "gregtech", "gt.sheetmetal", 84);
        add(result, "gregtech", "gt.sheetmetal", 86);
        add(result, "miscutils", "MU-metaitem.01", 32152);
        add(result, "miscutils", "blockFrameGtGrisium", 0);
        add(result, "miscutils", "blockFrameGtPikyonium64B", 0);
        add(result, "miscutils", "blockFrameGtWatertightSteel", 0);
        add(result, "miscutils", "gtplusplus.blockcasings.2", 0);
        add(result, "miscutils", "gtplusplus.blockcasings.2", 11);
        add(result, "miscutils", "gtplusplus.blockcasings.2", 12);
        add(result, "miscutils", "gtplusplus.blockcasings.3", 0);
        add(result, "miscutils", "gtplusplus.blockcasings.3", 1);
        add(result, "miscutils", "gtplusplus.blockcasings.3", 10);
        add(result, "miscutils", "gtplusplus.blockcasings.3", 11);
        add(result, "miscutils", "gtplusplus.blockcasings.3", 15);
        add(result, "miscutils", "gtplusplus.blockcasings.3", 2);
        add(result, "miscutils", "gtplusplus.blockcasings.3", 9);
        add(result, "miscutils", "gtplusplus.blockcasings.4", 10);
        add(result, "miscutils", "gtplusplus.blockcasings.5", 2);
        add(result, "miscutils", "gtplusplus.blockcasings.5", 3);
        add(result, "miscutils", "gtplusplus.blockcasings.5", 5);
        add(result, "miscutils", "gtplusplus.blockcasings.5", 6);
        add(result, "miscutils", "gtplusplus.blockspecialcasings.1", 0);
        add(result, "miscutils", "gtplusplus.blockspecialcasings.1", 12);
        add(result, "miscutils", "gtplusplus.blockspecialcasings.1", 13);
        add(result, "miscutils", "gtplusplus.blockspecialcasings.2", 0);
        add(result, "miscutils", "gtplusplus.blockspecialcasings.3", 2);
        add(result, "miscutils", "gtplusplus.blockspecialcasings.3", 6);
        add(result, "miscutils", "gtplusplus.blocktieredcasings.1", 4);
        add(result, "miscutils", "miscutils.blockcasings", 1);
        add(result, "miscutils", "miscutils.blockcasings", 14);
        add(result, "miscutils", "miscutils.blockcasings", 15);
        add(result, "miscutils", "miscutils.blockcasings", 2);
        add(result, "miscutils", "miscutils.blockcasings", 3);
        add(result, "miscutils", "miscutils.blockcasings", 9);
        result.add(GregtechItemList.FishTrap.get(1));
        // Keep the forward alloy chain even if a cheaper recycling route exists.
        for (var alloy : List.of(MaterialsAlloy.TANTALLOY_60, MaterialsAlloy.STELLITE,
            MaterialsAlloy.NITINOL_60, MaterialsAlloy.TUNGSTEN_TITANIUM_CARBIDE)) {
            result.add(alloy.getDust(1));
            result.add(alloy.getHotIngot(1));
            result.add(alloy.getIngot(1));
        }
        return result;
    }

    private static void add(List<ItemStack> parts, String mod, String name, int meta) {
        var item = GameRegistry.findItem(mod, name);
        if (item == null) throw new IllegalStateException("Missing Mass Processing part " + mod + ":" + name);
        parts.add(new ItemStack(item, 1, meta));
    }

    static void register() {
        // IIS has neither RemoteIO lava machines nor the GTNH world accelerators.
        craft(ItemList.ThermalBoiler, "LCL", "GIG", "LCL",
            'L', GregtechItemList.Casing_ThermalContainment.get(1),
            'C', ItemList.Machine_HV_Centrifuge, 'G', OrePrefixes.gearGt.get(Materials.TungstenSteel),
            'I', OrePrefixes.circuit.get(Materials.EV));
        craft(kubatech.api.enums.ItemList.ExtremeIndustrialGreenhouse.get(1), "AZA", "BRB", "AZA",
            'A', ItemList.Field_Generator_EV, 'Z', OrePrefixes.circuit.get(Materials.IV),
            'B', ItemList.Casing_CleanStainlessSteel, 'R', part("EnderIO", "blockFarmStation", 0, 1));

        assemble(TierEU.RECIPE_LV, 10, 0, ItemList.GlassTintedIndustrialWhite.get(1), null,
            get(OrePrefixes.frameGt, Materials.Steel, 1), new ItemStack(Blocks.glass, 4), new ItemStack(Items.dye, 1, 15));

        craft(ItemList.Machine_Multi_IndustrialElectromagneticSeparator, "CBC", "FMF", "CBC",
            'M', ItemList.Machine_IV_ElectromagneticSeparator,
            'B', OrePrefixes.circuit.get(Materials.IV),
            'C', OrePrefixes.plate.get(Materials.TungstenSteel),
            'F', ItemList.Conveyor_Module_IV);
        craft(ItemList.Casing_Electromagnetic_Separator, "PhP", "PFP", "PwP",
            'P', OrePrefixes.plate.get(Materials.TungstenSteel),
            'F', OrePrefixes.frameGt.get(Materials.Titanium));
        craft(ItemList.Hatch_Electromagnet, "CFC", "FMF", "CFC",
            'M', ItemList.Hatch_Input_Bus_IV,
            'C', OrePrefixes.plate.get(Materials.Polytetrafluoroethylene),
            'F', OrePrefixes.stickLong.get(Materials.TungstenSteel));
        craft(ItemList.Machine_Multi_Canner, "CFC", "MAM", "CFC",
            'A', ItemList.Machine_HV_Canner,
            'F', OrePrefixes.circuit.get(Materials.HV),
            'C', OrePrefixes.pipeLarge.get(Materials.Steel),
            'M', ItemList.Electric_Pump_HV);
        craft(ItemList.Machine_Multi_IndustrialExtractor, "CFC", "EAE", "CBC",
            'A', ItemList.Machine_HV_Extractor,
            'F', ItemList.Robot_Arm_HV,
            'C', OrePrefixes.plate.get(Materials.StainlessSteel),
            'E', OrePrefixes.circuit.get(Materials.EV),
            'B', ItemList.Electric_Piston_HV);
        craft(ItemList.Machine_Mass_Solidifier, "CFC", "EAE", "CFC",
            'A', ItemList.Machine_IV_FluidSolidifier,
            'E', ItemList.Electric_Pump_IV,
            'F', OrePrefixes.circuit.get(Materials.LuV),
            'C', MaterialsAlloy.NITINOL_60.getPlate(1));
        craft(ItemList.Casing_Fluid_Solidifier, "PhP", "TFT", "PwP",
            'P', MaterialsAlloy.INCONEL_792.getPlate(1),
            'F', MaterialsAlloy.AQUATIC_STEEL.getFrameBox(1),
            'T', MaterialsAlloy.TALONITE.getPlate(1));
        craft(ItemList.Radiator_Fluid_Solidifier.get(2), "BBB", "BPB", "BKB",
            'P', ItemList.Casing_Fluid_Solidifier,
            'K', ItemList.Electric_Pump_IV,
            'B', MaterialsAlloy.LEAGRISIUM.getPlate(1));
        craft(ItemList.Machine_Multi_IndustrialCompressor, "BCB", "EAE", "CCC",
            'A', ItemList.Machine_EV_Compressor,
            'C', MaterialsAlloy.MARAGING250.getPlate(1),
            'E', OrePrefixes.circuit.get(Materials.IV),
            'B', ItemList.Electric_Piston_EV);
        craft(ItemList.Compressor_Casing, "PhP", "SFS", "PwP",
            'P', GGMaterial.incoloy903.get(OrePrefixes.plate),
            'F', OrePrefixes.frameGt.get(Materials.Titanium),
            'S', OrePrefixes.plate.get(Materials.Steel));
        craft(ItemList.Compressor_Pipe_Casing, "PQP", "QFQ", "PQP",
            'P', GGMaterial.incoloy903.get(OrePrefixes.plate),
            'Q', GGMaterial.incoloy903.get(OrePrefixes.pipeSmall),
            'F', OrePrefixes.gearGt.get(Materials.Titanium));
        craft(ItemList.Machine_Multi_IndustrialBrewery, "TCT", "PMP", "TCT",
            'M', ItemList.Machine_HV_Brewery,
            'P', ItemList.Electric_Pump_HV,
            'T', OrePrefixes.plate.get(Materials.WoodSealed),
            'C', OrePrefixes.circuit.get(Materials.EV));
        craft(ItemList.LATEX, "SPS", "CMC", "SPS",
            'S', get(OrePrefixes.plateDense, Materials.StyreneButadieneRubber, 1L),
            'P', ItemList.Electric_Pump_HV.get(1L),
            'C', OrePrefixes.circuit.get(Materials.EV),
            'M', ItemList.Machine_HV_Assembler.get(1));

        assemble(TierEU.RECIPE_IV, 20, 0, ItemList.Casing_Autoclave.get(1), Materials.StainlessSteel.getMolten(1152),
            get(OrePrefixes.frameGt, Materials.Polytetrafluoroethylene, 1));
        assemble(TierEU.RECIPE_LuV, 30, 0, machine(687, 1), Materials.Polybenzimidazole.getMolten(1152),
            ItemList.AutoclaveLuV.get(2), ItemList.Casing_Autoclave.get(4), get(OrePrefixes.circuit, Materials.LuV, 4),
            MaterialsAlloy.NITINOL_60.getPlate(8));

        assemble(TierEU.RECIPE_IV, 30, 0, ItemList.Electromagnet_Iron.get(1), Materials.Cobalt.getMolten(1152),
            get(OrePrefixes.ring, Materials.IronMagnetic, 8), ItemList.IV_Coil.get(8),
            get(OrePrefixes.wireGt02, Materials.SuperconductorIV, 16));
        line(TierEU.RECIPE_LuV, magnet(0), magnet(1), 60,
            magnet(0), get(OrePrefixes.ring, Materials.SteelMagnetic, 16),
            ItemList.LuV_Coil.get(16), ItemList.Field_Generator_LuV.get(2),
            get(OrePrefixes.wireGt02, Materials.SuperconductorLuV, 32));
        line(TierEU.RECIPE_ZPM, magnet(1), magnet(2), 120,
            magnet(1), get(OrePrefixes.ring, Materials.NeodymiumMagnetic, 24),
            ItemList.ZPM_Coil.get(24), ItemList.Field_Generator_ZPM.get(4),
            get(OrePrefixes.wireGt02, Materials.SuperconductorZPM, 32));
        line(TierEU.RECIPE_UV, magnet(2), magnet(3), 180,
            magnet(2), get(OrePrefixes.ring, Materials.SamariumMagnetic, 32),
            ItemList.UV_Coil.get(32), ItemList.Field_Generator_UV.get(6),
            get(OrePrefixes.wireGt02, Materials.SuperconductorUV, 32));
        line(TierEU.RECIPE_UV, magnet(3), magnet(4), 240,
            magnet(3), get(OrePrefixes.ring, Materials.SamariumMagnetic, 40),
            ItemList.UV_Coil.get(40), ItemList.Field_Generator_UV.get(8),
            get(OrePrefixes.wireGt02, Materials.SuperconductorUV, 32));
        casings();

        // Solidifier Hatch IV
        assemble(TierEU.RECIPE_IV, 60, 22, machine(31784, 1), Materials.SolderingAlloy.getMolten(1152),
            machine(31783, 1), ItemList.Electric_Pump_IV.get(4), ItemList.Machine_IV_FluidSolidifier.get(2),
            get(OrePrefixes.circuit, Materials.IV, 4), Materials.TungstenSteel.getPlates(16));
        // Chisel Bus II
        assemble(TierEU.RECIPE_IV, 60, 17, machine(31779, 1), Materials.SolderingAlloy.getMolten(1152),
            machine(31778, 1), ItemList.Robot_Arm_IV.get(4), ItemList.Electric_Piston_IV.get(2),
            get(OrePrefixes.circuit, Materials.IV, 4), Materials.TungstenSteel.getPlates(16));
        // Cryotheum Cooling Hatch
        assemble(TierEU.RECIPE_IV, 60, 2, machine(967, 1), Materials.SolderingAlloy.getMolten(1152),
            ItemList.Hatch_Input_IV.get(1), ItemList.Electric_Pump_IV.get(4), ItemList.Hatch_Input_IV.get(2),
            get(OrePrefixes.circuit, Materials.IV, 4), Materials.TungstenSteel.getPlates(16));
        // Reservoir Hatch
        assemble(TierEU.RECIPE_IV, 60, 22, machine(31071, 1), Materials.SolderingAlloy.getMolten(1152),
            ItemList.Hatch_Input_IV.get(1), ItemList.Electric_Pump_IV.get(4), ItemList.Machine_IV_ChemicalBath.get(2),
            get(OrePrefixes.circuit, Materials.IV, 4), Materials.TungstenSteel.getPlates(16));
        // Data Orb Repository
        assemble(TierEU.RECIPE_LuV, 60, 2, machine(31051, 1), Materials.SolderingAlloy.getMolten(1152),
            ItemList.Hatch_Input_Bus_IV.get(1), ItemList.Sensor_LuV.get(4), ItemList.Tool_DataOrb.get(2),
            get(OrePrefixes.circuit, Materials.LuV, 4), Materials.TungstenSteel.getPlates(16));
        // Dangote Distillus: the chemical plant is unavailable in IIS.
        assemble(TierEU.RECIPE_LuV, 600, 0, machine(31021, 1), Materials.Bronze.getMolten(64 * 144),
            machine(1126, 2), ItemList.Casing_IV.get(16), get(OrePrefixes.circuit, Materials.LuV, 8),
            Materials.StainlessSteel.getPlates(32), Materials.Kanthal.getPlates(16),
            Materials.SolderingAlloy.getIngots(16));

        // Zhuhai Fishing Port
        var trap = GregtechItemList.FishTrap.get(1);
        GTModHandler.addCraftingRecipe(trap, GTModHandler.RecipeBits.NOT_REMOVABLE,
            new Object[] { "BRB", "SFS", "BRB", 'B', Blocks.iron_bars, 'R', Items.string,
                'S', OrePrefixes.stick.get(Materials.Steel), 'F', Items.fishing_rod });
        craft(ItemList.FishingPort, "PCP", "WFW", "PCP", 'P', OrePrefixes.plate.get(Materials.StainlessSteel),
            'C', OrePrefixes.circuit.get(Materials.IV), 'W', OrePrefixes.wireFine.get(Materials.Electrum), 'F', trap);

        // Cryogenic Freezer
        assemble(TierEU.RECIPE_IV, 10, 0, machine(15565, 1), null,
            part("miscutils", "gtplusplus.blockcasings.3", 10, 1),
            get(OrePrefixes.plateDouble, Materials.TungstenSteel, 2),
            get(OrePrefixes.gearGt, Materials.Titanium, 2), ItemList.Electric_Piston_IV.get(2),
            get(OrePrefixes.circuit, Materials.LuV, 1), ItemList.Sensor_IV.get(1));

        // Industrial Sledgehammer
        assemble(TierEU.RECIPE_IV, 30, 0, machine(15555, 1), Materials.TungstenSteel.getMolten(12 * 144),
            ItemList.Hull_IV.get(2), ItemList.Machine_IV_Hammer.get(1), MaterialsAlloy.MARAGING300.getPlate(8),
            get(OrePrefixes.bolt, Materials.Titanium, 32), get(OrePrefixes.wireFine, Materials.Platinum, 32),
            get(OrePrefixes.circuit, Materials.IV, 4));

        // Precise Auto-Assembler
        assemble(TierEU.RECIPE_IV, 90, 0, machine(32018, 1), Materials.Palladium.getMolten(8 * 144),
            ItemList.Robot_Arm_IV.get(4), get(OrePrefixes.circuit, Materials.LuV, 4), ItemList.Tool_DataOrb.get(3),
            get(OrePrefixes.cableGt08, Materials.Titanium, 4), get(OrePrefixes.gearGt, Materials.TungstenSteel, 4),
            get(OrePrefixes.plateDouble, Materials.Titanium, 2), get(OrePrefixes.plateAlloy, Materials.Iridium, 2),
            get(OrePrefixes.bolt, Materials.Electrum, 48));

        // Utupu-Tanuri
        assemble(TierEU.RECIPE_LuV, 720, 0, machine(995, 1), Materials.TungstenSteel.getMolten(20 * 144),
            part("miscutils", "gtplusplus.blockcasings.4", 10, 1),
            get(OrePrefixes.wireGt16, Materials.YttriumBariumCuprate, 4), ItemList.Robot_Arm_EV.get(4),
            MaterialsAlloy.STELLITE.getPlate(8), get(OrePrefixes.circuit, Materials.LuV, 8));

        // Matter Fabrication CPU uses a crafting table, without a scanner.
        GTModHandler.addCraftingRecipe(machine(799, 1),
            GTModHandler.RecipeBits.NOT_REMOVABLE,
            new Object[] { "PCP", "WHW", "PCP", 'P', MaterialsAlloy.NITINOL_60.getPlate(1),
                'C', OrePrefixes.circuit.get(Materials.LuV), 'W', OrePrefixes.cableGt04.get(Materials.NaquadahAlloy),
                'H', ItemList.Casing_UV });

        megaChemicalReactor();
        thermal(true);
        thermal(false);

        // Integrated Ore Factory: cap the UHV components and UEV circuits at UV.
        controller(15564, ItemList.Machine_IV_OreWasher.get(1), TierEU.RECIPE_ZPM, 150, TierEU.RECIPE_UV,
            new FluidStack[] { Materials.SolderingAlloy.getMolten(2880), Materials.Naquadria.getMolten(1440) },
            ItemList.Hull_UV.get(1), ItemList.Electric_Motor_UV.get(32), ItemList.Electric_Piston_UV.get(8),
            ItemList.Electric_Pump_UV.get(16), ItemList.Conveyor_Module_UV.get(8), ItemList.Robot_Arm_UV.get(8),
            get(OrePrefixes.circuit, Materials.UV, 4), get(OrePrefixes.wireGt04, Materials.NaquadahAlloy, 32),
            get(OrePrefixes.pipeMedium, Materials.Polybenzimidazole, 64), ItemList.Component_Grinder_Diamond.get(64),
            get(OrePrefixes.plateDouble, Materials.StainlessSteel, 32), get(OrePrefixes.rotor, Materials.Chrome, 16));

        // Mega Alloy Blast Smelter: combine the disabled ABS's smelting and alloying stages.
        controller(31150, machine(963, 1), TierEU.RECIPE_ZPM, 140, TierEU.RECIPE_UV,
            new FluidStack[] { Materials.NaquadahAlloy.getMolten(1152), Materials.Osmiridium.getMolten(1296),
                Materials.SolderingAlloy.getMolten(1440) },
            machine(1000, 64), machine(1000, 64), machine(205, 64), machine(205, 64),
            ItemList.UV_Coil.get(16), ItemList.Conveyor_Module_UV.get(4), get(OrePrefixes.circuit, Materials.UV, 8),
            get(OrePrefixes.circuit, Materials.ZPM, 16), ItemList.Field_Generator_UV.get(16),
            Materials.NaquadahAlloy.getPlates(16), get(OrePrefixes.screw, Materials.NaquadahAlloy, 32));

        // Spinmatron-2737
        controller(1033, machine(15512, 1), TierEU.RECIPE_EV, 60, TierEU.RECIPE_ZPM,
            new FluidStack[] { Materials.Osmiridium.getMolten(2304), Materials.SolderingAlloy.getMolten(1440),
                Materials.Lubricant.getFluid(4000) },
            machine(15512, 64), machine(15525, 4), machine(30010, 4), get(OrePrefixes.circuit, Materials.UV, 4),
            get(OrePrefixes.rotor, Materials.TungstenSteel, 4), get(OrePrefixes.rotor, Materials.Titanium, 4),
            get(OrePrefixes.rotor, Materials.Chrome, 4), get(OrePrefixes.rotor, Materials.StainlessSteel, 4),
            ItemList.Electric_Motor_ZPM.get(4), ItemList.Electric_Pump_ZPM.get(4),
            get(OrePrefixes.screw, Materials.NaquadahAlloy, 16), get(OrePrefixes.wireGt04, Materials.SuperconductorZPM, 16));

        // Elemental Duplicator
        controller(31050, ItemList.Machine_IV_Replicator.get(1), TierEU.RECIPE_LuV, 150, TierEU.RECIPE_UV,
            new FluidStack[] { Materials.NaquadahAlloy.getMolten(4608), Materials.Iridium.getMolten(2304),
                Materials.Osmiridium.getMolten(2304), Materials.SolderingAlloy.getMolten(18432) },
            ItemList.Hull_ZPM.get(4), ItemList.Field_Generator_IV.get(16), ItemList.Electric_Motor_ZPM.get(16),
            ItemList.Electric_Piston_ZPM.get(4), ItemList.Field_Generator_LuV.get(2),
            Materials.NaquadahAlloy.getPlates(16), get(OrePrefixes.screw, Materials.NaquadahAlloy, 32),
            get(OrePrefixes.bolt, Materials.Osmiridium, 32), get(OrePrefixes.stick, Materials.TungstenSteel, 10),
            get(OrePrefixes.circuit, Materials.UV, 20), ItemList.Tool_DataOrb.get(32), ItemList.Emitter_ZPM.get(1));
    }

    private static void casings() {
        GTValues.RA.stdBuilder()
            .itemInputs(get(OrePrefixes.plate, Materials.WoodSealed, 6),
                get(OrePrefixes.frameGt, Materials.StainlessSteel, 1))
            .itemOutputs(ItemList.Casing_Reinforced_Wood.get(1))
            .duration(50)
            .eut(TierEU.RECIPE_LV / 2)
            .addTo(RecipeMaps.assemblerRecipes);

        // Replace NH Core mica foil with high-temperature insulation.
        assemble(TierEU.RECIPE_EV, 20, 0, ItemList.Casing_Insulated_Fluid_Pipe.get(1), null,
            get(OrePrefixes.pipeLarge, Materials.Titanium, 1), get(OrePrefixes.pipeMedium, Materials.Titanium, 1),
            get(OrePrefixes.foil, Materials.Polytetrafluoroethylene, 16), Materials.StainlessSteel.getPlates(4),
            get(OrePrefixes.ring, Materials.Aluminium, 2));

        // The IIS coolant loop uses nitrogen instead of Thermal Foundation cryotheum.
        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.Casing_FrostProof.get(4), new ItemStack(Items.snowball, 64),
                Materials.Aluminium.getPlates(2), get(OrePrefixes.gearGt, Materials.Titanium, 2))
            .itemOutputs(ItemList.CasingFridge.get(4))
            .fluidInputs(Materials.Helium.getGas(4000), Materials.Nitrogen.getGas(1000),
                Materials.TungstenSteel.getMolten(288))
            .duration(100)
            .eut(TierEU.RECIPE_ZPM)
            .metadata(GTRecipeConstants.PRECISE_ASSEMBLER_CASING_TIER, 1)
            .addTo(GoodGeneratorRecipeMaps.preciseAssemblerRecipes);
        assemble(TierEU.RECIPE_LuV, 5, 0, ItemList.Coolant_Duct_Casing.get(1), Materials.Nitrogen.getGas(16000),
            ItemList.Casing_Pipe_TungstenSteel.get(1), ItemList.Electric_Pump_LuV.get(2),
            get(OrePrefixes.plateDense, Materials.Aluminium, 8), ItemList.Reactor_Coolant_He_3.get(1),
            ItemList.Reactor_Coolant_He_3.get(1), ItemList.Reactor_Coolant_He_3.get(1),
            get(OrePrefixes.pipeMedium, Materials.Titanium, 2), get(OrePrefixes.pipeMedium, Materials.TungstenSteel, 2),
            get(OrePrefixes.pipeMedium, Materials.StainlessSteel, 2));

        // The original NaK cell and Energy Crystal alloy are unavailable in IIS.
        GTModHandler.addCraftingRecipe(GregtechItemList.Casing_AdvancedVacuum.get(1),
            GTModHandler.RecipeBits.NOT_REMOVABLE,
            new Object[] { "PGP", "AFA", "PGP", 'P', MaterialsAlloy.LEAGRISIUM.getPlateDouble(1),
                'G', MaterialsAlloy.INCOLOY_MA956.getGear(1), 'A', ItemList.Reactor_Coolant_He_6,
                'F', MaterialsAlloy.NITINOL_60.getFrameBox(1) });
        assemble(TierEU.RECIPE_LuV, 60, 0, GregtechItemList.Casing_Vacuum_Furnace.get(1),
            Materials.TungstenSteel.getMolten(1152), GregtechItemList.Casing_Multi_Use.get(1),
            ItemList.Casing_Coil_Nichrome.get(1), ItemList.Electric_Piston_HV.get(2),
            MaterialsAlloy.ZERON_100.getPlate(4), MaterialsAlloy.INCOLOY_MA956.getGear(2));
        assemble(TierEU.RECIPE_IV, 120, 0, GregtechItemList.Casing_Autocrafter.get(1),
            Materials.TungstenSteel.getMolten(576), GregtechItemList.Casing_Multi_Use.get(1),
            ItemList.Block_IridiumTungstensteel.get(1), get(OrePrefixes.circuit, Materials.MV, 16),
            MaterialsAlloy.INCONEL_625.getScrew(32), get(OrePrefixes.bolt, Materials.Electrum, 12),
            MaterialsAlloy.ZERON_100.getPlate(8));

        // The containment casing has no dedicated recipe in the GTNH machine loaders.
        assemble(TierEU.RECIPE_ZPM, 20, 0, GregtechItemList.Casing_Containment.get(1),
            Materials.NaquadahAlloy.getMolten(576), GregtechItemList.Casing_MatterFab.get(1),
            Materials.NaquadahAlloy.getPlates(4), ItemList.Field_Generator_ZPM.get(1));

        assemble(TierEU.RECIPE_IV, 40, 0, part("GoodGenerator", "impreciseUnitCasing", 0, 2),
            GGMaterial.zircaloy4.getMolten(576), ItemList.Casing_LuV.get(3), ItemList.Robot_Arm_EV.get(2),
            get(OrePrefixes.cableGt02, Materials.VanadiumGallium, 2), GGMaterial.marM200.get(OrePrefixes.plateDouble, 2),
            get(OrePrefixes.circuit, Materials.EV, 1), MaterialsElements.getInstance().RUTHENIUM.getBolt(32),
            get(OrePrefixes.gearGtSmall, Materials.Platinum, 8));

        assemble(TierEU.RECIPE_LuV, 5, 0, ItemList.Spinmatron_Casing.get(1), null,
            GregtechItemList.Casing_Centrifuge1.get(1), WerkstoffLoader.HDCS.get(OrePrefixes.plate, 6));
        assemble(TierEU.RECIPE_LuV, 10, 0, ItemList.Spinmatron_Chamber_Grate.get(1), null,
            GregtechItemList.Casing_SifterGrate.get(1), get(OrePrefixes.stick, Materials.NaquadahEnriched, 6));
    }

    private static void megaChemicalReactor() {
        controller(15515, machine(1169, 1), TierEU.RECIPE_LuV, 60,
            TierEU.RECIPE_LuV / 2, new FluidStack[] { Materials.Lubricant.getFluid(16000),
                Materials.SolderingAlloy.getMolten(1440), Materials.Naquadah.getMolten(576) },
            machine(1169, 64), ItemList.IndustrialMixer.get(4),
            get(OrePrefixes.circuit, Materials.LuV, 4),
            ItemList.Casing_Chemically_Inert.get(8),
            ItemList.Electric_Pump_LuV.get(4), ItemList.FluidRegulator_LuV.get(4),
            ItemList.Machine_IV_ChemicalReactor.get(2),
            get(OrePrefixes.wireGt02, Materials.SuperconductorLuV, 16));
    }

    private static void thermal(boolean cold) {
        int base = cold ? 1002 : 1000;
        controller(cold ? 15518 : 15517, machine(base, 1), TierEU.RECIPE_ZPM, 140, TierEU.RECIPE_ZPM / 2,
            new FluidStack[] { cold ? Materials.Nitrogen.getGas(256000) : Materials.Argon.getGas(256000),
                Materials.SolderingAlloy.getMolten(1440), Materials.Lubricant.getFluid(16000) },
            machine(base, 64), machine(cold ? 15565 : 963, 8), get(OrePrefixes.circuit, Materials.UV, 8),
            cold ? ItemList.Coolant_Duct_Casing.get(4) : part("gregtech", "gt.blockcasings14", 3, 4),
            get(OrePrefixes.stick, cold ? Materials.Aluminium : Materials.Tungsten, 32),
            ItemList.Electric_Pump_ZPM.get(8), ItemList.FluidRegulator_ZPM.get(8),
            get(OrePrefixes.wireGt02, Materials.SuperconductorZPM, 16),
            get(OrePrefixes.foil, Materials.Polybenzimidazole, 16),
            get(OrePrefixes.plateSuperdense, cold ? Materials.Titanium : Materials.TungstenSteel, 8),
            get(OrePrefixes.plateSuperdense, Materials.Aluminium, 8));
    }

    private static void controller(int id, ItemStack sample, long scanPower, int scanSeconds, long power,
        FluidStack[] fluids, ItemStack... inputs) {
        GTValues.RA.stdBuilder()
            .metadata(GTRecipeConstants.RESEARCH_ITEM, sample)
            .metadata(GTRecipeConstants.SCANNING, new Scanning(scanSeconds * 20, (int) scanPower))
            .itemInputs(inputs)
            .fluidInputs(fluids)
            .itemOutputs(machine(id, 1))
            .duration(1200)
            .eut(power)
            .addTo(GTRecipeConstants.AssemblyLine);
    }

    private static ItemStack machine(int id, int count) {
        return part("gregtech", "gt.blockmachines", id, count);
    }

    private static ItemStack magnet(int index) {
        return part("gregtech", "gt.metaitem.01", 32345 + index, 1);
    }

    private static ItemStack part(String mod, String name, int meta, int count) {
        return new ItemStack(GameRegistry.findItem(mod, name), count, meta);
    }

    private static void line(long power, ItemStack research, ItemStack output, int seconds, ItemStack... inputs) {
        GTValues.RA.stdBuilder()
            .metadata(GTRecipeConstants.RESEARCH_ITEM, research)
            .metadata(GTRecipeConstants.SCANNING, new Scanning(1200, (int) power))
            .itemInputs(inputs)
            .fluidInputs(Materials.SolderingAlloy.getMolten(2304), Materials.VanadiumGallium.getMolten(2304))
            .itemOutputs(output)
            .duration(seconds * 20)
            .eut(power)
            .addTo(GTRecipeConstants.AssemblyLine);
    }
}
