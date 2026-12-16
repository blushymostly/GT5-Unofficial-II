package gregtech.common.iis;

import static gregtech.api.util.GTOreDictUnificator.get;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidRegistry;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Mods;
import gregtech.api.enums.OreDictNames;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.metatileentity.implementations.MTEBasicMachineWithRecipe.X;
import gregtech.api.objects.OreDictItemStack;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTRecipeConstants;
import gregtech.api.util.recipe.Scanning;
import gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList;

final class IISHistoricalRecipes {

    private static final long BITS = GTModHandler.RecipeBits.NOT_REMOVABLE | GTModHandler.RecipeBits.REVERSIBLE;

    private IISHistoricalRecipes() {}

    static void register() {
        hatches(ItemList.Hull_MV, ItemList.Hatch_Input_MV, ItemList.Hatch_Output_MV, ItemList.Hatch_Output_Bus_MV);
        hatches(ItemList.Hull_HV, ItemList.Hatch_Input_HV, ItemList.Hatch_Output_HV, ItemList.Hatch_Output_Bus_HV);
        hatches(ItemList.Hull_EV, ItemList.Hatch_Input_EV, ItemList.Hatch_Output_EV, ItemList.Hatch_Output_Bus_EV);
        hatches(ItemList.Hull_IV, ItemList.Hatch_Input_IV, ItemList.Hatch_Output_IV, ItemList.Hatch_Output_Bus_IV);
        outputBus(ItemList.Hull_ULV, ItemList.Hatch_Output_Bus_ULV);
        outputBus(ItemList.Hull_LV, ItemList.Hatch_Output_Bus_LV);

        singleBlocks(1, ItemList.Machine_LV_FluidCanner, ItemList.Machine_LV_PlasmaArcFurnace);
        singleBlocks(2, ItemList.Machine_MV_FluidCanner, ItemList.Machine_MV_PlasmaArcFurnace);
        singleBlocks(3, ItemList.Machine_HV_FluidCanner, ItemList.Machine_HV_PlasmaArcFurnace);
        singleBlocks(4, ItemList.Machine_EV_FluidCanner, ItemList.Machine_EV_PlasmaArcFurnace);
        singleBlocks(5, ItemList.Machine_IV_FluidCanner, ItemList.Machine_IV_PlasmaArcFurnace);
        turbine(ItemList.HPSteamTurbine, ItemList.Hull_IV, OrePrefixes.pipeLarge, Materials.Titanium, Materials.IV);
        turbine(ItemList.PlasmaTurbine, ItemList.Hull_UV, OrePrefixes.pipeHuge, Materials.TungstenSteel, Materials.LuV);

        generator(
            ItemList.Generator_Naquadah_Mark_I,
            ItemList.Hull_EV,
            ItemList.Field_Generator_EV,
            Materials.IV,
            OrePrefixes.cableGt04,
            Materials.Aluminium,
            Materials.Uranium235);
        generator(
            ItemList.Generator_Naquadah_Mark_II,
            ItemList.Hull_IV,
            ItemList.Field_Generator_IV,
            Materials.LuV,
            OrePrefixes.cableGt04,
            Materials.Tungsten,
            Materials.Plutonium241);
        generator(
            ItemList.Generator_Plasma_ZPMV,
            ItemList.Hull_UV,
            ItemList.Field_Generator_IV,
            Materials.ZPM,
            OrePrefixes.wireGt04,
            Materials.Naquadah,
            Materials.Americium);

        craft(
            ItemList.Generator_Naquadah_Mark_III,
            "NCN",
            "FMF",
            "WCW",
            'M',
            ItemList.Hull_LuV,
            'F',
            ItemList.Field_Generator_LuV,
            'C',
            OrePrefixes.circuit.get(Materials.ZPM),
            'W',
            OrePrefixes.cableGt04.get(Materials.HSSG),
            'N',
            OrePrefixes.stick.get(Materials.Europium));

        wetTransformer(
            ItemList.WetTransformer_LV_ULV,
            GregtechItemList.Transformer_HA_LV_ULV,
            Materials.Lead,
            Materials.Tin);
        wetTransformer(
            ItemList.WetTransformer_MV_LV,
            GregtechItemList.Transformer_HA_MV_LV,
            Materials.Tin,
            Materials.AnyCopper);
        wetTransformer(
            ItemList.WetTransformer_HV_MV,
            GregtechItemList.Transformer_HA_HV_MV,
            Materials.AnyCopper,
            Materials.Gold);
        wetTransformer(
            ItemList.WetTransformer_EV_HV,
            GregtechItemList.Transformer_HA_EV_HV,
            Materials.Gold,
            Materials.Aluminium);
        wetTransformer(
            ItemList.WetTransformer_IV_EV,
            GregtechItemList.Transformer_HA_IV_EV,
            Materials.Aluminium,
            Materials.Tungsten);
        wetTransformer(
            ItemList.WetTransformer_LuV_IV,
            GregtechItemList.Transformer_HA_LuV_IV,
            Materials.Tungsten,
            Materials.VanadiumGallium);
        wetTransformer(
            ItemList.WetTransformer_ZPM_LuV,
            GregtechItemList.Transformer_HA_ZPM_LuV,
            Materials.VanadiumGallium,
            Materials.Naquadah);
        wetTransformer(
            ItemList.WetTransformer_UV_ZPM,
            GregtechItemList.Transformer_HA_UV_ZPM,
            Materials.Naquadah,
            Materials.NaquadahAlloy);

        transformer(ItemList.Transformer_EV_HV, ItemList.Hull_HV, Materials.Gold, Materials.Aluminium);
        transformer(ItemList.Transformer_IV_EV, ItemList.Hull_EV, Materials.Aluminium, Materials.Tungsten);
        craft(
            ItemList.Casing_Motor,
            "PCP",
            "MSM",
            "PCP",
            'P',
            OrePrefixes.itemCasing.get(Materials.StainlessSteel),
            'C',
            OrePrefixes.circuit.get(Materials.HV),
            'M',
            ItemList.Electric_Motor_HV,
            'S',
            ItemList.Casing_SolidSteel);

        solarCovers();
        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.Emitter_MV.get(1), Materials.Aluminium.getPlates(1))
            .itemOutputs(ItemList.Cover_RedstoneTransmitter.get(1))
            .duration(3200)
            .eut(120)
            .addTo(RecipeMaps.assemblerRecipes);
        portableZpm();
        if (Mods.Railcraft.isModLoaded()) {
            railcraftCircuit(ItemList.ControllerCircuit, "red");
            railcraftCircuit(ItemList.ReceiverCircuit, "green");
            railcraftCircuit(ItemList.SignalCircuit, "yellow");
        }
        IISMechanicalArmorRecipes.register();
        IISQuantumSuitRecipes.register();
        GTModHandler.addShapelessCraftingRecipe(
            ItemList.Cover_RedstoneTransmitterInternal.get(1),
            new Object[] { ItemList.Cover_RedstoneTransmitter });
        GTModHandler.addShapelessCraftingRecipe(
            ItemList.Cover_RedstoneTransmitter.get(1),
            new Object[] { ItemList.Cover_RedstoneTransmitterInternal });

        ItemStack reflector = GTModHandler.getIC2Item("reactorReflectorThick", 1, 1);
        GTModHandler.addCraftingRecipe(
            ItemList.Neutron_Reflector.get(1),
            GTModHandler.RecipeBits.NOT_REMOVABLE,
            new Object[] { "RRR", "RPR", "RRR", 'R', reflector, 'P', OrePrefixes.plateAlloy.get(Materials.Iridium) });
        GTModHandler.addCraftingRecipe(
            ItemList.Neutron_Reflector.get(1),
            GTModHandler.RecipeBits.NOT_REMOVABLE,
            new Object[] { "RBR", "RPR", "RBR", 'R', reflector, 'P', OrePrefixes.plateAlloy.get(Materials.Iridium), 'B',
                OrePrefixes.plate.get(Materials.TungstenCarbide) });

        for (Materials gem : new Materials[] { Materials.Emerald, Materials.Olivine }) {
            GTValues.RA.stdBuilder()
                .itemInputs(ItemList.Circuit_Parts_RawCrystalChip.get(1), get(OrePrefixes.plate, gem, 1))
                .fluidInputs(Materials.Helium.getGas(1000))
                .itemOutputs(ItemList.Circuit_Parts_Crystal_Chip_Elite.get(1))
                .metadata(GTRecipeConstants.COIL_HEAT, 5000)
                .duration(900)
                .eut(480)
                .addTo(RecipeMaps.blastFurnaceRecipes);
        }
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.BorosilicateGlass.getIngots(1), ItemList.Shape_Extruder_Rod.get(0))
            .itemOutputs(ItemList.Circuit_Parts_GlassFiber.get(8))
            .duration(160)
            .eut(96)
            .addTo(RecipeMaps.extruderRecipes);
        shaft(Materials.Iron, ItemList.IC2_ShaftIron, 640);
        shaft(Materials.Steel, ItemList.IC2_ShaftSteel, 1280);
        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.FR_Casing_Sturdy.get(1), Materials.Diamond.getGems(4))
            .fluidInputs(Materials.Water.getFluid(5000))
            .itemOutputs(ItemList.FR_Casing_Hardened.get(1))
            .duration(64)
            .eut(32)
            .addTo(RecipeMaps.assemblerRecipes);
    }

    private static void transformer(ItemList output, ItemList hull, Materials low, Materials high) {
        craft(
            output,
            "KBB",
            "CM ",
            "KBB",
            'M',
            hull,
            'C',
            OrePrefixes.cableGt01.get(high),
            'B',
            OrePrefixes.cableGt01.get(low),
            'K',
            ItemList.Circuit_Parts_Coil);
    }

    private static void portableZpm() {
        // IIS MAX retains the terminal superconductor, with UV as its highest circuit tier.
        Object[] circuit = { OrePrefixes.circuit.get(Materials.UV), 1 };
        GTValues.RA.stdBuilder()
            .metadata(GTRecipeConstants.RESEARCH_ITEM, ItemList.Energy_LapotronicOrb2.get(1))
            .metadata(GTRecipeConstants.SCANNING, new Scanning(288000, 300000))
            .itemInputs(
                Materials.Neutronium.getPlates(16),
                circuit,
                circuit,
                circuit,
                circuit,
                ItemList.Energy_LapotronicOrb2.get(8),
                ItemList.Field_Generator_UV.get(2),
                ItemList.Circuit_Wafer_HPIC.get(64),
                ItemList.Circuit_Wafer_HPIC.get(64),
                ItemList.Circuit_Parts_DiodeSMD.get(16),
                get(OrePrefixes.wireGt01, Materials.SuperconductorUHV, 32))
            .fluidInputs(Materials.SolderingAlloy.getMolten(2880), FluidRegistry.getFluidStack("ic2coolant", 16000))
            .itemOutputs(ItemList.ZPM2.get(1))
            .duration(2000)
            .eut(300000)
            .addTo(GTRecipeConstants.AssemblyLine);
    }

    private static void wetTransformer(ItemList output, GregtechItemList transformer, Materials low, Materials high) {
        GTValues.RA.stdBuilder()
            .itemInputs(
                conductor(OrePrefixes.cableGt16, low, 2),
                conductor(OrePrefixes.cableGt08, high, 1),
                conductor(OrePrefixes.spring, high, 1),
                conductor(OrePrefixes.springSmall, low, 1),
                transformer.get(1),
                ItemList.Electric_Pump_LV.get(1))
            .fluidInputs(Materials.Lubricant.getFluid(2000))
            .itemOutputs(output.get(1))
            .duration(100)
            .eut(30)
            .addTo(RecipeMaps.assemblerRecipes);
    }

    private static Object conductor(OrePrefixes prefix, Materials material, int amount) {
        return material == Materials.AnyCopper ? new OreDictItemStack(
            prefix.get(material)
                .toString(),
            amount) : get(prefix, material, amount);
    }

    private static void railcraftCircuit(ItemList output, String color) {
        for (String dye : new String[] { "dye.watermixed.", "dye.chemical." }) {
            GTValues.RA.stdBuilder()
                .itemInputs(new OreDictItemStack("circuitLV", 1), Materials.Gold.getPlates(1))
                .fluidInputs(FluidRegistry.getFluidStack(dye + "dye" + color, 24))
                .itemOutputs(output.get(1))
                .duration(120)
                .eut(5)
                .addTo(RecipeMaps.assemblerRecipes);
        }
    }

    private static void shaft(Materials material, ItemList output, int duration) {
        GTValues.RA.stdBuilder()
            .itemInputs(get(OrePrefixes.block, material, 1), ItemList.Shape_Extruder_Rod.get(0))
            .itemOutputs(output.get(1))
            .duration(duration)
            .eut(120)
            .addTo(RecipeMaps.extruderRecipes);
    }

    private static void hatches(ItemList hull, ItemList input, ItemList output, ItemList bus) {
        ItemStack glass = new ItemStack(Blocks.glass);
        craft(input, "G", "M", 'G', glass, 'M', hull);
        craft(output, "M", "G", 'G', glass, 'M', hull);
        outputBus(hull, bus);
    }

    private static void outputBus(ItemList hull, ItemList bus) {
        craft(bus, "M", "C", 'M', hull, 'C', OreDictNames.craftingChest);
    }

    private static void singleBlocks(int tier, ItemList canner, ItemList furnace) {
        GTModHandler.addMachineCraftingRecipe(
            canner.get(1),
            new Object[] { "GCG", "GMG", "WPW", 'M', X.HULL, 'P', X.PUMP, 'C', X.CIRCUIT, 'W', X.WIRE, 'G', X.GLASS },
            tier);
        GTModHandler.addMachineCraftingRecipe(
            furnace.get(1),
            new Object[] { "WGW", "CMC", "TPT", 'M', X.HULL, 'P', X.PLATE, 'C', X.BETTER_CIRCUIT, 'W', X.WIRE4, 'T',
                X.PUMP, 'G', OrePrefixes.dust.get(Materials.Graphite) },
            tier);
    }

    private static void turbine(ItemList output, ItemList hull, OrePrefixes pipe, Materials body, Materials circuit) {
        craft(
            output,
            "CPC",
            "PMP",
            "BPB",
            'M',
            hull,
            'B',
            pipe.get(body),
            'C',
            OrePrefixes.circuit.get(circuit),
            'P',
            OrePrefixes.gearGt.get(body));
    }

    private static void generator(ItemList output, ItemList hull, ItemList field, Materials circuit, OrePrefixes cable,
        Materials conductor, Materials fuel) {
        craft(
            output,
            "UCU",
            "FMF",
            "WCW",
            'M',
            hull,
            'F',
            field,
            'C',
            OrePrefixes.circuit.get(circuit),
            'W',
            cable.get(conductor),
            'U',
            OrePrefixes.stick.get(fuel));
    }

    private static void solarCovers() {
        ItemStack pane = new ItemStack(Blocks.glass_pane);
        for (ItemList wafer : new ItemList[] { ItemList.Circuit_Silicon_Wafer, ItemList.Circuit_Silicon_Wafer2,
            ItemList.Circuit_Silicon_Wafer3 }) {
            craft(
                ItemList.Cover_SolarPanel,
                "SGS",
                "CPC",
                'C',
                OrePrefixes.circuit.get(Materials.LV),
                'G',
                pane,
                'P',
                OrePrefixes.plateAlloy.get(Materials.Carbon),
                'S',
                wafer);
        }
        for (ItemList wafer : new ItemList[] { ItemList.Circuit_Silicon_Wafer2, ItemList.Circuit_Silicon_Wafer3 }) {
            craft(
                ItemList.Cover_SolarPanel_8V,
                "SGS",
                "CPC",
                "R R",
                'C',
                OrePrefixes.circuit.get(Materials.MV),
                'G',
                pane,
                'P',
                OrePrefixes.wireGt01.get(Materials.Graphene),
                'S',
                wafer,
                'R',
                OrePrefixes.plate.get(Materials.GalliumArsenide));
            craft(
                ItemList.Cover_SolarPanel_LV,
                "SGS",
                "CPC",
                "R R",
                'C',
                OrePrefixes.circuit.get(Materials.HV),
                'G',
                GTModHandler.getIC2Item("reinforcedGlass", 1),
                'P',
                OrePrefixes.wireGt04.get(Materials.Graphene),
                'S',
                wafer,
                'R',
                OrePrefixes.plate.get(Materials.IndiumGalliumPhosphide));
        }
        craft(
            ItemList.Cover_SolarPanel_8V,
            "SSS",
            "STS",
            "SSS",
            'S',
            ItemList.Cover_SolarPanel,
            'T',
            OrePrefixes.circuit.get(Materials.MV));
        ItemList[] covers = { ItemList.Cover_SolarPanel_8V, ItemList.Cover_SolarPanel_LV, ItemList.Cover_SolarPanel_MV,
            ItemList.Cover_SolarPanel_HV, ItemList.Cover_SolarPanel_EV, ItemList.Cover_SolarPanel_IV,
            ItemList.Cover_SolarPanel_LuV, ItemList.Cover_SolarPanel_ZPM, ItemList.Cover_SolarPanel_UV };
        for (int i = 0; i < covers.length - 1; i++) {
            craft(covers[i + 1], " S ", "STS", " S ", 'S', covers[i], 'T', ItemList.TRANSFORMERS[i]);
        }
    }

    private static void craft(ItemList output, Object... pattern) {
        GTModHandler.addCraftingRecipe(output.get(1), BITS, pattern);
    }
}
