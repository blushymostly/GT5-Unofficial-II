package gregtech.common.iis;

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
 * Progression uses GT controller / casings / hatch. Railcraft coke-oven bricks
 * ({@code machine.alpha:7}) are cleared as a build path and only convert into GT bricks.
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

    /** Unfired clay+sand bricks → smelted GT coke oven bricks. Stick stands in for CoreMod wooden form. */
    private static void bricks() {
        GTModHandler.addCraftingRecipe(
            IISCokeOvenItems.unfired(3),
            CRAFT,
            new Object[] { "CCC", "SFS", "SSS", 'C', new ItemStack(Items.clay_ball), 'S',
                new ItemStack(Blocks.sand), 'F', new ItemStack(Items.stick) });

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
        ItemStack rcBrick = getModItem(Mods.Railcraft.ID, "machine.alpha", 1L, 7);
        if (rcBrick == null) return;

        GTModHandler.addShapelessCraftingRecipe(
            IISCokeOvenItems.brick(4),
            CRAFT,
            new Object[] { rcBrick });
    }
}
