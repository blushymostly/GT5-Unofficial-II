package gregtech.common.iis;

import static gregtech.api.enums.Mods.Railcraft;
import static gregtech.api.recipe.RecipeMaps.extractorRecipes;
import static gregtech.api.util.GTModHandler.getModItem;
import static gregtech.api.util.GTRecipeBuilder.SECONDS;
import static gregtech.api.util.GTRecipeBuilder.WILDCARD;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import cpw.mods.fml.common.registry.GameRegistry;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Mods;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTOreDictUnificator;

/**
 * IIS GregTech Coke Oven brick crafts. Items are {@code gregtech:CokeOvenBrick} etc. (MT-safe);
 * textures remain dreamcraft for Faithful. Historical hammer paths + clay-dust mold (no TiC).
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
     * Clay dust (IIS) or clay balls + sand + wooden form → unfired ×3; furnace → fired.
     * Furnace registered via both GT helper and {@link GameRegistry#addSmelting} so NEI/MT see it.
     */
    private static void moldUnfiredBricks() {
        ItemStack form = IISCokeOvenItems.woodenFormAny();
        ItemStack sand = new ItemStack(Blocks.sand, 1, OreDictionary.WILDCARD_VALUE);

        // Primary IIS: dustClay (same binder family as hammer crafts).
        GTModHandler.addCraftingRecipe(
            IISCokeOvenItems.unfired(3),
            CRAFT,
            new Object[] { "CCC", "SFS", "SSS", 'C', "dustClay", 'S', sand, 'F', form });

        // Fallback: vanilla clay balls if dustClay is filtered at craft time.
        GTModHandler.addCraftingRecipe(
            IISCokeOvenItems.unfired(3),
            CRAFT,
            new Object[] { "CCC", "SFS", "SSS", 'C', new ItemStack(Items.clay_ball), 'S', sand, 'F', form });

        // Explicit ItemData path when ore-dict resolve is delayed.
        ItemStack clayDust = GTOreDictUnificator.get(OrePrefixes.dust, Materials.Clay, 1L);
        if (clayDust != null) {
            GTModHandler.addCraftingRecipe(
                IISCokeOvenItems.unfired(3),
                CRAFT,
                new Object[] { "CCC", "SFS", "SSS", 'C', clayDust, 'S', new ItemStack(Blocks.sand), 'F',
                    IISCokeOvenItems.woodenForm(1) });
        }

        ItemStack unfired = IISCokeOvenItems.unfired(1);
        ItemStack fired = IISCokeOvenItems.brick(1);
        GTModHandler.addSmeltingRecipe(unfired, fired);
        // Belt-and-suspenders for NEI furnace handler / other mods wiping GT furnace map.
        GameRegistry.addSmelting(unfired, fired.copy(), 0.1F);
    }

    /**
     * Historical IIS table crafts: clay→1, coal→2, charcoal→4 fired bricks.
     */
    private static void historicalHammerBricks() {
        ItemStack sand = new ItemStack(Blocks.sand, 1, 0);
        Object ironRod = OrePrefixes.stick.get(Materials.Iron);

        GTModHandler.addCraftingRecipe(
            IISCokeOvenItems.brick(1),
            CRAFT,
            new Object[] { "SSS", "IhI", "SDS", 'S', sand, 'I', ironRod, 'D', "dustClay" });
        GTModHandler.addCraftingRecipe(
            IISCokeOvenItems.brick(2),
            CRAFT,
            new Object[] { "SSS", "IhI", "SDS", 'S', sand, 'I', ironRod, 'D', "dustCoal" });
        GTModHandler.addCraftingRecipe(
            IISCokeOvenItems.brick(4),
            CRAFT,
            new Object[] { "SSS", "IhI", "SDS", 'S', sand, 'I', ironRod, 'D', "dustCharcoal" });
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
