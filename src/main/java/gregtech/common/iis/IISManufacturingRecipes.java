package gregtech.common.iis;

import static gregtech.api.recipe.RecipeMaps.assemblerRecipes;
import static gregtech.api.util.GTOreDictUnificator.get;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;

import detrav.enums.IDDetraveMetaGeneratedTool01;
import detrav.items.DetravMetaGeneratedTool01;
import gregtech.api.GregTechAPI;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Mods;
import gregtech.api.enums.OreDictNames;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.TierEU;
import gregtech.api.objects.OreDictItemStack;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.util.AssemblyLineUtils;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTRecipeBuilder;
import gregtech.api.util.GTUtility;
import tectech.recipe.TecTechRecipeMaps;

/** Manufacturing recipes for the IIS pack without NewHorizonsCoreMod. */
public final class IISManufacturingRecipes {

    private static final long CRAFTING_BITS = GTModHandler.RecipeBits.NOT_REMOVABLE
        | GTModHandler.RecipeBits.REVERSIBLE;

    // GTTweaker cannot set cleanroom metadata. Match GTNH by output, including SoC and batch routes.
    private static final List<ItemList> CLEANROOM_OUTPUTS = List.of(
        ItemList.Circuit_Microprocessor,
        ItemList.Circuit_Processor,
        ItemList.Circuit_Computer,
        ItemList.Tool_DataStick,
        ItemList.Circuit_Data,
        ItemList.Circuit_Elite,
        ItemList.Circuit_Nanoprocessor,
        ItemList.Circuit_Nanocomputer,
        ItemList.Tool_DataOrb,
        ItemList.Circuit_Elitenanocomputer,
        ItemList.Circuit_Master,
        ItemList.Circuit_Quantumprocessor,
        ItemList.Circuit_Quantumcomputer,
        ItemList.Circuit_Masterquantumcomputer,
        ItemList.Circuit_Quantummainframe,
        ItemList.Circuit_Crystalprocessor,
        ItemList.Circuit_Crystalcomputer,
        ItemList.Circuit_Ultimatecrystalcomputer,
        ItemList.Circuit_Crystalmainframe,
        ItemList.Circuit_Neuroprocessor,
        ItemList.Circuit_Wetwarecomputer,
        ItemList.Circuit_Wetwaresupercomputer,
        ItemList.Energy_LapotronicOrb,
        ItemList.Energy_LapotronicOrb2);

    public static void applyCircuitCleanroom(GTRecipeBuilder builder) {
        if (Mods.NewHorizonsCoreMod.isModLoaded() || builder.getItemOutputs() == null) return;
        ItemStack output = builder.getItemOutput(0);
        if (output == null) return;
        for (ItemList item : CLEANROOM_OUTPUTS) {
            if (item.hasBeenSet() && item.isStackEqual(output, false, true)) {
                builder.requiresCleanRoom();
                return;
            }
        }
    }

    private IISManufacturingRecipes() {}

    public static void register() {
        registerPowerHatches();
        registerHatchComponents();
        registerMaxIO();
        registerHighPressureMachines();
        registerHighPressurePipes();
        registerElectricProspectors();
        drill(ItemList.OilDrill1, ItemList.Hull_MV, Materials.Steel, Materials.MV, ItemList.Electric_Motor_MV);
        drill(ItemList.OilDrill2, ItemList.OilDrill1, Materials.Titanium, Materials.HV, ItemList.Electric_Motor_HV);
        drill(
            ItemList.OilDrill3,
            ItemList.OilDrill2,
            Materials.TungstenSteel,
            Materials.EV,
            ItemList.Electric_Motor_EV);
        drill(ItemList.OreDrill1, ItemList.Hull_EV, Materials.Titanium, Materials.EV, ItemList.Electric_Motor_EV);
        drill(
            ItemList.OreDrill2,
            ItemList.OreDrill1,
            Materials.TungstenSteel,
            Materials.IV,
            ItemList.Electric_Motor_IV);
        drill(ItemList.OreDrill3, ItemList.OreDrill2, Materials.Osmiridium, Materials.LuV, ItemList.Electric_Motor_LuV);
        drill(ItemList.OreDrill4, ItemList.OreDrill3, Materials.Tritanium, Materials.ZPM, ItemList.Electric_Motor_ZPM);

        coil(ItemList.Casing_Coil_Cupronickel, Materials.Cupronickel);
        coil(ItemList.Casing_Coil_Kanthal, Materials.Kanthal);
        coil(ItemList.Casing_Coil_Nichrome, Materials.Nichrome);
        // ItemList keeps the legacy TungstenSteel id; display/lang/recycling use TPV-Alloy (GTNH #1622).
        coil(ItemList.Casing_Coil_TungstenSteel, Materials.TPV);
        coil(ItemList.Casing_Coil_HSSG, Materials.HSSG);
        coil(ItemList.Casing_Coil_Naquadah, Materials.Naquadah);
        coil(ItemList.Casing_Coil_NaquadahAlloy, Materials.NaquadahAlloy);
        coil(ItemList.Casing_Coil_Superconductor, Materials.SuperconductorLuV);

        GTModHandler.addCraftingRecipe(
            ItemList.Casing_Firebricks.get(2),
            CRAFTING_BITS,
            new Object[] { "BB", "BB", 'B', ItemList.Firebrick });
        GTModHandler.addCraftingRecipe(
            ItemList.Casing_Pyrolyse.get(2),
            CRAFTING_BITS,
            new Object[] { "PhP", "PFP", "PwP", 'P', OrePrefixes.plate.get(Materials.WroughtIron), 'F',
                OrePrefixes.frameGt.get(Materials.Iron) });
        GTModHandler.addCraftingRecipe(
            ItemList.Casing_Vent.get(2),
            CRAFTING_BITS,
            new Object[] { "PPP", "SSS", "MFV", 'P', new ItemStack(Blocks.iron_bars), 'S', ItemList.Component_Filter,
                'M', ItemList.Electric_Motor_MV, 'F', OrePrefixes.frameGt.get(Materials.Steel), 'V',
                OrePrefixes.rotor.get(Materials.Steel) });

        GTValues.RA.stdBuilder()
            .itemInputs(Materials.WroughtIron.getPlates(6), get(OrePrefixes.frameGt, Materials.Iron, 1))
            .itemOutputs(ItemList.Casing_Pyrolyse.get(2))
            .duration(50)
            .eut(16)
            .addTo(assemblerRecipes);
        registerComponents();
        IISProductionRecipes.register();
        IISHistoricalRecipes.register();
        IISRailcraftRecipes.register();
        IISCokeOvenRecipes.register();
        IISMassProduction.register();
        IISExpedition.registerRecipes();
    }

    /**
     * Ordinary (1A) Energy/Dynamo hatches ULV–UV use original IIS hull+cable (UV: wireGt04) table crafts.
     * Stock GTNH assembler (HV–IV) and Assembly Line (LuV–UV) recipes — including scanner/AL data — are
     * removed for those ordinary outputs so every path agrees. High-amp (4A/16A/64A…) hatches are untouched.
     * UHV/MAX ordinary hatches stay on {@link IISProgression#registerTerminalRecipes()}.
     */
    private static void registerPowerHatches() {
        Materials[] conductors = { Materials.Lead, Materials.Tin, Materials.Copper, Materials.Gold, Materials.Aluminium,
            Materials.Tungsten, Materials.VanadiumGallium, Materials.Naquadah, Materials.NaquadahAlloy };
        for (int tier = 0; tier < conductors.length; tier++) {
            String suffix = GTValues.VN[tier];
            ItemList hull = ItemList.valueOf("Hull_" + suffix);
            ItemList energy = ItemList.valueOf("Hatch_Energy_" + suffix);
            ItemList dynamo = ItemList.valueOf("Hatch_Dynamo_" + suffix);
            OrePrefixes prefix = tier == 8 ? OrePrefixes.wireGt04 : OrePrefixes.cableGt01;
            Object conductor = prefix.get(conductors[tier]);
            removeOrdinaryPowerHatchRecipes(energy.get(1), dynamo.get(1));
            craft(energy, "CM ", 'M', hull, 'C', conductor);
            craft(dynamo, " MC", 'M', hull, 'C', conductor);
        }
        AssemblyLineUtils.invalidateRecipeCache();
    }

    /** Strip table, assembler, AL visual, and scanner AL entries for these ordinary hatch stacks only. */
    private static void removeOrdinaryPowerHatchRecipes(ItemStack energy, ItemStack dynamo) {
        List<IRecipe> crafting = CraftingManager.getInstance()
            .getRecipeList();
        crafting.removeIf(recipe -> isOrdinaryHatch(recipe.getRecipeOutput(), energy, dynamo));
        for (RecipeMap<?> map : RecipeMap.ALL_RECIPE_MAPS.values()) {
            var removed = new ArrayList<GTRecipe>();
            for (GTRecipe recipe : map.getAllRecipes()) {
                if (recipe.mOutputs.length == 1 && isOrdinaryHatch(recipe.mOutputs[0], energy, dynamo)) {
                    removed.add(recipe);
                }
            }
            if (!removed.isEmpty()) map.getBackend()
                .removeRecipes(removed);
        }
        GTRecipe.RecipeAssemblyLine.sAssemblylineRecipes
            .removeIf(recipe -> isOrdinaryHatch(recipe.mOutput, energy, dynamo));
        TecTechRecipeMaps.researchableALRecipeList.removeIf(recipe -> isOrdinaryHatch(recipe.mOutput, energy, dynamo));
    }

    private static boolean isOrdinaryHatch(ItemStack stack, ItemStack energy, ItemStack dynamo) {
        return stack != null
            && (GTUtility.areStacksEqual(stack, energy, true) || GTUtility.areStacksEqual(stack, dynamo, true));
    }

    // The full pack supplies helium cells separately. Upgrade IC2 cells here so the native
    // energy hatch recipes (including their research chain) have a craftable coolant option.
    private static void registerHatchComponents() {
        GTValues.RA.stdBuilder()
            .itemInputs(GTModHandler.getIC2Item("reactorCoolantSix", 1, 1), Materials.Tin.getPlates(4))
            .fluidInputs(Materials.Helium.getGas(1000))
            .itemOutputs(ItemList.Reactor_Coolant_He_1.get(1))
            .duration(200)
            .eut(120)
            .addTo(assemblerRecipes);
        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Reactor_Coolant_He_1.get(1),
                ItemList.Reactor_Coolant_He_1.get(1),
                ItemList.Reactor_Coolant_He_1.get(1),
                Materials.Tin.getPlates(4))
            .itemOutputs(ItemList.Reactor_Coolant_He_3.get(1))
            .duration(200)
            .eut(480)
            .addTo(assemblerRecipes);
        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Reactor_Coolant_He_3.get(1),
                ItemList.Reactor_Coolant_He_3.get(1),
                Materials.Tin.getPlates(4))
            .itemOutputs(ItemList.Reactor_Coolant_He_6.get(1))
            .duration(200)
            .eut(1920)
            .addTo(assemblerRecipes);
    }

    private static void registerMaxIO() {
        // MAX uses the terminal hull at UV power. Double the UV storage and PBI cost.
        if (Mods.IronChests.isModLoaded()) {
            maxIO(
                GTModHandler.getModItem(Mods.IronChests.ID, "BlockIronChest", 4, 6),
                ItemList.Hatch_Input_Bus_MAX,
                ItemList.Hatch_Output_Bus_MAX);
        }
        if (Mods.IronTanks.isModLoaded()) {
            maxIO(
                GTModHandler.getModItem(Mods.IronTanks.ID, "obsidianTank", 4),
                ItemList.Hatch_Input_MAX,
                ItemList.Hatch_Output_MAX);
        }
    }

    private static void maxIO(ItemStack storage, ItemList input, ItemList output) {
        if (storage == null) return;
        for (ItemList hatch : new ItemList[] { input, output }) {
            GTValues.RA.stdBuilder()
                .itemInputs(ItemList.Hull_UHV.get(1), storage.copy())
                .circuit(hatch == input ? 1 : 2)
                .fluidInputs(Materials.Polybenzimidazole.getMolten(16 * GTRecipeBuilder.INGOTS))
                .itemOutputs(hatch.get(1))
                .duration(24 * GTRecipeBuilder.SECONDS)
                .eut(TierEU.RECIPE_UV)
                .addTo(assemblerRecipes);
        }
    }

    private static void registerHighPressureMachines() {
        Object steelPipe = OrePrefixes.pipeSmall.get(Materials.Steel);
        craft(
            ItemList.Hull_HP_Bricks,
            "PPP",
            "PhP",
            "BBB",
            'P',
            OrePrefixes.plate.get(Materials.Steel),
            'B',
            new ItemStack(Blocks.brick_block));
        craft(
            ItemList.Machine_HP_Furnace,
            "XXX",
            "XMX",
            "XFX",
            'M',
            ItemList.Hull_HP_Bricks,
            'X',
            steelPipe,
            'F',
            OreDictNames.craftingFurnace);
        craft(
            ItemList.Machine_HP_Macerator,
            "DXD",
            "XMX",
            "PXP",
            'M',
            ItemList.Hull_HP,
            'X',
            steelPipe,
            'P',
            OreDictNames.craftingPiston,
            'D',
            OrePrefixes.gem.get(Materials.Diamond));
        craft(
            ItemList.Machine_HP_Extractor,
            "XXX",
            "PMG",
            "XXX",
            'M',
            ItemList.Hull_HP,
            'X',
            steelPipe,
            'P',
            OreDictNames.craftingPiston,
            'G',
            new ItemStack(Blocks.glass));
        craft(
            ItemList.Machine_HP_Hammer,
            "XPX",
            "XMX",
            "XAX",
            'M',
            ItemList.Hull_HP,
            'X',
            steelPipe,
            'P',
            OreDictNames.craftingPiston,
            'A',
            OreDictNames.craftingAnvil);
        craft(
            ItemList.Machine_HP_Compressor,
            "XXX",
            "PMP",
            "XXX",
            'M',
            ItemList.Hull_HP,
            'X',
            steelPipe,
            'P',
            OreDictNames.craftingPiston);
        craft(
            ItemList.Machine_HP_AlloySmelter,
            "XXX",
            "FMF",
            "XXX",
            'M',
            ItemList.Hull_HP_Bricks,
            'X',
            steelPipe,
            'F',
            OreDictNames.craftingFurnace);
    }

    private static void registerHighPressurePipes() {
        highPressurePipe(OrePrefixes.pipeSmall, 5165, ItemList.Electric_Pump_EV.get(1), 300, 96);
        highPressurePipe(OrePrefixes.pipeMedium, 5166, ItemList.Electric_Pump_IV.get(1), 400, 148);
        highPressurePipe(OrePrefixes.pipeLarge, 5167, ItemList.Electric_Pump_IV.get(2), 600, 256);
    }

    private static void highPressurePipe(OrePrefixes prefix, int machineId, ItemStack pumps, int ticks, int voltage) {
        GTValues.RA.stdBuilder()
            .itemInputs(get(prefix, Materials.TungstenSteel, 1), pumps)
            .itemOutputs(GregTechAPI.METATILEENTITIES[machineId].getStackForm(1))
            .duration(ticks)
            .eut(voltage)
            .addTo(assemblerRecipes);
    }

    private static void registerElectricProspectors() {
        electricProspector(
            IDDetraveMetaGeneratedTool01.ElectricProspectorScannerLuV,
            6,
            102_400_000L,
            Materials.Iridium,
            Materials.LuV,
            ItemList.Sensor_LuV,
            ItemList.Energy_LapotronicOrb);
        electricProspector(
            IDDetraveMetaGeneratedTool01.ElectricProspectorScannerZPM,
            7,
            409_600_000L,
            Materials.Neutronium,
            Materials.ZPM,
            ItemList.Sensor_ZPM,
            ItemList.Energy_LapotronicOrb2);
        electricProspector(
            IDDetraveMetaGeneratedTool01.ElectricProspectorScannerUV,
            8,
            1_638_400_000L,
            Materials.Neutronium,
            Materials.UV,
            ItemList.Sensor_UV,
            ItemList.Energy_LapotronicOrb2);
    }

    private static void electricProspector(IDDetraveMetaGeneratedTool01 type, int tier, long capacity, Materials body,
        Materials circuit, ItemList sensor, ItemList battery) {
        ItemStack output = DetravMetaGeneratedTool01.INSTANCE.getToolWithStats(
            type.ID,
            1,
            body,
            Materials.TungstenSteel,
            new long[] { capacity, GTValues.V[tier], tier, -1L });
        GTModHandler.addCraftingRecipe(
            output,
            CRAFTING_BITS,
            new Object[] { "SCS", "PHP", " B ", 'S', sensor, 'C', OrePrefixes.circuit.get(circuit), 'P',
                OrePrefixes.plate.get(body), 'H', OrePrefixes.toolHeadDrill.get(Materials.StainlessSteel), 'B',
                battery });
    }

    private static void craft(ItemList output, Object... recipe) {
        GTModHandler.addCraftingRecipe(output.get(1), CRAFTING_BITS, recipe);
    }

    private static void drill(ItemList output, ItemList controller, Materials frame, Materials circuit,
        ItemList motor) {
        GTModHandler.addCraftingRecipe(
            output.get(1),
            GTModHandler.RecipeBits.DISMANTLEABLE | CRAFTING_BITS,
            new Object[] { "WWW", "EME", "CCC", 'M', controller, 'W', OrePrefixes.frameGt.get(frame), 'E',
                OrePrefixes.circuit.get(circuit), 'C', motor });
    }

    private static void coil(ItemList output, Materials material) {
        if (output != ItemList.Casing_Coil_Superconductor) {
            GTModHandler.addCraftingRecipe(
                output.get(1),
                CRAFTING_BITS,
                new Object[] { "PPP", "PwP", "PPP", 'P', OrePrefixes.wireGt02.get(material) });
        }
        GTValues.RA.stdBuilder()
            .itemInputs(get(OrePrefixes.wireGt02, material, 8))
            .circuit(8)
            .itemOutputs(output.get(1))
            .duration(50)
            .eut(16)
            .addTo(assemblerRecipes);
    }

    private static void registerComponents() {
        motor(
            ItemList.Electric_Motor_LV,
            30,
            Materials.IronMagnetic,
            Materials.Iron,
            OrePrefixes.wireGt01,
            Materials.Copper,
            Materials.Tin);
        motor(
            ItemList.Electric_Motor_LV,
            30,
            Materials.SteelMagnetic,
            Materials.Steel,
            OrePrefixes.wireGt01,
            Materials.Copper,
            Materials.Tin);
        motor(
            ItemList.Electric_Motor_MV,
            30,
            Materials.SteelMagnetic,
            Materials.Aluminium,
            OrePrefixes.wireGt02,
            Materials.Copper,
            Materials.Copper);
        motor(
            ItemList.Electric_Motor_HV,
            120,
            Materials.SteelMagnetic,
            Materials.StainlessSteel,
            OrePrefixes.wireGt04,
            Materials.Copper,
            Materials.Gold);
        motor(
            ItemList.Electric_Motor_EV,
            240,
            Materials.NeodymiumMagnetic,
            Materials.Titanium,
            OrePrefixes.wireGt08,
            Materials.AnnealedCopper,
            Materials.Aluminium);
        motor(
            ItemList.Electric_Motor_IV,
            480,
            Materials.NeodymiumMagnetic,
            Materials.TungstenSteel,
            OrePrefixes.wireGt16,
            Materials.AnnealedCopper,
            Materials.Tungsten);

        components(
            Materials.LV,
            30,
            ItemList.Electric_Motor_LV,
            ItemList.Electric_Pump_LV,
            ItemList.Conveyor_Module_LV,
            ItemList.Electric_Piston_LV,
            ItemList.Robot_Arm_LV,
            ItemList.Emitter_LV,
            ItemList.Sensor_LV,
            Materials.Steel,
            Materials.Tin,
            Materials.Bronze,
            Materials.Tin,
            Materials.Brass,
            Materials.Quartzite);
        components(
            Materials.MV,
            30,
            ItemList.Electric_Motor_MV,
            ItemList.Electric_Pump_MV,
            ItemList.Conveyor_Module_MV,
            ItemList.Electric_Piston_MV,
            ItemList.Robot_Arm_MV,
            ItemList.Emitter_MV,
            ItemList.Sensor_MV,
            Materials.Aluminium,
            Materials.Bronze,
            Materials.Steel,
            Materials.Copper,
            Materials.Electrum,
            Materials.NetherQuartz);
        components(
            Materials.HV,
            120,
            ItemList.Electric_Motor_HV,
            ItemList.Electric_Pump_HV,
            ItemList.Conveyor_Module_HV,
            ItemList.Electric_Piston_HV,
            ItemList.Robot_Arm_HV,
            ItemList.Emitter_HV,
            ItemList.Sensor_HV,
            Materials.StainlessSteel,
            Materials.Steel,
            Materials.StainlessSteel,
            Materials.Gold,
            Materials.Chrome,
            Materials.Emerald);
        components(
            Materials.EV,
            240,
            ItemList.Electric_Motor_EV,
            ItemList.Electric_Pump_EV,
            ItemList.Conveyor_Module_EV,
            ItemList.Electric_Piston_EV,
            ItemList.Robot_Arm_EV,
            ItemList.Emitter_EV,
            ItemList.Sensor_EV,
            Materials.Titanium,
            Materials.StainlessSteel,
            Materials.Titanium,
            Materials.Aluminium,
            Materials.Platinum,
            Materials.EnderPearl);
        components(
            Materials.IV,
            480,
            ItemList.Electric_Motor_IV,
            ItemList.Electric_Pump_IV,
            ItemList.Conveyor_Module_IV,
            ItemList.Electric_Piston_IV,
            ItemList.Robot_Arm_IV,
            ItemList.Emitter_IV,
            ItemList.Sensor_IV,
            Materials.TungstenSteel,
            Materials.TungstenSteel,
            Materials.TungstenSteel,
            Materials.Tungsten,
            Materials.Osmium,
            Materials.EnderEye);
    }

    private static void motor(ItemList output, int eut, Materials magnet, Materials shaft, OrePrefixes winding,
        Materials windingMaterial, Materials cable) {
        component(
            output,
            eut,
            get(OrePrefixes.stick, magnet, 1),
            get(OrePrefixes.stick, shaft, 2),
            get(winding, windingMaterial, 4),
            get(OrePrefixes.cableGt01, cable, 2),
            GTUtility.getIntegratedCircuit(5));
    }

    private static void components(Materials tier, int eut, ItemList motor, ItemList pump, ItemList conveyor,
        ItemList piston, ItemList arm, ItemList emitter, ItemList sensor, Materials body, Materials rotor,
        Materials pipe, Materials cable, Materials rod, Materials gem) {
        Materials[] rubberTypes = tier == Materials.IV
            ? new Materials[] { Materials.RubberSilicone, Materials.StyreneButadieneRubber }
            : new Materials[] { Materials.Rubber, Materials.RubberSilicone, Materials.StyreneButadieneRubber };
        for (Materials rubber : rubberTypes) {
            component(
                pump,
                eut,
                motor.get(1),
                get(OrePrefixes.ring, rubber, 2),
                get(OrePrefixes.rotor, rotor, 1),
                get(OrePrefixes.screw, rotor, 1),
                get(OrePrefixes.cableGt01, cable, 1),
                get(OrePrefixes.pipeMedium, pipe, 1));
            component(
                conveyor,
                eut,
                motor.get(2),
                get(OrePrefixes.plate, rubber, 6),
                get(OrePrefixes.cableGt01, cable, 1),
                GTUtility.getIntegratedCircuit(5));
        }
        component(
            piston,
            eut,
            motor.get(1),
            get(OrePrefixes.plate, body, 3),
            get(OrePrefixes.stick, body, 2),
            get(OrePrefixes.cableGt01, cable, 2),
            get(OrePrefixes.gearGtSmall, body, 1),
            GTUtility.getIntegratedCircuit(5));
        component(
            arm,
            eut,
            motor.get(2),
            piston.get(1),
            get(OrePrefixes.stick, body, 2),
            circuit(tier, 1),
            get(OrePrefixes.cableGt01, cable, 3),
            GTUtility.getIntegratedCircuit(5));
        component(
            emitter,
            eut,
            get(OrePrefixes.gem, gem, 1),
            get(OrePrefixes.stick, rod, 4),
            circuit(tier, 2),
            get(OrePrefixes.cableGt01, cable, 2),
            GTUtility.getIntegratedCircuit(5));
        component(
            sensor,
            eut,
            get(OrePrefixes.gem, gem, 1),
            get(OrePrefixes.plate, body, 4),
            get(OrePrefixes.stick, rod, 1),
            circuit(tier, 1),
            GTUtility.getIntegratedCircuit(5));
    }

    private static OreDictItemStack circuit(Materials tier, int amount) {
        return new OreDictItemStack(
            OrePrefixes.circuit.get(tier)
                .toString(),
            amount);
    }

    private static void component(ItemList output, int eut, Object... inputs) {
        GTValues.RA.stdBuilder()
            .itemInputs(inputs)
            .itemOutputs(output.get(1))
            .duration(80)
            .eut(eut)
            .addTo(assemblerRecipes);
    }
}
