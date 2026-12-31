package gregtech.common.iis;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

import gregtech.api.enums.FluidState;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.MetaTileEntityIDs;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.fluid.GTFluidFactory;
import gregtech.api.util.GTLanguageManager;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.GTUtility;
import gregtech.common.items.IDMetaTool01;
import gregtech.common.items.MetaGeneratedTool01;

/** Explicit lifecycle entry points keep the IIS additions separate from upstream loaders. */
public final class IISContent {

    public static Fluid dirtyWater;
    public static Fluid muddyWater;
    public static ItemStack mineDigger;
    public static ItemStack miner;
    public static ItemStack well;
    public static ItemStack processingArray;
    public static ItemStack advancedProcessingArray;
    public static ItemStack waterPumpPrimitive;
    public static final ItemStack[] WATER_PUMPS = new ItemStack[6];
    public static final ItemStack[] FILTERS = new ItemStack[9];
    public static final ItemStack[] ORGANIC_REPLICATORS = new ItemStack[9];
    public static final ItemStack[] DISASSEMBLERS = new ItemStack[9];

    private IISContent() {}

    // Bind after GalaxySpace pre-init, before NEI caches its NASA layouts.
    public static void bindRocketParts() {
        if (IISExpedition.tank != null) galaxyspace.core.register.GSItems.mediumFuelCanister = IISExpedition.tank;
    }

    public static void registerItems() {
        IISCokeOvenItems.register();
        IISMassProduction.registerItems();
        IISExpedition.registerItems();
    }

    public static void registerFluids() {
        dirtyWater = GTFluidFactory.builder("iis.dirtywater")
            .withDefaultLocalName("Dirty Water")
            .withStateAndTemperature(FluidState.LIQUID, 300)
            .withTextures(IISRenderAssets.WATER_STILL, IISRenderAssets.WATER_FLOW)
            .withColorRGBA(new short[] { 82, 39, 20, 255 })
            .buildAndRegister()
            .addLocalizedName()
            .asFluid();
        muddyWater = GTFluidFactory.builder("iis.muddywater")
            .withDefaultLocalName("Muddy Water")
            .withStateAndTemperature(FluidState.LIQUID, 300)
            .withTextures(IISRenderAssets.WATER_STILL, IISRenderAssets.WATER_FLOW)
            .withColorRGBA(new short[] { 82, 51, 74, 255 })
            .buildAndRegister()
            .addLocalizedName()
            .asFluid();
        GTLanguageManager.addStringLocalization("gt.recipe.iis.filter", "Fluid Filter");
        GTLanguageManager.addStringLocalization("gt.recipe.iis.organic_replicator", "Organic Replicator");
        GTLanguageManager.addStringLocalization("gt.recipe.iis.disassembler", "Disassembler");
    }

    public static void registerMachines() {
        IISRenderAssets.registerMiningIcons();
        mineDigger = new MTEPrimitiveMiningMachine(
            MetaTileEntityIDs.IIS_PrimitiveMineDigger.ID,
            "iis.primitive_mine_digger",
            "Primitive Mine Digger",
            true).getStackForm(1);
        miner = new MTEPrimitiveMiningMachine(
            MetaTileEntityIDs.IIS_PrimitiveMiner.ID,
            "iis.primitive_miner",
            "Primitive Small Ore Miner",
            false).getStackForm(1);
        well = new MTEWell(MetaTileEntityIDs.IIS_Well.ID, "iis.well", "Well").getStackForm(1);
        processingArray = new MTEProcessingArray(
            MetaTileEntityIDs.IIS_ProcessingArray.ID,
            "iis.processing_array",
            "Processing Array").getStackForm(1);
        advancedProcessingArray = new MTEAdvancedProcessingArray(
            MetaTileEntityIDs.IIS_AdvancedProcessingArray.ID,
            "iis.advanced_processing_array",
            "Advanced Processing Array").getStackForm(1);
        waterPumpPrimitive = new MTEWaterPumpPrimitive(
            MetaTileEntityIDs.IIS_WaterPump_Primitive.ID,
            "iis.waterpump.0",
            "Primitive Water Pump").getStackForm(1);
        WATER_PUMPS[0] = waterPumpPrimitive;
        String[] pumpNames = { "LV Electric Water Pump", "MV Electric Water Pump", "HV Electric Water Pump",
            "EV Electric Water Pump", "IV Electric Water Pump" };
        for (int tier = 1; tier <= 5; tier++) {
            WATER_PUMPS[tier] = new MTEWaterPumpElectric(
                MetaTileEntityIDs.IIS_WaterPump_LV.ID + tier - 1,
                "iis.waterpump." + tier,
                pumpNames[tier - 1],
                tier).getStackForm(1);
        }
        for (int tier = 1; tier <= 8; tier++) {
            FILTERS[tier] = new MTEIISMachine(
                MetaTileEntityIDs.IIS_FluidFilter_LV.ID + tier - 1,
                "iis.filter.tier." + tier,
                GTValues.VN[tier] + " Fluid Filter",
                tier,
                new String[] { "Recovers water and minerals from dirty water",
                    "Circuit 1: minerals; circuit 2: water only" },
                1,
                6,
                IISRecipeMaps.FILTER).getStackForm(1);
            ORGANIC_REPLICATORS[tier] = new MTEOrganicReplicator(
                MetaTileEntityIDs.IIS_OrganicReplicator_LV.ID + tier - 1,
                "iis.organic_replicator.tier." + tier,
                GTValues.VN[tier] + " Organic Replicator",
                tier).getStackForm(1);
            DISASSEMBLERS[tier] = new MTEDisassembler(
                MetaTileEntityIDs.IIS_Disassembler_LV.ID + tier - 1,
                "iis.disassembler.tier." + tier,
                GTValues.VN[tier] + " Disassembler",
                tier).getStackForm(1);
        }
    }

    public static FluidStack dirtyWater(int amount) {
        return new FluidStack(dirtyWater, amount);
    }

    public static FluidStack muddyWater(int amount) {
        return new FluidStack(muddyWater, amount);
    }

    public static void registerRecipes() {
        IISExtruderShapeRecipes.register();
        long bits = GTModHandler.RecipeBits.NOT_REMOVABLE | GTModHandler.RecipeBits.BUFFERED
            | GTModHandler.RecipeBits.REVERSIBLE;
        GTModHandler.addCraftingRecipe(
            mineDigger,
            bits,
            new Object[] { "SPS", "LHL", "SPS", 'S', OrePrefixes.gearGt.get(Materials.Stone), 'P', "craftingPiston",
                'L', new ItemStack(Blocks.ladder), 'H', ItemList.Hull_Bronze });
        GTModHandler.addCraftingRecipe(
            miner,
            bits,
            new Object[] { "GBG", "BPB", "IBI", 'G', OrePrefixes.gearGt.get(Materials.Stone), 'B',
                OrePrefixes.plate.get(Materials.Bronze), 'P', "craftingPiston", 'I', new ItemStack(Blocks.iron_bars) });
        GTModHandler.addCraftingRecipe(
            well,
            bits,
            new Object[] { "SPS", "WQW", "BVB", 'S', OrePrefixes.gearGt.get(Materials.Wood), 'P',
                new ItemStack(Items.stick), 'W', OrePrefixes.plank.get(Materials.Wood), 'Q',
                new ItemStack(Items.string), 'B', "stoneCobble", 'V', new ItemStack(Items.bucket) });
        GTModHandler.addCraftingRecipe(
            MetaGeneratedTool01.INSTANCE
                .getToolWithStats(IDMetaTool01.IIS_PRIMITIVE_DRILL.ID, 1, Materials.Flint, Materials.Stone, null),
            bits,
            new Object[] { " Fh", "FFF", "FF ", 'F', new ItemStack(Items.flint) });
        // IIS PA craft (Digital Transformer → EV→HV transformer stand-in).
        long bitsd = bits | GTModHandler.RecipeBits.DISMANTLEABLE;
        GTModHandler.addCraftingRecipe(
            processingArray,
            bitsd,
            new Object[] { "CTC", "FMF", "CBC", 'M', ItemList.Hull_EV, 'B', ItemList.Electric_Pump_EV, 'C',
                OrePrefixes.circuit.get(Materials.IV), 'F', ItemList.Robot_Arm_EV, 'T', ItemList.Transformer_EV_HV });
        // IIS APA craft: needs PA as ingredient.
        GTModHandler.addCraftingRecipe(
            advancedProcessingArray,
            bitsd,
            new Object[] { "RRR", "CPC", "CPC", 'R', ItemList.Robot_Arm_LuV, 'C',
                OrePrefixes.circuit.get(Materials.LuV), 'P', processingArray });

        GTModHandler.addCraftingRecipe(
            waterPumpPrimitive,
            bits,
            new Object[] { "PBP", "WHW", "PBP", 'B', OrePrefixes.pipeMedium.get(Materials.Bronze), 'W',
                OrePrefixes.pipeMedium.get(Materials.Wood), 'P', "craftingPiston", 'H', ItemList.Hull_Bronze });
        Materials[] pumpPipes = { Materials.Bronze, Materials.Steel, Materials.StainlessSteel, Materials.Titanium,
            Materials.TungstenSteel };
        Materials[] pumpCircuits = { Materials.LV, Materials.MV, Materials.HV, Materials.EV, Materials.IV };
        for (int tier = 1; tier <= 5; tier++) {
            ItemList hull = ItemList.valueOf("Hull_" + GTValues.VN[tier]);
            ItemList pump = ItemList.valueOf("Electric_Pump_" + GTValues.VN[tier]);
            GTModHandler.addCraftingRecipe(
                WATER_PUMPS[tier],
                bits,
                new Object[] { "PCP", "BHB", "PCP", 'B', OrePrefixes.pipeMedium.get(pumpPipes[tier - 1]), 'C',
                    OrePrefixes.circuit.get(pumpCircuits[tier - 1]), 'H', hull, 'P', pump });
        }

        // Pump intakes (Primitive crafting; LV–IV assembler).
        GTModHandler.addCraftingRecipe(
            ItemList.Casing_IIS_Pump_Intake_Primitive.get(1),
            bits,
            new Object[] { "RFR", "FPF", "RFR", 'R', OrePrefixes.ring.get(Materials.Tin), 'F',
                new ItemStack(Items.paper), 'P', OrePrefixes.pipeMedium.get(Materials.Wood) });
        registerPumpIntakeAssembler(Materials.Bronze, 4, ItemList.Casing_IIS_Pump_Intake_LV.get(1), 16);
        registerPumpIntakeAssembler(Materials.Steel, 8, ItemList.Casing_IIS_Pump_Intake_MV.get(1), 64);
        registerPumpIntakeAssembler(Materials.StainlessSteel, 4, ItemList.Casing_IIS_Pump_Intake_HV.get(1), 256);
        registerPumpIntakeAssembler(Materials.Titanium, 8, ItemList.Casing_IIS_Pump_Intake_EV.get(1), 1024);
        registerPumpIntakeAssembler(Materials.TungstenSteel, 8, ItemList.Casing_IIS_Pump_Intake_IV.get(1), 1024);

        Materials[] circuits = { Materials.ULV, Materials.LV, Materials.MV, Materials.HV, Materials.EV, Materials.IV,
            Materials.LuV, Materials.ZPM, Materials.UV };
        for (int tier = 1; tier <= 8; tier++) {
            String suffix = GTValues.VN[tier];
            ItemList hull = ItemList.valueOf("Hull_" + suffix);
            ItemList robot = ItemList.valueOf("Robot_Arm_" + suffix);
            ItemList pump = ItemList.valueOf("Electric_Pump_" + suffix);
            ItemList motor = ItemList.valueOf("Electric_Motor_" + suffix);
            GTModHandler.addCraftingRecipe(
                DISASSEMBLERS[tier],
                bits,
                new Object[] { "ACA", "WHW", "ACA", 'A', robot, 'H', hull, 'C', OrePrefixes.circuit.get(circuits[tier]),
                    'W', OrePrefixes.cableGt01.get(Materials.Copper) });
            GTModHandler.addCraftingRecipe(
                ORGANIC_REPLICATORS[tier],
                bits,
                new Object[] { "RPR", "CHC", "MGM", 'R', robot, 'P', pump, 'H', hull, 'C',
                    OrePrefixes.circuit.get(circuits[tier]), 'M', motor, 'G', new ItemStack(Blocks.glass) });
            GTModHandler.addCraftingRecipe(
                FILTERS[tier],
                bits,
                new Object[] { "PPP", "MHM", "WCW", 'P', new ItemStack(Items.paper), 'M', pump, 'H', hull, 'W',
                    OrePrefixes.wireGt01.get(Materials.Copper), 'C', OrePrefixes.circuit.get(circuits[tier]) });
        }
        GTValues.RA.stdBuilder()
            .itemInputs(ic2.core.Ic2Items.cropSeed.copy())
            .itemOutputs(ic2.core.Ic2Items.cropSeed.copy())
            .fluidInputs(Materials.UUMatter.getFluid(2))
            .duration(500)
            .eut(30)
            .fake()
            .setNEIDesc(
                "Requires a fully scanned seed; the sample is retained",
                "Actual UU cost and duration depend on crop tier and seed stats")
            .addTo(IISRecipeMaps.ORGANIC_REPLICATOR);
        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.Circuit_Chip_Stemcell.get(0))
            .itemOutputs(ItemList.Circuit_Chip_Stemcell.get(1))
            .fluidInputs(Materials.UUMatter.getFluid(25))
            .duration(1000)
            .eut(30)
            .addTo(IISRecipeMaps.ORGANIC_REPLICATOR);
        filterRecipe(
            dirtyWater(1000),
            new ItemStack[] { Materials.SiliconDioxide.getDustTiny(5), Materials.Phosphate.getDustTiny(3),
                Materials.Biotite.getDustTiny(3), Materials.Calcite.getDustTiny(2) });
        filterRecipe(
            muddyWater(1000),
            new ItemStack[] { Materials.Saltpeter.getDustTiny(4), Materials.PotassiumFeldspar.getDustTiny(1) });
    }

    public static void addQuickWash(OrePrefixes prefix, Materials material, ItemStack input) {
        boolean ore = prefix == OrePrefixes.crushed;
        ItemStack[] outputs = gtnhlanth.util.LanthanidesRecipeOutputs.convertOre(
            material,
            GTOreDictUnificator.get(ore ? OrePrefixes.crushedPurified : OrePrefixes.dust, material, 1));
        if (outputs == null || outputs.length == 0) return;
        for (int circuit = 1; circuit <= 2; circuit++) {
            var recipe = GTValues.RA.stdBuilder()
                .itemInputs(GTUtility.copyAmount(1, input))
                .circuit(circuit)
                .itemOutputs(
                    java.util.Arrays.stream(outputs)
                        .map(GTUtility::copyOrNull)
                        .toArray(ItemStack[]::new))
                .fluidInputs(Materials.Water.getFluid(10))
                .duration(4)
                .eut(8);
            if (circuit == 2) recipe.fluidOutputs(ore ? dirtyWater(10) : muddyWater(10));
            recipe.addTo(gregtech.api.recipe.RecipeMaps.oreWasherRecipes);
        }
    }

    private static void registerPumpIntakeAssembler(Materials pipeMaterial, int rings, ItemStack output, int eut) {
        GTValues.RA.stdBuilder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.pipeMedium, pipeMaterial, 1L),
                GTOreDictUnificator.get(OrePrefixes.ring, pipeMaterial, rings),
                new ItemStack(Items.paper, Math.max(4, rings)))
            .itemOutputs(output)
            .duration(160)
            .eut(eut)
            .addTo(gregtech.api.recipe.RecipeMaps.assemblerRecipes);
    }

    private static void filterRecipe(FluidStack water, ItemStack[] minerals) {
        GTValues.RA.stdBuilder()
            .circuit(1)
            .fluidInputs(water.copy())
            .fluidOutputs(Materials.Water.getFluid(900))
            .itemOutputs(minerals)
            .duration(50)
            .eut(12)
            .addTo(IISRecipeMaps.FILTER);
        GTValues.RA.stdBuilder()
            .circuit(2)
            .fluidInputs(water.copy())
            .fluidOutputs(Materials.Water.getFluid(900))
            .duration(50)
            .eut(12)
            .addTo(IISRecipeMaps.FILTER);
    }
}
