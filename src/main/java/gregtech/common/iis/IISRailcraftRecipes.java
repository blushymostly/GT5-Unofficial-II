package gregtech.common.iis;

import static gregtech.api.enums.Mods.Forestry;
import static gregtech.api.enums.Mods.Railcraft;
import static gregtech.api.recipe.RecipeMaps.assemblerRecipes;
import static gregtech.api.util.GTModHandler.getModItem;
import static gregtech.api.util.GTOreDictUnificator.get;
import static gregtech.api.util.GTRecipeBuilder.HALF_INGOTS;
import static gregtech.api.util.GTRecipeBuilder.INGOTS;
import static gregtech.api.util.GTRecipeBuilder.SECONDS;

import java.util.List;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OreDictNames;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.TierEU;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTUtility;

/**
 * GTNH-style simplified Railcraft multiblock crafts for IIS (no NewHorizonsCoreMod).
 * <p>
 * Ports assembler / easy crafting paths for tanks, boilers, water tanks, steam engines,
 * rolling machine, steam oven, rock crusher, blast-furnace bricks, and coke-oven bricks
 * (hammer + rod dust crafts; OP sand/plank + iron → 6 paths removed).
 */
final class IISRailcraftRecipes {

    private static final long CRAFT = GTModHandler.RecipeBits.NOT_REMOVABLE | GTModHandler.RecipeBits.BUFFERED
        | GTModHandler.RecipeBits.DO_NOT_CHECK_FOR_COLLISIONS;

    private IISRailcraftRecipes() {}

    static void register() {
        if (!Railcraft.isModLoaded()) return;

        cokeOvenBricks();
        waterTanks();
        boilerTanks();
        steamEngines();
        multiblockControllers();
    }

    /** Drop every table craft for {@code output} (incl. NOT_REMOVABLE) + delayed buffered sweep. */
    private static void forceClearTableCrafts(ItemStack output) {
        @SuppressWarnings("unchecked")
        List<IRecipe> crafting = CraftingManager.getInstance()
            .getRecipeList();
        crafting.removeIf(recipe -> GTUtility.areStacksEqual(recipe.getRecipeOutput(), output, true));
        GTModHandler.removeRecipeByOutput(output);
        GTModHandler.removeRecipeByOutputDelayed(output);
    }

    /**
     * Coke Oven Brick (alpha 7) — drop OP sand + iron/plate → 6 crafts (slime / fireclay binders)
     * and vanilla Railcraft brick+sand paths; keep GTNH-style hammer + iron-rod + dust table crafts.
     * Wet-brick mixer → furnace remains in {@code scripts/RailCraft.zs}.
     */
    private static void cokeOvenBricks() {
        forceClearTableCrafts(getModItem(Railcraft.ID, "machine.alpha", 1L, 7));

        // Clay dust → 1
        GTModHandler.addCraftingRecipe(
            getModItem(Railcraft.ID, "machine.alpha", 1L, 7),
            CRAFT,
            new Object[] { "SSS", "IhI", "SDS", 'S', new ItemStack(Blocks.sand, 1, 0), 'I',
                OrePrefixes.stick.get(Materials.Iron), 'D', OrePrefixes.dust.get(Materials.Clay) });
        // Coal dust → 2
        GTModHandler.addCraftingRecipe(
            getModItem(Railcraft.ID, "machine.alpha", 2L, 7),
            CRAFT,
            new Object[] { "SSS", "IhI", "SDS", 'S', new ItemStack(Blocks.sand, 1, 0), 'I',
                OrePrefixes.stick.get(Materials.Iron), 'D', OrePrefixes.dust.get(Materials.Coal) });
        // Charcoal dust → 4
        GTModHandler.addCraftingRecipe(
            getModItem(Railcraft.ID, "machine.alpha", 4L, 7),
            CRAFT,
            new Object[] { "SSS", "IhI", "SDS", 'S', new ItemStack(Blocks.sand, 1, 0), 'I',
                OrePrefixes.stick.get(Materials.Iron), 'D', OrePrefixes.dust.get(Materials.Charcoal) });
    }

    /** Low/high-pressure boiler tanks — CoreMod shaped path (assembler already in AssemblerRecipes). */
    private static void boilerTanks() {
        GTModHandler.removeRecipeByOutput(getModItem(Railcraft.ID, "machine.beta", 1L, 3));
        GTModHandler.addCraftingRecipe(
            getModItem(Railcraft.ID, "machine.beta", 1L, 3),
            CRAFT,
            new Object[] { "PPP", "ShS", "PPP", 'P', OrePrefixes.itemCasing.get(Materials.Iron), 'S',
                OrePrefixes.screw.get(Materials.AnyIron) });

        GTModHandler.removeRecipeByOutput(getModItem(Railcraft.ID, "machine.beta", 1L, 4));
        GTModHandler.addCraftingRecipe(
            getModItem(Railcraft.ID, "machine.beta", 1L, 4),
            CRAFT,
            new Object[] { "PPP", "ShS", "PPP", 'P', OrePrefixes.itemCasing.get(Materials.Steel), 'S',
                OrePrefixes.screw.get(Materials.Steel) });
    }

    /**
     * Water Tank Siding (alpha 14) — drop OP plank + iron/plate → 6 crafts (slime / dust binders);
     * keep GTNH-style hammer + iron-rod + resin/rubber table crafts and assembler paths.
     */
    private static void waterTanks() {
        ItemStack tank = getModItem(Railcraft.ID, "machine.alpha", 1L, 14);
        if (tank == null) return;

        forceClearTableCrafts(tank);

        // Resin → 1
        GTModHandler.addCraftingRecipe(
            getModItem(Railcraft.ID, "machine.alpha", 1L, 14),
            CRAFT,
            new Object[] { "PPP", "IhI", "PSP", 'P', OrePrefixes.plank.get(Materials.Wood), 'I',
                OrePrefixes.stick.get(Materials.Iron), 'S', ItemList.IC2_Resin.get(1L) });
        // Rubber dust + iron rods → 2
        GTModHandler.addCraftingRecipe(
            getModItem(Railcraft.ID, "machine.alpha", 2L, 14),
            CRAFT,
            new Object[] { "PPP", "IhI", "PSP", 'P', OrePrefixes.plank.get(Materials.Wood), 'I',
                OrePrefixes.stick.get(Materials.Iron), 'S', OrePrefixes.dust.get(Materials.Rubber) });
        // Rubber dust + wrought-iron rods → 4
        GTModHandler.addCraftingRecipe(
            getModItem(Railcraft.ID, "machine.alpha", 4L, 14),
            CRAFT,
            new Object[] { "PPP", "IhI", "PSP", 'P', OrePrefixes.plank.get(Materials.Wood), 'I',
                OrePrefixes.stick.get(Materials.WroughtIron), 'S', OrePrefixes.dust.get(Materials.Rubber) });

        GTValues.RA.stdBuilder()
            .itemInputs(get(OrePrefixes.stick, Materials.Iron, 1), get(OrePrefixes.frameGt, Materials.Wood, 1))
            .itemOutputs(getModItem(Railcraft.ID, "machine.alpha", 1L, 14))
            .fluidInputs(Materials.Glue.getFluid(1 * HALF_INGOTS))
            .duration(10 * SECONDS)
            .eut(8)
            .addTo(assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(get(OrePrefixes.stick, Materials.WroughtIron, 1), get(OrePrefixes.frameGt, Materials.Wood, 2))
            .itemOutputs(getModItem(Railcraft.ID, "machine.alpha", 2L, 14))
            .fluidInputs(Materials.Glue.getFluid(1 * HALF_INGOTS))
            .duration(10 * SECONDS)
            .eut(8)
            .addTo(assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(get(OrePrefixes.stick, Materials.Iron, 1), get(OrePrefixes.frameGt, Materials.Wood, 4))
            .itemOutputs(getModItem(Railcraft.ID, "machine.alpha", 4L, 14))
            .fluidInputs(Materials.Rubber.getMolten(1 * INGOTS))
            .duration(20 * SECONDS)
            .eut(TierEU.RECIPE_LV)
            .addTo(assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(get(OrePrefixes.stick, Materials.WroughtIron, 1), get(OrePrefixes.frameGt, Materials.Wood, 8))
            .itemOutputs(getModItem(Railcraft.ID, "machine.alpha", 8L, 14))
            .fluidInputs(Materials.Rubber.getMolten(1 * INGOTS))
            .duration(20 * SECONDS)
            .eut(TierEU.RECIPE_LV)
            .addTo(assemblerRecipes);
    }

    /**
     * Steam engines without CoreMod EngineCore: Forestry sturdy casing + piston + lapis + plates
     * (same materials as GTNH EngineCore + plate assembler path).
     */
    private static void steamEngines() {
        if (!Forestry.isModLoaded()) return;
        ItemStack sturdy = getModItem(Forestry.ID, "sturdyMachine", 1L, 0);
        if (sturdy == null) return;

        engine(7, Materials.AnyCopper, Materials.AnyCopper, Materials.AnyCopper);
        engine(8, Materials.Steel, Materials.Steel, Materials.Steel);
        engine(9, Materials.Aluminium, Materials.Aluminium, Materials.Aluminium);

        // Assembler batch path: sturdy + piston + lapis + plates (circuit 10)
        assembleEngine(7, Materials.AnyCopper, TierEU.RECIPE_LV / 2);
        assembleEngine(8, Materials.Steel, TierEU.RECIPE_LV / 2);
        assembleEngine(9, Materials.Aluminium, TierEU.RECIPE_LV / 2);
    }

    private static void engine(int meta, Materials plate, Materials spring, Materials gear) {
        GTModHandler.addCraftingRecipe(
            getModItem(Railcraft.ID, "machine.beta", 1L, meta),
            CRAFT,
            new Object[] { "BLB", "SPS", "GCG", 'B', OrePrefixes.plate.get(plate), 'L',
                OrePrefixes.plate.get(Materials.Lapis), 'S', OrePrefixes.spring.get(spring), 'P',
                OreDictNames.craftingPiston, 'G', OrePrefixes.gearGt.get(gear), 'C',
                getModItem(Forestry.ID, "sturdyMachine", 1L, 0) });
    }

    private static void assembleEngine(int meta, Materials plate, long eut) {
        GTValues.RA.stdBuilder()
            .itemInputs(
                getModItem(Forestry.ID, "sturdyMachine", 1L, 0),
                new ItemStack(Blocks.piston, 1, 0),
                get(OrePrefixes.plate, Materials.Lapis, 1),
                get(OrePrefixes.plate, plate, 10))
            .circuit(10)
            .itemOutputs(getModItem(Railcraft.ID, "machine.beta", 1L, meta))
            .duration(10 * SECONDS)
            .eut(eut)
            .addTo(assemblerRecipes);
    }

    /**
     * Multiblock controllers / bricks that GTNH replaces with easier oredicted crafts.
     * Metas match GTNH Railcraft EnumMachineAlpha ordinals.
     */
    private static void multiblockControllers() {
        ItemStack sturdy = Forestry.isModLoaded() ? getModItem(Forestry.ID, "sturdyMachine", 1L, 0) : null;
        if (sturdy == null) sturdy = ItemList.Casing_SolidSteel.get(1);
        ItemStack carpenter = Forestry.isModLoaded() ? getModItem(Forestry.ID, "factory2", 1L, 2) : null;
        if (carpenter == null) carpenter = new ItemStack(Blocks.crafting_table);

        // Rolling Machine (alpha 8)
        GTModHandler.removeRecipeByOutput(getModItem(Railcraft.ID, "machine.alpha", 1L, 8));
        GTModHandler.addCraftingRecipe(
            getModItem(Railcraft.ID, "machine.alpha", 1L, 8),
            CRAFT,
            new Object[] { "GPG", "PXP", "hCf", 'P', OreDictNames.craftingPiston, 'G',
                OrePrefixes.gearGt.get(Materials.Iron), 'C', carpenter, 'X', sturdy });

        GTValues.RA.stdBuilder()
            .itemInputs(
                new ItemStack(Blocks.piston, 2, 0),
                get(OrePrefixes.gearGt, Materials.Iron, 2),
                sturdy)
            .circuit(8)
            .itemOutputs(getModItem(Railcraft.ID, "machine.alpha", 1L, 8))
            .duration(20 * SECONDS)
            .eut(TierEU.RECIPE_LV)
            .addTo(assemblerRecipes);

        // Steam Oven (alpha 3) — GTNH CoreMod recipe content, correct meta
        GTModHandler.removeRecipeByOutput(getModItem(Railcraft.ID, "machine.alpha", 1L, 3));
        GTModHandler.addCraftingRecipe(
            getModItem(Railcraft.ID, "machine.alpha", 2L, 3),
            CRAFT,
            new Object[] { "CSC", "SwS", "CSC", 'S', ItemList.Casing_SolidSteel, 'C',
                getModItem(Railcraft.ID, "machine.beta", 1L, 4) });

        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.Casing_SolidSteel.get(2), getModItem(Railcraft.ID, "machine.beta", 1L, 4))
            .circuit(3)
            .itemOutputs(getModItem(Railcraft.ID, "machine.alpha", 1L, 3))
            .duration(20 * SECONDS)
            .eut(TierEU.RECIPE_LV)
            .addTo(assemblerRecipes);

        // Rock Crusher (alpha 15)
        GTModHandler.removeRecipeByOutput(getModItem(Railcraft.ID, "machine.alpha", 1L, 15));
        GTModHandler.addCraftingRecipe(
            getModItem(Railcraft.ID, "machine.alpha", 1L, 15),
            CRAFT,
            new Object[] { "PBP", "PDP", "PPP", 'B', new ItemStack(Blocks.iron_bars, 1, 0), 'P',
                OrePrefixes.plate.get(Materials.Steel), 'D', new ItemStack(Blocks.dispenser, 1, 0) });

        GTValues.RA.stdBuilder()
            .itemInputs(
                get(OrePrefixes.plate, Materials.Steel, 6),
                new ItemStack(Blocks.iron_bars, 1, 0),
                new ItemStack(Blocks.dispenser, 1, 0))
            .circuit(15)
            .itemOutputs(getModItem(Railcraft.ID, "machine.alpha", 1L, 15))
            .duration(20 * SECONDS)
            .eut(TierEU.RECIPE_LV)
            .addTo(assemblerRecipes);

        // Advanced Coke Oven / Blast Furnace bricks (alpha 12)
        GTModHandler.removeRecipeByOutput(getModItem(Railcraft.ID, "machine.alpha", 1L, 12));
        GTModHandler.addCraftingRecipe(
            getModItem(Railcraft.ID, "machine.alpha", 4L, 12),
            CRAFT,
            new Object[] { "MBM", "BPB", "MBM", 'B', new ItemStack(Blocks.nether_brick), 'M',
                new ItemStack(Blocks.soul_sand), 'P', new ItemStack(Items.magma_cream) });
        // Infernal-brick variant (ScriptRailcraft makes brick.infernal from nether brick + soul sand)
        ItemStack infernal = getModItem(Railcraft.ID, "brick.infernal", 1L, 0);
        if (infernal != null) {
            GTModHandler.addCraftingRecipe(
                getModItem(Railcraft.ID, "machine.alpha", 4L, 12),
                CRAFT,
                new Object[] { "MBM", "BPB", "MBM", 'B', getModItem(Railcraft.ID, "brick.infernal", 1L, 0), 'M',
                    new ItemStack(Blocks.soul_sand), 'P', new ItemStack(Items.magma_cream) });
        }

        GTValues.RA.stdBuilder()
            .itemInputs(
                new ItemStack(Blocks.nether_brick, 4, 0),
                new ItemStack(Blocks.soul_sand, 4, 0),
                new ItemStack(Items.magma_cream, 1, 0))
            .circuit(12)
            .itemOutputs(getModItem(Railcraft.ID, "machine.alpha", 4L, 12))
            .duration(20 * SECONDS)
            .eut(TierEU.RECIPE_LV / 2)
            .addTo(assemblerRecipes);

        // Steam Turbine Housing (alpha 1)
        GTModHandler.removeRecipeByOutput(getModItem(Railcraft.ID, "machine.alpha", 1L, 1));
        GTModHandler.addCraftingRecipe(
            getModItem(Railcraft.ID, "machine.alpha", 1L, 1),
            CRAFT,
            new Object[] { "PBP", "PwP", "LHW", 'P', OrePrefixes.plate.get(Materials.Steel), 'H',
                getModItem(Railcraft.ID, "machine.beta", 1L, 4), 'B', new ItemStack(Blocks.iron_bars, 1, 0), 'L',
                new ItemStack(Items.lava_bucket, 1, 0), 'W', new ItemStack(Items.water_bucket, 1, 0) });
    }
}
