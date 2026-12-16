package gregtech.common.iis;

import static gregtech.api.enums.Mods.Railcraft;
import static gregtech.api.enums.Mods.TinkerConstruct;
import static gregtech.api.recipe.RecipeMaps.extractorRecipes;
import static gregtech.api.util.GTModHandler.getModItem;
import static gregtech.api.util.GTRecipeBuilder.SECONDS;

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
 * wooden brick form → unfired coke oven bricks → furnace → fired bricks. Railcraft
 * {@code machine.alpha:7} table crafts are cleared elsewhere; leftovers convert to GT bricks.
 */
final class IISCokeOvenRecipes {

    private static final long CRAFT = GTModHandler.RecipeBits.NOT_REMOVABLE | GTModHandler.RecipeBits.BUFFERED
        | GTModHandler.RecipeBits.DO_NOT_CHECK_FOR_COLLISIONS;

    private IISCokeOvenRecipes() {}

    static void register() {
        bricks();
        multiblockParts();
        railcraftConversion();
    }

    /**
     * GTNH CoreMod pattern: knife + wood → Wooden Brick Form; clay+sand+form → unfired ×3;
     * smelt unfired → fired; 2×2 fired → casing.
     */
    private static void bricks() {
        // Knife + plank (IIS has no TiC blank pattern by default; TiC path added when present).
        GTModHandler.addCraftingRecipe(
            IISCokeOvenItems.woodenForm(1),
            CRAFT,
            new Object[] { "k", "P", 'P', OrePrefixes.plank.get(Materials.Wood) });

        if (TinkerConstruct.isModLoaded()) {
            ItemStack blankPattern = getModItem(TinkerConstruct.ID, "blankPattern", 1L, 0);
            if (blankPattern != null) {
                // GTNH CoreMod path when TiC is present.
                GTModHandler.addCraftingRecipe(
                    IISCokeOvenItems.woodenForm(1),
                    CRAFT,
                    new Object[] { "k", "P", 'P', blankPattern });
            }
        }

        GTModHandler.addCraftingRecipe(
            IISCokeOvenItems.unfired(3),
            CRAFT,
            new Object[] { "CCC", "SFS", "SSS", 'C', new ItemStack(Items.clay_ball), 'S',
                new ItemStack(Blocks.sand), 'F', IISCokeOvenItems.woodenFormAny() });

        GTModHandler.addSmeltingRecipe(IISCokeOvenItems.unfired(1), IISCokeOvenItems.brick(1));

        // 4 bricks → casing block used by the multiblock shell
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
