package gregtech.common.iis;

import static gregtech.api.enums.Mods.Railcraft;
import static gregtech.api.enums.Mods.TinkerConstruct;
import static gregtech.api.recipe.RecipeMaps.extractorRecipes;
import static gregtech.api.util.GTModHandler.getModItem;
import static gregtech.api.util.GTRecipeBuilder.SECONDS;
import static gregtech.api.util.GTRecipeBuilder.WILDCARD;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Mods;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.util.GTModHandler;

/**
 * GTNH-style GregTech Coke Oven crafts for IIS (no NewHorizonsCoreMod).
 * <p>
 * Progression uses GT controller / casings / hatch. Brick path mirrors CoreMod:
 * wooden brick form → unfired coke oven bricks → furnace → fired bricks. The
 * knife + {@code plankWood} form craft is the primary path and does <b>not</b>
 * require Tinkers Construct. Railcraft {@code machine.alpha:7} table crafts are
 * cleared elsewhere; leftovers convert to GT bricks.
 */
final class IISCokeOvenRecipes {

    private static final long CRAFT = GTModHandler.RecipeBits.NOT_REMOVABLE | GTModHandler.RecipeBits.BUFFERED
        | GTModHandler.RecipeBits.DO_NOT_CHECK_FOR_COLLISIONS;

    private IISCokeOvenRecipes() {}

    static void register() {
        if (IISCokeOvenItems.woodenBrickForm == null || IISCokeOvenItems.unfiredCokeOvenBrick == null
            || IISCokeOvenItems.cokeOvenBrick == null) {
            return;
        }
        bricks();
        multiblockParts();
        railcraftConversion();
    }

    /**
     * GTNH CoreMod pattern: knife + plankWood → Wooden Brick Form (no TiC);
     * clay+sand+form → unfired ×3; smelt → fired; 2×2 fired → casing.
     */
    private static void bricks() {
        woodenBrickFormCrafts();

        // Form is a durable container (WILDCARD matches any damage; returned +1).
        GTModHandler.addCraftingRecipe(
            IISCokeOvenItems.unfired(3),
            CRAFT,
            new Object[] { "CCC", "SFS", "SSS", 'C', new ItemStack(Items.clay_ball), 'S',
                new ItemStack(Blocks.sand, 1, WILDCARD), 'F', IISCokeOvenItems.woodenFormAny() });

        GTModHandler.addSmeltingRecipe(IISCokeOvenItems.unfired(1), IISCokeOvenItems.brick(1));

        GTModHandler.addCraftingRecipe(
            ItemList.CokeOvenCasing.get(1),
            CRAFT,
            new Object[] { "BB", "BB", 'B', IISCokeOvenItems.brick(1) });

        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.CokeOvenCasing.get(1))
            .itemOutputs(IISCokeOvenItems.brick(4))
            .duration(15 * SECONDS)
            .eut(2)
            .addTo(extractorRecipes);
    }

    /**
     * Primary (always): GT knife + any {@code plankWood}. Optional TiC blank-pattern
     * path is additive only when TConstruct is loaded.
     */
    private static void woodenBrickFormCrafts() {
        // Ore-dict planks — works with vanilla / Forestry / etc. Without TiC.
        GTModHandler.addCraftingRecipe(
            IISCokeOvenItems.woodenForm(1),
            CRAFT,
            new Object[] { "k", "P", 'P', "plankWood" });

        // Explicit vanilla planks (any meta) so the form craft cannot vanish if ore-dict
        // resolution is delayed or filtered.
        GTModHandler.addCraftingRecipe(
            IISCokeOvenItems.woodenForm(1),
            CRAFT,
            new Object[] { "k", "P", 'P', new ItemStack(Blocks.planks, 1, WILDCARD) });

        if (!TinkerConstruct.isModLoaded()) return;
        ItemStack blankPattern = getModItem(TinkerConstruct.ID, "blankPattern", 1L, 0);
        if (blankPattern == null) return;
        // GTNH CoreMod alternate when TiC is present (IIS ships TiC disabled).
        GTModHandler.addCraftingRecipe(
            IISCokeOvenItems.woodenForm(1),
            CRAFT,
            new Object[] { "k", "P", 'P', blankPattern });
    }

    private static void multiblockParts() {
        GTModHandler.addCraftingRecipe(
            ItemList.CokeOvenController.get(1),
            CRAFT,
            new Object[] { "BBB", "BFB", "BBB", 'B', IISCokeOvenItems.brick(1), 'F',
                new ItemStack(Blocks.furnace) });

        GTModHandler.addCraftingRecipe(
            ItemList.CokeOvenHatch.get(1),
            CRAFT,
            new Object[] { "BHB", "BCB", "BPB", 'B', IISCokeOvenItems.brick(1), 'H',
                new ItemStack(Blocks.hopper), 'C', new ItemStack(Blocks.chest), 'P',
                OrePrefixes.pipeMedium.get(Materials.Bronze) });
    }

    /** Deprecated Railcraft coke-oven brick → 4 GT bricks (one-way migration). */
    private static void railcraftConversion() {
        if (!Mods.Railcraft.isModLoaded()) return;
        ItemStack rcBrick = getModItem(Railcraft.ID, "machine.alpha", 1L, 7);
        if (rcBrick == null) return;

        GTModHandler.addShapelessCraftingRecipe(
            IISCokeOvenItems.brick(4),
            CRAFT,
            new Object[] { rcBrick });
    }
}
