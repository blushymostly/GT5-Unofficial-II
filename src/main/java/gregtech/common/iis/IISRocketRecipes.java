package gregtech.common.iis;

import java.util.HashMap;
import java.util.function.Consumer;
import java.util.function.IntFunction;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.recipe.INasaWorkbenchRecipe;
import micdoodle8.mods.galacticraft.core.items.GCItems;
import micdoodle8.mods.galacticraft.core.recipe.NasaWorkbenchRecipe;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;

/** Restore the LEGACY NASA bench layouts when the pack has no external recipe provider. */
public final class IISRocketRecipes {

    private IISRocketRecipes() {}

    public static void register() {
        var nose = new ItemStack(GCItems.partNoseCone);
        var fin = new ItemStack(GCItems.partFins);
        var engine = new ItemStack(GCItems.rocketEngine);
        var booster = new ItemStack(GCItems.rocketEngine, 1, 1);
        if (GalacticraftRegistry.getRocketT1Recipes().isEmpty()) {
            rocket(
                GalacticraftRegistry::addT1RocketRecipe,
                chests -> new ItemStack(GCItems.rocketTier1, 1, chests),
                nose,
                new ItemStack(GCItems.heavyPlatingTier1),
                8,
                fin,
                engine,
                null);
        }
        if (GalacticraftRegistry.getRocketT2Recipes().isEmpty()) {
            rocket(
                GalacticraftRegistry::addT2RocketRecipe,
                chests -> new ItemStack(MarsItems.spaceship, 1, chests),
                nose,
                new ItemStack(MarsItems.marsItemBasic, 1, 3),
                10,
                fin,
                engine,
                booster);
        }
        if (GalacticraftRegistry.getRocketT3Recipes().isEmpty()) {
            rocket(
                GalacticraftRegistry::addT3RocketRecipe,
                chests -> new ItemStack(AsteroidsItems.tier3Rocket, 1, chests),
                new ItemStack(AsteroidsItems.heavyNoseCone),
                new ItemStack(AsteroidsItems.basicItem),
                10,
                new ItemStack(AsteroidsItems.basicItem, 1, 2),
                new ItemStack(AsteroidsItems.basicItem, 1, 1),
                booster);
        }
    }

    private static void rocket(Consumer<INasaWorkbenchRecipe> registry, IntFunction<ItemStack> output,
        ItemStack nose, ItemStack plate, int plates, ItemStack fin, ItemStack engine, ItemStack booster) {
        // Slots start at 1. Null entries must be present for empty cargo slots to participate in matching.
        for (int mask = 0; mask < 8; mask++) {
            var slots = new HashMap<Integer, ItemStack>();
            int slot = 1;
            slots.put(slot++, nose.copy());
            for (int i = 0; i < plates; i++) slots.put(slot++, plate.copy());
            for (int side = 0; side < 2; side++) {
                if (booster != null) slots.put(slot++, booster.copy());
                slots.put(slot++, fin.copy());
                slots.put(slot++, fin.copy());
                if (side == 0) slots.put(slot++, engine.copy());
            }
            for (int i = 0; i < 3; i++) {
                slots.put(slot + i, (mask & (1 << i)) == 0 ? null : new ItemStack(Blocks.chest));
            }
            registry.accept(new NasaWorkbenchRecipe(output.apply(Integer.bitCount(mask)), slots));
        }
    }
}
