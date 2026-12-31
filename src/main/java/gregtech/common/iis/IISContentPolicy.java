package gregtech.common.iis;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import bartworks.system.material.WerkstoffLoader;
import gregtech.GTLoggers;
import goodgenerator.items.GGMaterial;
import gregtech.api.GregTechAPI;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.interfaces.tileentity.RecipeMapWorkable;
import gregtech.api.items.MetaGeneratedItemX32;
import gregtech.api.items.MetaGeneratedTool;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTRecipe;
import gregtech.common.blocks.BlockMetal;
import gregtech.common.blocks.GTItemOre;
import gregtech.common.items.ItemFluidDisplay;
import gtnhlanth.common.register.BotWerkstoffMaterialPool;
import tectech.recipe.TecTechRecipeMaps;

/** Original IIS content plus the manufacturing dependencies of explicitly retained modern replacements. */
public final class IISContentPolicy {

    private static final Set<String> OWNED_MODS = new HashSet<>(
        Arrays.asList(
            "gregtech",
            "bartworks",
            "miscutils",
            "tectech",
            "kubatech",
            "ggfab",
            "gtnhlanth",
            "goodgenerator",
            "gtnhintergalactic",
            "kekztech",
            "bartworkscrossmod",
            "bwcrossmod"));
    private static final Set<String> BASE = new HashSet<>();
    private static final Set<String> BANNED = new HashSet<>();
    private static final Set<String> PACK_MODS = new HashSet<>();
    private static final Set<String> PREFIXES = new HashSet<>();
    private static final Set<String> TOOLS = new HashSet<>();
    private static final Set<String> COMBS = new HashSet<>();
    private static final Map<String, String> KEPT = new LinkedHashMap<>();
    private static final Set<RecipeMap<?>> MAPS = new HashSet<>();
    private static final Map<RecipeMap<?>, List<String>> CONTROLLERS = new HashMap<>();
    private static final Map<String, List<Route>> PRODUCERS = new HashMap<>();
    private static final Map<String, Integer> COSTS = new HashMap<>();
    private static final Map<String, Route> PARENTS = new HashMap<>();
    private static final Set<String> UNRESOLVED = new HashSet<>();
    private static final Map<String, String> MISSING = new LinkedHashMap<>();
    private static volatile boolean ready;

    private IISContentPolicy() {}

    public static Map<String, String> retainedContent() {
        return Collections.unmodifiableMap(KEPT);
    }

    public static Set<String> unresolvedReplacements() {
        return Collections.unmodifiableSet(UNRESOLVED);
    }

    public static Map<String, String> missingDependencies() {
        return Collections.unmodifiableMap(MISSING);
    }

    private static Set<String> read(String file) {
        Set<String> result = new HashSet<>();
        try (var stream = IISContentPolicy.class.getResourceAsStream("/assets/gregtech/iis/" + file)) {
            if (stream == null) throw new IllegalStateException("Missing IIS content manifest: " + file);
            try (var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                for (String line; (line = reader.readLine()) != null;) {
                    if (!line.isBlank() && !line.startsWith("#")) result.add(line.trim());
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read IIS content manifest " + file, e);
        }
        return result;
    }

    private static Materials materialField(String name) {
        try {
            return (Materials) Materials.class.getField(name)
                .get(null);
        } catch (ReflectiveOperationException ignored) {
            return Materials.get(name);
        }
    }

    private static String materialKey(Materials material) {
        return material == null || material == Materials._NULL ? null : "material:" + material.getName();
    }

    private static boolean valid(ItemStack stack) {
        return stack != null && stack.getItem() != null;
    }

    private static String mod(Item item) {
        String name = String.valueOf(Item.itemRegistry.getNameForObject(item));
        int separator = name.indexOf(':');
        return (separator < 0 ? name : name.substring(0, separator)).toLowerCase(Locale.ROOT);
    }

    private static String itemIdentity(ItemStack stack) {
        // Form damage tracks durability. The wildcard recipe and every used form share the fresh form's key.
        boolean ignoreDamage = stack.getItem() instanceof gregtech.common.items.ItemIntegratedCircuit
            || stack.getItem() == IISCokeOvenItems.woodenBrickForm;
        int meta = ignoreDamage ? 0 : stack.getItemDamage();
        return "item:" + Item.itemRegistry.getNameForObject(stack.getItem()) + "@" + meta;
    }

    private static Materials materialOf(ItemStack stack) {
        if (stack.getItem() instanceof MetaGeneratedItemX32 generated && stack.getItemDamage() < 32000)
            return generated.getMaterial(stack.getItemDamage());
        if (stack.getItem() instanceof GTItemOre ore) return ore.blockOre.getMaterial(stack.getItemDamage());
        if (Block.getBlockFromItem(stack.getItem()) instanceof BlockMetal metal) {
            int meta = stack.getItemDamage();
            return meta >= 0 && meta < metal.mMats.length ? metal.mMats[meta] : null;
        }
        if (Block.getBlockFromItem(stack.getItem()) instanceof gregtech.common.blocks.BlockFrameBox) {
            var data = gregtech.api.util.GTOreDictUnificator.getItemData(stack);
            if (data != null && data.mMaterial != null
                && data.mPrefix != null
                && PREFIXES.contains(data.mPrefix.name())) return data.mMaterial.mMaterial;
        }
        // Cables and pipes use the machine item, but are material forms rather than controllers.
        if (stack.getItem() == ItemList.Hull_UHV.getItem()) {
            int id = stack.getItemDamage();
            if (id > 0 && id < GregTechAPI.METATILEENTITIES.length
                && GregTechAPI.METATILEENTITIES[id] instanceof gregtech.api.metatileentity.MetaPipeEntity) {
                var data = gregtech.api.util.GTOreDictUnificator.getItemData(stack);
                if (data != null && data.mMaterial != null) return data.mMaterial.mMaterial;
            }
        }
        return null;
    }

    private static String fluidKey(Fluid fluid) {
        if (fluid == null) return null;
        Materials material = Materials.FLUID_MAP.get(fluid);
        String key = materialKey(material);
        return key == null ? "fluid:" + fluid.getName() : key;
    }

    static boolean isHighPressurePipe(ItemStack stack) {
        return stack.getItem() == ItemList.Hull_UHV.getItem() && stack.getItemDamage() >= 5165
            && stack.getItemDamage() <= 5167;
    }

    private static String key(ItemStack stack) {
        if (!valid(stack)) return null;
        // The ore dictionary uses a circuit-tier alias for these pipes, which is not their actual material.
        if (isHighPressurePipe(stack)) return itemIdentity(stack);
        if (stack.getItem() instanceof ItemFluidDisplay) return fluidKey(FluidRegistry.getFluid(stack.getItemDamage()));
        if (stack.getItem() instanceof MetaGeneratedItemX32 generated && stack.getItemDamage() < 32000) {
            var prefix = generated.getOrePrefix(stack.getItemDamage());
            if (prefix != null && !PREFIXES.contains(prefix.name())) return itemIdentity(stack);
        }
        if (Block.getBlockFromItem(stack.getItem()) instanceof BlockMetal metal
            && !PREFIXES.contains(metal.mPrefix.name())) return itemIdentity(stack);
        Materials material = materialOf(stack);
        String key = materialKey(material);
        return key == null ? itemIdentity(stack) : key;
    }

    private static void seed(String key, String reason) {
        if (key != null && !BANNED.contains(key)) {
            BASE.add(key);
            KEPT.putIfAbsent(key, reason);
        }
    }

    private static boolean replacement(String name) {
        return name.startsWith("Mechanical_") || name.startsWith("Armor_")
            || name.startsWith("Augment_")
            || name.equals("ModificationTable")
            || name.startsWith("Seismic_Prospector_")
            || name.startsWith("Generator_Naquadah_")
            || name.startsWith("RodNaquadah")
            || name.startsWith("DepletedRodNaquadah")
            || name.startsWith("WetTransformer_")
            || name.matches(
                "(?:Electric_(?:Motor|Pump|Piston)|Conveyor_Module|Robot_Arm|Emitter|Sensor|Field_Generator)_.*");
    }

    public static void initialize() {
        if (ready) return;
        PREFIXES.addAll(read("original-prefixes.txt"));
        TOOLS.addAll(read("original-tool-types.txt"));
        PACK_MODS.addAll(read("pack-mods.txt"));
        PACK_MODS.addAll(OWNED_MODS);
        for (String name : read("excluded-materials.txt")) {
            String key = materialKey(materialField(name));
            if (key != null) BANNED.add(key);
        }
        for (String name : read("original-materials.txt"))
            seed(materialKey(materialField(name)), "original IIS material");
        seed(materialKey(Materials.Electrotine), "GregTech dust for ProjectRed components");
        for (String name : read("original-fluids.txt"))
            seed(fluidKey(FluidRegistry.getFluid(name)), "original IIS fluid");
        for (var container : FluidContainerRegistry.getRegisteredFluidContainerData()) {
            if (valid(container.filledContainer) && !OWNED_MODS.contains(mod(container.filledContainer.getItem()))
                && PACK_MODS.contains(mod(container.filledContainer.getItem()))) {
                seed(fluidKey(container.fluid.getFluid()), "fluid supplied by a pack mod");
            }
        }
        for (Object registered : Item.itemRegistry) {
            if (registered instanceof MetaGeneratedTool tool) {
                for (int id = 0; id < 32766; id += 2) {
                    ItemStack stack = new ItemStack(tool, 1, id);
                    var stats = tool.getToolStats(stack);
                    if (stats != null && TOOLS.contains(
                        stats.getClass()
                            .getSimpleName()
                            .replace("_", "")))
                        seed(key(stack), "original IIS tool family");
                }
            }
        }
        Set<String> originals = read("original-items.txt");
        Item registeredComb = (Item) Item.itemRegistry.getObject("gregtech:gt.comb");
        for (String name : read("original-combs.txt")) {
            try {
                var type = gregtech.common.items.CombType.valueOf(name);
                if (!BANNED.contains(materialKey(type.material))
                    && registeredComb instanceof gregtech.common.items.ItemComb combItem) {
                    String comb = key(combItem.getStackForType(type));
                    seed(comb, "original IIS bee comb: " + name);
                    COMBS.add(comb);
                }
            } catch (IllegalArgumentException ignored) {
                // An upstream rename must be reviewed against the historical manifest.
            }
        }
        Set<String> machineNames = read("original-machine-names.txt");
        // Keep non-magical bees for materials already approved by IIS, including gases and alloys.
        // Their recipes must not disappear merely because the comb identity was added after the original pack.
        if (registeredComb instanceof gregtech.common.items.ItemComb combItem) {
            for (var type : gregtech.common.items.CombType.VALUES) {
                if (type.isIISMagical() || (!BASE.contains(materialKey(type.material))
                    && !Set.of("ENERGY", "MARS", "ENDDUST").contains(type.name()))) continue;
                String comb = key(combItem.getStackForType(type));
                seed(comb, "bee comb for an IIS material: " + type.name());
                COMBS.add(comb);
            }
        }
        Set<String> roots = new HashSet<>();
        Set<String> replacements = new HashSet<>();
        if (!gregtech.api.enums.Mods.NewHorizonsCoreMod.isModLoaded()) {
            seed(materialKey(Materials.Aluminiumoxide), "Mars stone centrifugation");
            seed(materialKey(Materials.Pollution), "spent adsorption filter recycling");
            seed(materialKey(Materials.AshDark), "spent adsorption filter recycling");
            for (ItemStack part : IISMassProduction.forestryComponents()) {
                String identity = key(part);
                seed(identity, "Forestry production");
                roots.add(identity);
            }
            if (IISExpedition.tank != null) {
                String tank = key(new ItemStack(IISExpedition.tank));
                seed(tank, "Galacticraft rocket components");
                roots.add(tank);
                for (int tier = 2; tier <= 3; tier++) {
                    var item = cpw.mods.fml.common.registry.GameRegistry.findItem("dreamcraft", "SchematicsTier" + tier);
                    if (item == null) continue;
                    String chip = key(new ItemStack(item));
                    seed(chip, "Galacticraft schematic chip");
                    roots.add(chip);
                }
            }
            // Preserve the feedstocks for HDCS, the platinum-group metals and the MAR-Ce-M200 bath.
            for (var compound : List.of(WerkstoffLoader.MagnetoResonaticDust, WerkstoffLoader.Prasiolite,
                WerkstoffLoader.BismuthTellurite, WerkstoffLoader.CubicZirconia, WerkstoffLoader.YttriumOxide,
                WerkstoffLoader.SodiumRuthenate, WerkstoffLoader.RutheniumTetroxide, WerkstoffLoader.LeachResidue,
                WerkstoffLoader.ZincSulfate, WerkstoffLoader.CrudeRhMetall, WerkstoffLoader.RHSalt,
                WerkstoffLoader.SodiumNitrate, WerkstoffLoader.RHNitrate, WerkstoffLoader.RhFilterCake,
                WerkstoffLoader.ReRh, GGMaterial.lithiumChloride)) {
                String dust = key(compound.get(OrePrefixes.dust, 1));
                seed(dust, "IIS industrial alloy feedstock");
                roots.add(dust);
            }
            for (var gem : List.of(WerkstoffLoader.Prasiolite, WerkstoffLoader.CubicZirconia)) {
                String flawed = key(gem.get(OrePrefixes.gemFlawed, 1));
                seed(flawed, "IIS industrial alloy feedstock");
                roots.add(flawed);
            }
            for (var solution : List.of(WerkstoffLoader.RutheniumTetroxideSollution,
                WerkstoffLoader.HotRutheniumTetroxideSollution, WerkstoffLoader.RutheniumTetroxide,
                WerkstoffLoader.RHSulfate, WerkstoffLoader.RHSulfateSolution, WerkstoffLoader.RHSaltSolution,
                WerkstoffLoader.RHFilterCakeSolution)) {
                String fluid = fluidKey(solution.getFluidOrGas(1).getFluid());
                seed(fluid, "IIS industrial alloy solution");
                roots.add(fluid);
            }
            String salt = fluidKey(GGMaterial.lithiumChloride.getMolten(144).getFluid());
            seed(salt, "MAR-Ce-M200 salt bath");
            roots.add(salt);
            for (var material : List.of(Materials.Lepidolite, Materials.Cryolite, Materials.Quartzite,
                Materials.Amethyst, Materials.Tellurium, Materials.SteelMagnetic)) {
                seed(materialKey(material), "IIS industrial alloy feedstock");
            }
            // A casing may only use a gear or a frame. Keep the primary metal and its intermediate forms
            // independently, otherwise the cheapest route can terminate at recycling the finished casing.
            for (var metal : IISIndustrialAlloys.METALS) {
                for (var prefix : List.of(OrePrefixes.dust, OrePrefixes.ingotHot, OrePrefixes.ingot,
                    OrePrefixes.plate, OrePrefixes.plateDouble, OrePrefixes.stick, OrePrefixes.stickLong,
                    OrePrefixes.gearGt, OrePrefixes.frameGt, OrePrefixes.rotor, OrePrefixes.bolt, OrePrefixes.screw)) {
                    if (!metal.hasItemType(prefix)) continue;
                    var part = metal.get(prefix, 1);
                    if (!valid(part)) continue;
                    seed(key(part), "IIS industrial metal");
                    roots.add(key(part));
                }
                var melt = WerkstoffLoader.molten.get(metal);
                if (melt != null) {
                    seed(fluidKey(melt), "IIS industrial metal melt");
                    roots.add(fluidKey(melt));
                }
            }
            for (var alloy : IISIndustrialAlloys.ALLOYS) {
                var forms = gtPlusPlus.core.material.Material.mComponentMap.get(alloy.getUnlocalizedName());
                if (forms == null) continue;
                for (var part : forms.values()) {
                    if (!valid(part)) continue;
                    seed(key(part), "IIS industrial alloy");
                    roots.add(key(part));
                }
                var melt = alloy.getFluidStack(144);
                if (melt != null && melt.getFluid() != null) {
                    var id = fluidKey(melt.getFluid());
                    seed(id, "IIS industrial alloy melt");
                    roots.add(id);
                }
            }
            for (ItemStack part : IISMassProcessing.parts()) {
                seed(key(part), "Mass Processing");
                roots.add(key(part));
            }
            for (ItemStack part : IISMassProduction.expansionParts()) {
                seed(key(part), "Industrial processing and quantum uplink");
                roots.add(key(part));
            }
            for (ItemStack part : IISMassProduction.components()) {
                String identity = key(part);
                seed(identity, "Mass Production multiblock or structural component");
                roots.add(identity);
            }
        }
        for (var material : List.of(Materials.SiliconTetrafluoride, Materials.AluminiumFluoride)) {
            String id = materialKey(material);
            seed(id, "industrial fluoride chemistry");
            roots.add(id);
        }
        String chaff = key(ItemList.IC2_BioChaff.get(1));
        seed(chaff, "industrial biomass");
        roots.add(chaff);
        for (int meta : new int[] { 0, 1, 8, 9 }) {
            String concrete = key(new ItemStack(GregTechAPI.sBlockConcretes, 1, meta));
            seed(concrete, "original IIS concrete");
            roots.add(concrete);
        }
        for (int id = 5165; id <= 5167; id++) {
            String pressurePipe = key(GregTechAPI.METATILEENTITIES[id].getStackForm(1));
            seed(pressurePipe, "original IIS high-pressure pipe");
            roots.add(pressurePipe);
        }
        String cleanroomGlass = key(new ItemStack(bartworks.common.loaders.ItemRegistry.bw_glasses[0]));
        seed(cleanroomGlass, "modern cleanroom window");
        roots.add(cleanroomGlass);
        for (var compound : List.of(
            BotWerkstoffMaterialPool.TungsticAcid,
            BotWerkstoffMaterialPool.TungstenTrioxide,
            WerkstoffLoader.CalciumChloride)) {
            String dust = key(compound.get(OrePrefixes.dust));
            seed(dust, "modern form of an original IIS tungsten intermediate");
            roots.add(dust);
        }
        for (var compound : List.of(
            WerkstoffLoader.IrOsLeachResidue,
            WerkstoffLoader.IrLeachResidue,
            WerkstoffLoader.IridiumDioxide,
            WerkstoffLoader.IridiumChloride)) {
            String dust = key(compound.get(OrePrefixes.dust));
            seed(dust, "modern form of an original IIS platinum-line intermediate");
            roots.add(dust);
        }
        for (var solution : List.of(
            WerkstoffLoader.AcidicOsmiumSolution,
            WerkstoffLoader.OsmiumSolution,
            WerkstoffLoader.AcidicIridiumSolution)) {
            String fluid = fluidKey(
                solution.getFluidOrGas(1)
                    .getFluid());
            seed(fluid, "modern form of an original IIS platinum-line solution");
            roots.add(fluid);
        }
        for (Fluid fluid : List.of(
            ItemList.sIndiumConcentrate,
            ItemList.sLeadZincSolution,
            ItemList.sBlueVitriol,
            ItemList.sNickelSulfate)) {
            String solution = fluidKey(fluid);
            seed(solution, "original IIS ore-processing solution");
            roots.add(solution);
        }
        replacements.add(key(new ItemStack(bartworks.common.loaders.ItemRegistry.PUMPBLOCK)));
        for (ItemList item : ItemList.values()) {
            if (!item.hasBeenSet()) continue;
            ItemStack stack = item.get(1);
            if (!valid(stack) || IISProgression.isDisabled(stack)) continue;
            if (stack.getItem() instanceof gregtech.api.items.ItemAugmentCore core && core.core.getChargeTier() > 8
                || item == ItemList.Armor_Frame_Infinity
                || item == ItemList.Armor_Chip_T3
                || item == ItemList.Augment_SpaceSuit
                || item == ItemList.Augment_HoloInventory
                || item == ItemList.Augment_CreativeFlight
                || item == ItemList.Augment_ForceField
                || item == ItemList.Generator_Naquadah_Mark_IV
                || item == ItemList.Generator_Naquadah_Mark_V
                || item == ItemList.NaquadahFuelRefinery
                || item.name()
                    .matches(
                        "Augment_(?:GogglesOfRevealing|ApprenticeStriders|ArchmageStriders|EldritchStriders|Terrasteel)")) {
                BANNED.add(key(stack));
                continue;
            }
            if (originals.contains(item.name())) {
                seed(key(stack), "original IIS item: " + item.name());
                roots.add(key(stack));
            }
            if (replacement(item.name())) replacements.add(key(stack));
            if (item.name()
                .startsWith("Armor_")
                || item.name()
                    .startsWith("Augment_")
                || item == ItemList.ModificationTable)
                seed(key(stack), "explicitly retained modern modular armor system");
            if (item.name()
                .startsWith("WetTransformer_")
                || item.name()
                    .startsWith("RodNaquadah")
                || item.name()
                    .startsWith("DepletedRodNaquadah"))
                seed(key(stack), "explicitly retained modern energy system");
            if (item.name()
                .startsWith("Mechanical_"))
                seed(key(stack), "approved modular armor assembled in the modification table");
            if (switch (item) {
                case Hatch_Output_Bus_ME, Hatch_Output_ME, Hatch_Input_Bus_ME, Hatch_Input_Bus_ME_Advanced,
                    Hatch_Input_ME, Hatch_Input_ME_Advanced, Hatch_CraftingInput_Bus_ME,
                    Hatch_CraftingInput_Bus_ME_ItemOnly, Hatch_CraftingInput_Bus_Slave,
                    Hatch_PatternProvider_Crafting_IV, Hatch_PatternProvider_Crafting_LuV,
                    Hatch_PatternProvider_Crafting_ZPM, Hatch_PatternProvider_Crafting_UV,
                    Hatch_PatternProvider_Crafting_UHV, LargeMolecularAssembler -> true;
                default -> false;
            }) {
                String me = key(stack);
                seed(me, "ME network integration");
                roots.add(me);
            }
            if (item == ItemList.HV_Coil || item == ItemList.EV_Coil
                || item == ItemList.IV_Coil
                || item == ItemList.LuV_Coil
                || item == ItemList.ZPM_Coil
                || item == ItemList.UV_Coil) {
                seed(key(stack), "voltage coil for power hatches");
                roots.add(key(stack));
            }
            if (item == ItemList.CokeOvenCasing) {
                seed(key(stack), "GregTech coke oven casing bricks");
                roots.add(key(stack));
            }
        }
        if (IISCokeOvenItems.cokeOvenBrick != null) {
            String brick = key(IISCokeOvenItems.brick(1));
            String unfired = key(IISCokeOvenItems.unfired(1));
            seed(brick, "GregTech coke oven brick item");
            seed(unfired, "GregTech unfired coke oven brick");
            roots.add(brick);
            roots.add(unfired);
            if (IISCokeOvenItems.woodenBrickForm != null) {
                String form = key(IISCokeOvenItems.woodenForm(1));
                seed(form, "GregTech wooden brick form for coke oven bricks");
                roots.add(form);
            }
        }
        for (var item : gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList.values()) {
            if (item.hasBeenSet() && switch (item) {
                case Controller_SteamMaceratorMulti, Controller_SteamWasherMulti, Controller_SteamCentrifugeMulti, Controller_SteamForgeHammerMulti, Controller_SteamMixerMulti, Controller_SteamCompressorMulti, Controller_SteamAlloySmelterMulti, Controller_SteamFurnaceMulti, Hatch_Input_Steam, Hatch_Input_Bus_Steam, Hatch_Output_Bus_Steam -> true;
                default -> false;
            } && !IISProgression.isDisabled(item.get(1))) {
                String steam = key(item.get(1));
                seed(steam, "steam processing multiblock or dedicated hatch");
                replacements.add(steam);
            }
            if (item.hasBeenSet() && item.name()
                .startsWith("Transformer_HA_") && !IISProgression.isDisabled(item.get(1))) {
                seed(key(item.get(1)), "approved high-amperage transformer");
                roots.add(key(item.get(1)));
            }
        }
        for (var item : tectech.thing.CustomItemList.values()) {
            if (item.hasBeenSet()
                && (item == tectech.thing.CustomItemList.Machine_Multi_Transformer
                    || item == tectech.thing.CustomItemList.eM_Power
                    || item.name()
                        .startsWith("eM_energyMulti")
                    || item.name()
                        .startsWith("eM_dynamoMulti"))
                && !IISProgression.isDisabled(item.get(1))) {
                seed(key(item.get(1)), "approved active transformer or structural dependency");
                roots.add(key(item.get(1)));
            }
        }
        for (int id = 1; id < GregTechAPI.METATILEENTITIES.length; id++) {
            var machine = GregTechAPI.METATILEENTITIES[id];
            if (machine == null || IISProgression.isDisabled(machine.getStackForm(1))) continue;
            String key = key(machine.getStackForm(1));
            if (machine.getClass().getName().startsWith("com.gtnewhorizon.cropsnh.")) {
                seed(key, "CropsNH machines within the IIS voltage limit");
                roots.add(key);
            }
            if (machineNames.contains(machine.getMetaName()) || machine.getClass()
                .getPackage()
                .getName()
                .equals("gregtech.common.iis")) {
                seed(key, "original IIS machine or approved IIS port");
                roots.add(key);
            }
            if (machine.getClass()
                .getSimpleName()
                .equals("MTESteamWaterPump")
                || machine.getClass()
                    .getSimpleName()
                    .equals("MTEWaterPump")) {
                seed(key, "explicitly retained modern water pump");
                replacements.add(key);
            }
            if (machine.getClass()
                .getSimpleName()
                .equals("MTECokeOven")
                || machine.getClass()
                    .getSimpleName()
                    .equals("MTEHatchCokeOven")) {
                seed(key, "GregTech coke oven progression (replaces Railcraft)");
                roots.add(key);
            }
            if (machine instanceof RecipeMapWorkable workable) {
                for (RecipeMap<?> map : workable.getAvailableRecipeMaps()) {
                    CONTROLLERS.computeIfAbsent(map, ignored -> new ArrayList<>())
                        .add(key);
                    if (BASE.contains(key)) MAPS.add(map);
                }
            }
        }
        // The mod's non-machine displays/hand operations and the original IC2 reactor viewer.
        MAPS.addAll(
            Arrays.asList(
                RecipeMaps.scannerFakeRecipes,
                RecipeMaps.assemblylineVisualRecipes,
                RecipeMaps.cutterFakeRecipes,
                RecipeMaps.ic2NuclearFakeRecipes,
                RecipeMaps.cauldronRecipe,
                IISRecipeMaps.DISASSEMBLER,
                IISRecipeMaps.FILTER,
                IISRecipeMaps.ORGANIC_REPLICATOR));
        for (RecipeMap<?> map : RecipeMap.ALL_RECIPE_MAPS.values()) {
            if (map == IISRecipeMaps.DISASSEMBLER || map == RecipeMaps.replicatorRecipes) continue;
            for (GTRecipe recipe : map.getAllRecipes()) {
                if (recipe.mFakeRecipe || IISProgression.isDisabled(recipe)) continue;
                List<List<String>> inputs = itemInputs(
                    recipe.mInputs,
                    recipe instanceof GTRecipe.GTRecipe_WithAlt alt ? alt.mOreDictAlt : null);
                addFluids(inputs, recipe.mFluidInputs);
                if (valid(recipe.mSpecialItems instanceof ItemStack special ? special : null))
                    inputs.add(Collections.singletonList(key((ItemStack) recipe.mSpecialItems)));
                if (!MAPS.contains(map)) {
                    List<String> controllers = CONTROLLERS.get(map);
                    if (controllers == null || controllers.isEmpty()) continue;
                    inputs.add(controllers);
                }
                List<String> outputs = outputs(recipe.mOutputs, recipe.mFluidOutputs);
                index(new Route(inputs, outputs, map, gregtech.api.util.GTUtility.getTier(recipe.mEUt)));
            }
        }
        List<IRecipe> crafting = CraftingManager.getInstance()
            .getRecipeList();
        for (IRecipe recipe : crafting) {
            if (!valid(recipe.getRecipeOutput()) || IISProgression.isDisabled(recipe)) continue;
            List<List<String>> inputs = new ArrayList<>();
            Object[] ingredients = craftingInputs(recipe);
            if (ingredients == null) continue;
            for (Object ingredient : ingredients) {
                var alternatives = new ArrayList<String>();
                if (ingredient instanceof ItemStack stack && valid(stack)) alternatives.add(key(stack));
                else if (ingredient instanceof List<?>list) {
                    for (int i = 0; i < list.size(); i++) {
                        if (list.get(i) instanceof ItemStack stack && valid(stack)) alternatives.add(key(stack));
                    }
                }
                if (!alternatives.isEmpty()) inputs.add(alternatives);
            }
            index(new Route(inputs, Collections.singletonList(key(recipe.getRecipeOutput())), null, 0));
        }
        FurnaceRecipes.smelting()
            .getSmeltingList()
            .forEach((input, output) -> {
                if (valid(input) && valid(output)) index(
                    new Route(
                        Collections.singletonList(Collections.singletonList(key(input))),
                        Collections.singletonList(key(output)),
                        null,
                        0));
            });
        for (var recipe : GTRecipe.RecipeAssemblyLine.sAssemblylineRecipes) addAssemblyLine(recipe);
        for (var recipe : TecTechRecipeMaps.researchableALRecipeList) addAssemblyLine(recipe);
        // Positive-cost relaxation finds manufacturing routes without accepting recycling cycles as a source.
        List<Route> routes = PRODUCERS.values()
            .stream()
            .flatMap(List::stream)
            .distinct()
            .toList();
        for (int pass = 0; pass < 64; pass++) {
            boolean changed = false;
            for (Route route : routes) {
                int cost = route.cost();
                if (cost == Integer.MAX_VALUE) continue;
                for (String output : route.outputs) {
                    if (cost < COSTS.getOrDefault(output, Integer.MAX_VALUE) && !BASE.contains(output)) {
                        COSTS.put(output, cost);
                        PARENTS.put(output, route);
                        changed = true;
                    }
                }
            }
            if (!changed) break;
        }
        roots.addAll(replacements);
        roots.remove(null);
        replacements.remove(null);
        for (Route route : routes) {
            if (route.cost() != Integer.MAX_VALUE && route.inputs.stream()
                .anyMatch(
                    group -> group.stream()
                        .anyMatch(COMBS::contains)))
                retain(route, "processing a retained IIS bee comb", new HashSet<>());
        }
        // Keep one viable modern route for core materials as well as the retained machine/component identities.
        for (String resource : BASE) if (resource.startsWith("material:")) roots.add(resource);
        for (String root : roots.stream()
            .sorted()
            .toList()) {
            Route route = PRODUCERS.getOrDefault(root, Collections.emptyList())
                .stream()
                .filter(candidate -> candidate.cost() != Integer.MAX_VALUE)
                .min(Comparator.comparingInt(Route::cost))
                .orElse(null);
            if (route != null) {
                KEPT.putIfAbsent(root, "approved modern replacement");
                retain(route, root, new HashSet<>());
            } else if (replacements.contains(root)) {
                UNRESOLVED.add(root);
                for (Route candidate : PRODUCERS.getOrDefault(root, Collections.emptyList())) {
                    for (List<String> alternatives : candidate.inputs) if (alternatives.stream()
                        .allMatch(k -> cost(k) == Integer.MAX_VALUE)) {
                            for (String dependency : alternatives) MISSING.put(
                                root + " <- " + dependency,
                                PRODUCERS.getOrDefault(dependency, Collections.emptyList())
                                    .toString());
                        }
                }
            }
        }
        ready = true;
        GTLoggers.GT_FML_LOGGER.info(
            "IIS content profile: {} retained resources, {} recipe maps; {} optional replacements without an available route",
            KEPT.size(),
            MAPS.size(),
            UNRESOLVED.size());
        PRODUCERS.clear();
        COSTS.clear();
        PARENTS.clear();
    }

    private static Object[] craftingInputs(IRecipe recipe) {
        if (recipe instanceof ShapedRecipes shaped) return shaped.recipeItems;
        if (recipe instanceof ShapelessRecipes shapeless) return shapeless.recipeItems.toArray();
        if (recipe instanceof ShapedOreRecipe shaped) return shaped.getInput();
        if (recipe instanceof ShapelessOreRecipe shapeless) return shapeless.getInput()
            .toArray();
        return null;
    }

    private static List<List<String>> itemInputs(ItemStack[] items, ItemStack[][] alternatives) {
        List<List<String>> result = new ArrayList<>();
        for (int i = 0; i < items.length; i++) {
            List<String> group = new ArrayList<>();
            if (alternatives != null && i < alternatives.length && alternatives[i] != null) {
                for (ItemStack stack : alternatives[i])
                    if (valid(stack) && !IISProgression.isDisabled(stack)) group.add(key(stack));
            } else if (valid(items[i])) group.add(key(items[i]));
            if (!group.isEmpty()) result.add(group);
        }
        return result;
    }

    private static void addFluids(List<List<String>> inputs, FluidStack[] fluids) {
        if (fluids == null) return;
        for (FluidStack stack : fluids) if (stack != null && stack.getFluid() != null)
            inputs.add(Collections.singletonList(fluidKey(stack.getFluid())));
    }

    private static List<String> outputs(ItemStack[] items, FluidStack[] fluids) {
        List<String> result = new ArrayList<>();
        for (ItemStack stack : items) if (valid(stack)) result.add(key(stack));
        if (fluids != null) for (FluidStack stack : fluids)
            if (stack != null && stack.getFluid() != null) result.add(fluidKey(stack.getFluid()));
        return result;
    }

    private static void addAssemblyLine(GTRecipe.RecipeAssemblyLine recipe) {
        if (!valid(recipe.mOutput) || IISProgression.isDisabled(recipe)) return;
        var inputs = itemInputs(recipe.mInputs, recipe.mOreDictAlt);
        addFluids(inputs, recipe.mFluidInputs);
        if (valid(recipe.mResearchItem)) inputs.add(Collections.singletonList(key(recipe.mResearchItem)));
        index(
            new Route(
                inputs,
                Collections.singletonList(key(recipe.mOutput)),
                RecipeMaps.assemblylineVisualRecipes,
                gregtech.api.util.GTUtility.getTier(recipe.mEUt)));
    }

    private static String itemNamespace(String resource) {
        int separator = resource.indexOf(':', 5);
        return separator < 0 ? ""
            : resource.substring(5, separator)
                .toLowerCase(Locale.ROOT);
    }

    private static boolean available(String resource) {
        if (resource == null || BANNED.contains(resource)) return false;
        if (BASE.contains(resource)) return true;
        if (resource.startsWith("item:")) {
            String mod = itemNamespace(resource);
            return !OWNED_MODS.contains(mod) && PACK_MODS.contains(mod);
        }
        return false;
    }

    private static int cost(String resource) {
        if (resource == null || BANNED.contains(resource)) return Integer.MAX_VALUE;
        if (resource.startsWith("item:")) {
            String namespace = itemNamespace(resource);
            if (!PACK_MODS.contains(namespace)) return Integer.MAX_VALUE;
        }
        return available(resource) ? 0 : COSTS.getOrDefault(resource, Integer.MAX_VALUE);
    }

    private static void index(Route route) {
        for (String output : route.outputs) {
            if (output != null && !BANNED.contains(output)
                && route.inputs.stream()
                    .noneMatch(group -> group.contains(output)))
                PRODUCERS.computeIfAbsent(output, ignored -> new ArrayList<>())
                    .add(route);
        }
    }

    private static void retain(Route route, String reason, Set<String> visited) {
        if (route.map != null) MAPS.add(route.map);
        for (String output : route.outputs) if (output != null && !BANNED.contains(output))
            KEPT.putIfAbsent(output, "manufacturing route for " + reason);
        for (List<String> alternatives : route.inputs) {
            String selected = alternatives.stream()
                .filter(resource -> cost(resource) != Integer.MAX_VALUE)
                .min(
                    Comparator.comparingInt(IISContentPolicy::cost)
                        .thenComparing(Comparator.naturalOrder()))
                .orElse(null);
            if (selected == null || !visited.add(selected)) continue;
            KEPT.putIfAbsent(selected, "dependency of " + reason);
            if (!available(selected) && PARENTS.containsKey(selected)) retain(PARENTS.get(selected), selected, visited);
        }
    }

    private record Route(List<List<String>> inputs, List<String> outputs, RecipeMap<?> map, int tier) {

        int cost() {
            long total = 1;
            int requiredTier = tier;
            for (String output : outputs) if (BANNED.contains(output)) return Integer.MAX_VALUE;
            for (List<String> alternatives : inputs) {
                int minimum = alternatives.stream()
                    .mapToInt(IISContentPolicy::cost)
                    .min()
                    .orElse(Integer.MAX_VALUE);
                if (minimum == Integer.MAX_VALUE) return minimum;
                requiredTier = Math.max(requiredTier, minimum / 10000);
                total += minimum % 10000;
                if (total >= 10000) return Integer.MAX_VALUE;
            }
            return requiredTier * 10000 + (int) total;
        }
    }

    public static boolean isDisabled(ItemStack stack) {
        if (!ready || !valid(stack)) return false;
        if (!OWNED_MODS.contains(mod(stack.getItem()))) return !PACK_MODS.contains(mod(stack.getItem()));
        if (stack.getItem() instanceof MetaGeneratedTool tool) {
            if (BANNED.contains(materialKey(MetaGeneratedTool.getPrimaryMaterial(stack)))
                || BANNED.contains(materialKey(MetaGeneratedTool.getSecondaryMaterial(stack)))) return true;
            var stats = tool.getToolStats(stack);
            return stats != null && !TOOLS.contains(
                stats.getClass()
                    .getSimpleName()
                    .replace("_", ""));
        }
        String key = key(stack);
        return key != null && (BANNED.contains(key) || !KEPT.containsKey(key));
    }

    public static boolean isDisabled(Fluid fluid) {
        return ready && fluid != null && !KEPT.containsKey(fluidKey(fluid));
    }

    public static boolean isDisabled(RecipeMap<?> map) {
        return ready && !MAPS.contains(map);
    }

    public static boolean isDisabledMaterial(Materials material) {
        String key = materialKey(material);
        return ready && key != null && !KEPT.containsKey(key);
    }
}
