package gregtech.common.iis;

import static gregtech.api.util.GTOreDictUnificator.get;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.fluids.FluidStack;

import cpw.mods.fml.common.registry.GameRegistry;
import goodgenerator.loader.Loaders;
import gtPlusPlus.core.material.MaterialsAlloy;
import gregtech.api.GregTechAPI;
import gregtech.api.casing.Casings;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Mods;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.TierEU;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTRecipeConstants;
import tectech.thing.CustomItemList;
import gregtech.api.util.GTUtility;
import gregtech.common.items.IDMetaTool01;
import gregtech.common.items.MetaGeneratedTool01;

/** Electric multiblocks available without NH Core. Retain the original processing logic and recipe maps. */
public final class IISMassProduction {

    private IISMassProduction() {}

    private static ItemStack block(Casings casing, int count) {
        return new ItemStack(casing.getBlock(), count, casing.getBlockMeta());
    }

    private static ItemStack sheet() {
        return new ItemStack(GregTechAPI.sBlockSheetmetalGT, 1, Materials.Tungsten.mMetaItemSubID);
    }

    private static Item casing, clean, dirty;

    static void registerItems() {
        if (Mods.NewHorizonsCoreMod.isModLoaded()) return;
        casing = filterItem("AdsorptionFilterCasing");
        clean = filterItem("AdsorptionFilter");
        dirty = filterItem("AdsorptionFilterDirty");
    }

    private static Item filterItem(String name) {
        String domain = Mods.ModIDs.NEW_HORIZONS_CORE_MOD;
        Item item = new Item().setUnlocalizedName(name)
            .setTextureName(domain + ":item" + name)
            .setCreativeTab(GregTechAPI.TAB_GREGTECH);
        GameRegistry.registerItem(item, name);
        return item;
    }

    public static ItemStack cleanFilter() {
        return new ItemStack(clean);
    }

    public static ItemStack dirtyFilter() {
        return new ItemStack(dirty);
    }

    private static void filters() {
        // NH Core supplies these LV alternatives to the usual magnalium shaft.
        for (var metal : List.of(Materials.Iron, Materials.CastIron, Materials.Steel)) {
            var rotor = MetaGeneratedTool01.INSTANCE
                .getToolWithStats(IDMetaTool01.TURBINE_SMALL.ID, 1, metal, Materials.Steel, null);
            assemble(TierEU.RECIPE_LV, 16, 0, rotor, null,
                get(OrePrefixes.turbineBlade, metal, 4), get(OrePrefixes.stickLong, Materials.Steel, 1));
        }
        assemble(TierEU.RECIPE_MV, 10, 1, new ItemStack(casing), null,
            get(OrePrefixes.wireFine, Materials.Steel, 16), get(OrePrefixes.stick, Materials.StainlessSteel, 4));
        GTValues.RA.stdBuilder()
            .itemInputs(new ItemStack(casing), get(OrePrefixes.dust, Materials.Carbon, 32))
            .itemOutputs(cleanFilter())
            .duration(100)
            .eut(TierEU.RECIPE_MV)
            .addTo(RecipeMaps.cannerRecipes);
        long[] power = { TierEU.RECIPE_MV, TierEU.RECIPE_HV, TierEU.RECIPE_EV, TierEU.RECIPE_IV };
        int[] pollution = { 100, 250, 500, 1000 };
        for (int i = 0; i < power.length; i++) {
            int amount = (i + 1) * 4;
            GTValues.RA.stdBuilder()
                .itemInputs(dirtyFilter())
                .circuit(i + 1)
                .itemOutputs(
                    new ItemStack(casing),
                    get(OrePrefixes.dust, Materials.Carbon, amount),
                    get(OrePrefixes.dust, Materials.AshDark, amount))
                .outputChances(Math.min(10000, 8000 + 1000 * i), 10000, 10000)
                .fluidOutputs(Materials.Pollution.getFluid(pollution[i]))
                .duration(1200)
                .eut(power[i])
                .addTo(RecipeMaps.centrifugeRecipes);
        }
    }

    private static ItemStack laserGlass() {
        return new ItemStack(bartworks.common.loaders.ItemRegistry.bw_realglas, 1, 2);
    }

    static List<ItemStack> expansionParts() {
        return List.of(
            ItemList.MacerationStack.get(1), ItemList.IndustrialFormingPress.get(1),
            ItemList.IndustrialCuttingMachine.get(1), ItemList.IndustrialMixer.get(1),
            ItemList.IndustrialElectrolyzer.get(1), ItemList.Machine_Multi_IndustrialLaserEngraver.get(1),
            ItemList.T1Sawblade.get(1), ItemList.Casing_Laser.get(1),
            laserGlass(), ItemList.Laser_Plate.get(1), CustomItemList.eM_dynamoTunnel1_IV.get(1),
            get(OrePrefixes.frameGt, Materials.TungstenSteel, 1),
            MaterialsAlloy.MARAGING250.getDust(1), MaterialsAlloy.MARAGING250.getHotIngot(1),
            MaterialsAlloy.MARAGING250.getIngot(1), MaterialsAlloy.MARAGING250.getPlate(1),
            MaterialsAlloy.MARAGING300.getDust(1), MaterialsAlloy.MARAGING300.getHotIngot(1),
            MaterialsAlloy.MARAGING300.getIngot(1), MaterialsAlloy.MARAGING300.getPlate(1),
            block(Casings.CuttingFactoryFrame, 1), block(Casings.ElectrolyzerCasing, 1),
            block(Casings.MacerationStackCasing, 1), block(Casings.MixerCasing, 1),
            block(Casings.AdvancedIridiumPlatedMachineCasing, 1), block(Casings.RadiantNaquadahAlloyCasing, 1),
            block(Casings.MatterGenerationCoil, 1));
    }

    static List<ItemStack> components() {
        return List.of(
            ItemList.Machine_Multi_AirFilterT1.get(1), Loaders.CT, ItemList.LargeSifter.get(1),
            ItemList.OreWashingPlant.get(1), ItemList.IndustrialBendingMachine.get(1),
            ItemList.IndustrialWireFactory.get(1), ItemList.Machine_Multi_Lathe.get(1),
            ItemList.IndustrialExtruder.get(1), ItemList.Casing_AirFilter_Vent_T1.get(1),
            ItemList.Casing_AirFilter_Turbine_T1.get(1), block(Casings.IndustrialSieveCasing, 1),
            block(Casings.LargeSieveGrate, 1), block(Casings.WashPlantCasing, 1),
            block(Casings.MaterialPressCasing, 1), block(Casings.FormingCore, 1),
            block(Casings.WireFactoryCasing, 1), block(Casings.TensionResistantMachineCasing, 1),
            block(Casings.ExtruderMachineCasing, 1), ItemList.Casing_Item_Pipe_Tin.get(1),
            ItemList.Casing_Item_Pipe_Brass.get(1), sheet(), new ItemStack(casing), cleanFilter(), dirtyFilter());
    }

    static void craft(ItemList output, Object... recipe) {
        craft(output.get(1), recipe);
    }

    static void craft(ItemStack output, Object... recipe) {
        GTModHandler.addCraftingRecipe(output, GTModHandler.RecipeBits.NOT_REMOVABLE, recipe);
    }

    static void assemble(long power, int seconds, int mode, ItemStack output, FluidStack fluid,
        ItemStack... inputs) {
        var recipe = GTValues.RA.stdBuilder().itemInputs(inputs).itemOutputs(output).duration(seconds * 20).eut(power);
        if (mode > 0) recipe.circuit(mode);
        if (fluid != null) recipe.fluidInputs(fluid);
        recipe.addTo(RecipeMaps.assemblerRecipes);
    }

    static List<ItemStack> forestryComponents() {
        var parts = new ArrayList<>(List.of(ItemList.TreeGrowSimulator.get(1), ItemList.LargeFluidExtractor.get(1),
            ItemList.IndustrialCentrifuge.get(1), block(Casings.SterileFarmCasing, 1),
            block(Casings.CentrifugeCasing, 1), block(Casings.LargeSieveGrate, 1),
            ItemList.Superconducting_Magnet_Solenoid_MV.get(1), ItemList.Superconducting_Magnet_Solenoid_HV.get(1),
            ItemList.Superconducting_Magnet_Solenoid_EV.get(1), ItemList.Superconducting_Magnet_Solenoid_IV.get(1)));
        if (Mods.IdealIndustrialCore.isModLoaded()) {
            var dust = GTModHandler.getModItem(Mods.NewHorizonsCoreMod.ID, "MarsStoneDust", 1L, 0);
            if (dust != null) parts.add(dust);
        }
        return parts;
    }

    private static void forestry() {
        // IIS starts tiered superconductors at LuV. Use available winding materials below LuV.
        var solenoids = new ItemList[] {ItemList.Superconducting_Magnet_Solenoid_MV,
            ItemList.Superconducting_Magnet_Solenoid_HV, ItemList.Superconducting_Magnet_Solenoid_EV,
            ItemList.Superconducting_Magnet_Solenoid_IV};
        var pumps = new ItemList[] {ItemList.Electric_Pump_MV, ItemList.Electric_Pump_HV,
            ItemList.Electric_Pump_EV, ItemList.Electric_Pump_IV};
        var windings = new Materials[] {Materials.Cupronickel, Materials.Kanthal, Materials.Nichrome,
            Materials.NiobiumTitanium};
        var cables = new Materials[] {Materials.Copper, Materials.Gold, Materials.Aluminium, Materials.Tungsten};
        var plates = new Materials[] {Materials.Steel, Materials.BlackSteel, Materials.Titanium, Materials.TungstenSteel};
        for (int tier = 0; tier < solenoids.length; tier++) {
            assemble(120L << (2 * tier), 10, 6, solenoids[tier].get(1), Materials.SolderingAlloy.getMolten(288),
                get(OrePrefixes.wireGt02, windings[tier], 6 + tier * 2),
                get(OrePrefixes.cableGt04, cables[tier], 2), get(OrePrefixes.pipeMedium, Materials.StainlessSteel, 1),
                get(OrePrefixes.stickLong, Materials.Iron, 8), get(OrePrefixes.plateDouble, plates[tier], 2),
                pumps[tier].get(1));
        }
        craft(ItemList.LargeFluidExtractor, "TCT", "VMP", "TCT", 'M', ItemList.Machine_EV_FluidExtractor,
            'V', ItemList.Conveyor_Module_EV, 'P', ItemList.Electric_Pump_EV,
            'T', OrePrefixes.plate.get(Materials.TungstenSteel), 'C', "circuitElite");
        // Keep the four IV field generators. Use IIS alloys available before LuV.
        List<IRecipe> grid = CraftingManager.getInstance().getRecipeList();
        grid.removeIf(r -> ItemList.TreeGrowSimulator.isStackEqual(r.getRecipeOutput(), false, true));
        craft(ItemList.TreeGrowSimulator, "FRF", "PHP", "FXF", 'F', ItemList.Field_Generator_IV,
            'R', OrePrefixes.rotor.get(Materials.TungstenSteel), 'P', OrePrefixes.plate.get(Materials.Titanium),
            'H', ItemList.Hull_IV, 'X', OrePrefixes.pipeMedium.get(Materials.StainlessSteel));
        if (!Mods.IdealIndustrialCore.isModLoaded()) return;
        var dust = GTModHandler.getModItem(Mods.NewHorizonsCoreMod.ID, "MarsStoneDust", 1L, 0);
        if (dust == null) return;
        for (int meta : new int[] {4, 5, 6, 9}) {
            ItemStack rock = GTModHandler.getModItem(Mods.GalacticraftMars.ID, "tile.mars", 1L, meta);
            if (rock != null) GTValues.RA.stdBuilder().itemInputs(rock)
                .itemOutputs(dust.copy(), get(OrePrefixes.dust, Materials.BandedIron, 1)).outputChances(10000, 1000)
                .duration(400).eut(60).addTo(RecipeMaps.maceratorRecipes);
        }
        GTValues.RA.stdBuilder().itemInputs(GTUtility.copyAmount(36, dust))
            .itemOutputs(get(OrePrefixes.dust, Materials.BandedIron, 9), get(OrePrefixes.dust, Materials.Magnesium, 9),
                get(OrePrefixes.dust, Materials.Aluminiumoxide, 9), get(OrePrefixes.dust, Materials.Ruby, 4),
                get(OrePrefixes.dust, Materials.Diamond, 4),
                bartworks.system.material.WerkstoffLoader.IrLeachResidue.get(OrePrefixes.dust, 8))
            .outputChances(5000, 3000, 1000, 750, 500, 250).duration(2430).eut(TierEU.RECIPE_HV)
            .addTo(RecipeMaps.centrifugeRecipes);
    }

    static boolean produces(gregtech.api.recipe.RecipeMap<?> map, ItemStack target) {
        return map.getAllRecipes().stream().anyMatch(recipe -> recipe.mEnabled && !recipe.mFakeRecipe
            && java.util.Arrays.stream(recipe.mOutputs).anyMatch(o -> GTUtility.areStacksEqual(o, target, true)));
    }

    private static void maraging(gtPlusPlus.core.material.Material alloy, Materials addition) {
        if (!produces(RecipeMaps.mixerRecipes, alloy.getDust(1))) {
            GTValues.RA.stdBuilder()
                .itemInputs(Materials.Steel.getDust(16), addition.getDust(1), Materials.Titanium.getDust(1),
                    Materials.Nickel.getDust(4), Materials.Cobalt.getDust(2))
                .circuit(2).itemOutputs(alloy.getDust(24)).duration(1200).eut(TierEU.RECIPE_EV)
                .addTo(RecipeMaps.mixerRecipes);
        }
        if (!produces(RecipeMaps.blastFurnaceRecipes, alloy.getHotIngot(1))) {
            GTValues.RA.stdBuilder().itemInputs(alloy.getDust(1)).itemOutputs(alloy.getHotIngot(1))
                .metadata(GTRecipeConstants.COIL_HEAT, 2686).duration(600).eut(TierEU.RECIPE_EV)
                .addTo(RecipeMaps.blastFurnaceRecipes);
        }
        if (!produces(RecipeMaps.vacuumFreezerRecipes, alloy.getIngot(1))) {
            GTValues.RA.stdBuilder().itemInputs(alloy.getHotIngot(1)).itemOutputs(alloy.getIngot(1))
                .duration(200).eut(TierEU.RECIPE_HV).addTo(RecipeMaps.vacuumFreezerRecipes);
        }
    }

    static void register() {
        IISMassProcessing.register();
        forestry();
        IISIndustrialAlloys.register();
        maraging(MaterialsAlloy.MARAGING250, Materials.Molybdenum);
        maraging(MaterialsAlloy.MARAGING300, Materials.Aluminium);
        if (!produces(RecipeMaps.assemblerRecipes, laserGlass())) {
            assemble(TierEU.RECIPE_EV, 10, 4, laserGlass(), Materials.TungstenSteel.getMolten(144),
                new ItemStack(net.minecraft.init.Blocks.glass), Materials.BorosilicateGlass.getIngots(2));
        }
        assemble(TierEU.RECIPE_IV, 30, 0, ItemList.Laser_Plate.get(1), Materials.TungstenSteel.getMolten(576),
            ItemList.Casing_Laser.get(1), MaterialsAlloy.NITINOL_60.getPlate(4),
            get(OrePrefixes.plate, Materials.TungstenCarbide, 4), ItemList.Sensor_IV.get(1));
        assemble(TierEU.RECIPE_IV, 30, 0, CustomItemList.eM_dynamoTunnel1_IV.get(1),
            Materials.SolderingAlloy.getMolten(576), ItemList.Hatch_Dynamo_IV.get(1), ItemList.Emitter_IV.get(4),
            get(OrePrefixes.lens, Materials.Diamond, 2), get(OrePrefixes.circuit, Materials.IV, 2));
        // The other five controllers already have their GTNH recipes in GT5.
        craft(ItemList.Machine_Multi_IndustrialLaserEngraver, "CFC", "EAE", "CEC",
            'A', ItemList.Machine_IV_LaserEngraver, 'F', OrePrefixes.circuit.get(Materials.LuV),
            'C', MaterialsAlloy.NITINOL_60.getPlate(1), 'E', ItemList.Emitter_IV);
        craft(ItemList.Casing_Laser, "PhP", "PFP", "PwP",
            'P', MaterialsAlloy.STELLITE.getPlate(1), 'F', MaterialsAlloy.NITINOL_60.getFrameBox(1));
        // Keep native GT++ casings and their workbench/assembler alternatives.
        // Replace only these outputs. Preserve other machines, recycling and the original pipe casings.
        var replaced = new ArrayList<>(components());
        replaced.removeIf(s -> ItemList.Casing_Item_Pipe_Tin.isStackEqual(s, true, true)
            || ItemList.Casing_Item_Pipe_Brass.isStackEqual(s, true, true));
        for (Casings casing : List.of(Casings.IndustrialSieveCasing, Casings.LargeSieveGrate,
            Casings.WashPlantCasing, Casings.MaterialPressCasing, Casings.FormingCore, Casings.WireFactoryCasing)) {
            replaced.removeIf(stack -> GTUtility.areStacksEqual(stack, block(casing, 1), true));
        }
        List<IRecipe> crafting = CraftingManager.getInstance().getRecipeList();
        crafting.removeIf(r -> matches(replaced, r.getRecipeOutput()));
        var removed = new ArrayList<GTRecipe>();
        for (var recipe : RecipeMaps.assemblerRecipes.getAllRecipes()) {
            if (recipe.mOutputs.length == 1 && matches(replaced, recipe.mOutputs[0])) removed.add(recipe);
        }
        if (!removed.isEmpty()) RecipeMaps.assemblerRecipes.getBackend().removeRecipes(removed);

        // A cheaper bender route would allow the disassembler to duplicate tungsten.
        removed.clear();
        for (var recipe : RecipeMaps.benderRecipes.getAllRecipes()) {
            if (recipe.mOutputs.length == 1 && GTUtility.areStacksEqual(sheet(), recipe.mOutputs[0], true)) {
                removed.add(recipe);
            }
        }
        if (!removed.isEmpty()) RecipeMaps.benderRecipes.getBackend().removeRecipes(removed);

        var steel = Materials.Steel;
        var stainless = Materials.StainlessSteel;
        var titanium = Materials.Titanium;
        var tungstenSteel = Materials.TungstenSteel;
        var blue = Materials.BlueSteel;
        var plate = OrePrefixes.plate;
        var frame = OrePrefixes.frameGt;
        var rod = OrePrefixes.stick;
        var screw = OrePrefixes.screw;
        var lv = TierEU.RECIPE_LV;
        var hv = TierEU.RECIPE_HV;
        var ev = TierEU.RECIPE_EV;
        var iv = TierEU.RECIPE_IV;

        craft(ItemList.Machine_Multi_AirFilterT1, "RPR", "MBM", "CGC",
            'R', OrePrefixes.rotor.get(steel), 'P', ItemList.Electric_Pump_LV, 'M', ItemList.Electric_Motor_LV,
            'B', ItemList.Hull_LV, 'C', OrePrefixes.cableGt01.get(Materials.Copper),
            'G', ItemList.Casing_AirFilter_Turbine_T1);
        craft(ItemList.Casing_AirFilter_Vent_T1, "ThT", "TFT", "TwT",
            'T', Blocks.iron_bars, 'F', frame.get(steel));
        craft(ItemList.Casing_AirFilter_Turbine_T1, "SSS", "RVR", "MSM",
            'V', ItemList.Casing_AirFilter_Vent_T1, 'S', OrePrefixes.stickLong.get(steel),
            'R', screw.get(steel), 'M', ItemList.Electric_Motor_LV);
        assemble(TierEU.RECIPE_MV, 5, 1, ItemList.Casing_AirFilter_Vent_T1.get(1),
            Materials.SolderingAlloy.getMolten(72), get(frame, steel, 1), new ItemStack(Blocks.iron_bars, 6));
        assemble(TierEU.RECIPE_MV, 5, 1, ItemList.Casing_AirFilter_Turbine_T1.get(1),
            Materials.SolderingAlloy.getMolten(72), ItemList.Casing_AirFilter_Vent_T1.get(1),
            get(OrePrefixes.stickLong, steel, 2), ItemList.Electric_Motor_LV.get(2));
        filters();

        assemble(TierEU.RECIPE_MV, 10, 1, Loaders.CT.copy(), Materials.Concrete.getMolten(2304),
            get(OrePrefixes.pipeHuge, Materials.Polyethylene, 2), get(frame, steel, 1));
        assemble(TierEU.RECIPE_MV, 10, 2, Loaders.CT.copy(), Materials.Concrete.getMolten(2304),
            get(OrePrefixes.pipeLarge, Materials.Polyethylene, 4), get(frame, steel, 1));

        craft(ItemList.LargeSifter, "PCP", "WMW", "PCP", 'P', plate.get(stainless), 'C', "circuitAdvanced",
            'W', OrePrefixes.cableGt04.get(Materials.Gold), 'M', ItemList.Machine_HV_Sifter);

        craft(ItemList.OreWashingPlant, "PPP", "TCT", "PAP", 'P', plate.get(stainless),
            'T', plate.get(titanium), 'C', "circuitData", 'A', ItemList.Machine_EV_OreWasher);
        craft(ItemList.IndustrialBendingMachine, "PGP", "MFM", "PRP", 'P', plate.get(titanium),
            'G', OrePrefixes.gearGt.get(titanium), 'R', ItemList.Electric_Piston_EV, 'M', rod.get(titanium),
            'F', ItemList.Machine_EV_Bender);

        craft(ItemList.IndustrialWireFactory, "PHP", "CMC", "PHP", 'P', plate.get(blue), 'H', ItemList.Casing_IV,
            'C', "circuitElite", 'M', ItemList.Machine_IV_Wiremill);
        craft(ItemList.Machine_Multi_Lathe, "CFC", "EAE", "CFC", 'A', ItemList.Machine_EV_Lathe,
            'F', "circuitElite", 'C', plate.get(tungstenSteel), 'E', ItemList.Electric_Motor_EV);
        craft(ItemList.IndustrialExtruder, "PCP", "IMI", "PCP", 'P', plate.get(Materials.HSSG),
            'C', "circuitElite", 'I', ItemList.Electric_Piston_IV, 'M', ItemList.Machine_IV_Extruder);
        assemble(hv, 10, 1, block(Casings.TensionResistantMachineCasing, 1), null,
            get(frame, titanium, 1), Materials.HSSG.getPlates(2), MaterialsAlloy.INCONEL_690.getPlate(4));
        assemble(hv, 10, 1, block(Casings.ExtruderMachineCasing, 1), null,
            get(frame, tungstenSteel, 1), titanium.getPlates(2), Materials.TPV.getPlates(4));
        assemble(iv, 10, 18, sheet(), null, get(plate, Materials.Tungsten, 4));
    }

    private static boolean matches(List<ItemStack> selected, ItemStack stack) {
        if (stack == null) return false;
        for (ItemStack candidate : selected) {
            if (GTUtility.areStacksEqual(candidate, stack, true)) return true;
        }
        return false;
    }
}
