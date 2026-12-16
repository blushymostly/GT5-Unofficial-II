package gregtech.common.iis;

import static gregtech.api.enums.Mods.Railcraft;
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
 * IIS GregTech Coke Oven brick crafts (dreamcraft item ids for Faithful; no CoreMod/TiC).
 * <p>
 * Historical Ideal Industrial brick path (hammer + sand + iron rods + clay/coal/charcoal dust)
 * is restored onto {@code dreamcraft:CokeOvenBrick}. A wooden-form mold path uses the same
 * IIS dust materials (clay dust + sand → unfired → furnace), not bare GTNH clay-ball crafts.
 * Wet sandy brick → furnace remains in {@code scripts/RailCraft.zs}.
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
        woodenBrickForm();
        moldUnfiredBricks();
        historicalHammerBricks();
        casingAndExtract();
        multiblockParts();
        railcraftConversion();
    }

    /** Knife + plankWood / vanilla planks — no Tinkers Construct. */
    private static void woodenBrickForm() {
        GTModHandler.addCraftingRecipe(
            IISCokeOvenItems.woodenForm(1),
            CRAFT,
            new Object[] { "k", "P", 'P', "plankWood" });
        GTModHandler.addCraftingRecipe(
            IISCokeOvenItems.woodenForm(1),
            CRAFT,
            new Object[] { "k", "P", 'P', new ItemStack(Blocks.planks, 1, WILDCARD) });
    }

    /**
     * IIS mold: clay dust + sand + wooden form → unfired ×3 (form returned damaged), then
     * furnace → fired. Uses dustClay like the historical hammer binder, not GTNH clay balls.
     */
    private static void moldUnfiredBricks() {
        GTModHandler.addCraftingRecipe(
            IISCokeOvenItems.unfired(3),
            CRAFT,
            new Object[] { "CCC", "SFS", "SSS", 'C', OrePrefixes.dust.get(Materials.Clay), 'S',
                new ItemStack(Blocks.sand, 1, WILDCARD), 'F', IISCokeOvenItems.woodenFormAny() });

        GTModHandler.addSmeltingRecipe(IISCokeOvenItems.unfired(1), IISCokeOvenItems.brick(1));
    }

    /**
     * Historical IIS table crafts (formerly Railcraft alpha:7 hammer paths), retargeted to
     * {@code dreamcraft:CokeOvenBrick}: clay→1, coal→2, charcoal→4.
     */
    private static void historicalHammerBricks() {
        ItemStack sand = new ItemStack(Blocks.sand, 1, 0);
        Object ironRod = OrePrefixes.stick.get(Materials.Iron);

        GTModHandler.addCraftingRecipe(
            IISCokeOvenItems.brick(1),
            CRAFT,
            new Object[] { "SSS", "IhI", "SDS", 'S', sand, 'I', ironRod, 'D',
                OrePrefixes.dust.get(Materials.Clay) });
        GTModHandler.addCraftingRecipe(
            IISCokeOvenItems.brick(2),
            CRAFT,
            new Object[] { "SSS", "IhI", "SDS", 'S', sand, 'I', ironRod, 'D',
                OrePrefixes.dust.get(Materials.Coal) });
        GTModHandler.addCraftingRecipe(
            IISCokeOvenItems.brick(4),
            CRAFT,
            new Object[] { "SSS", "IhI", "SDS", 'S', sand, 'I', ironRod, 'D',
                OrePrefixes.dust.get(Materials.Charcoal) });
    }

    private static void casingAndExtract() {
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
