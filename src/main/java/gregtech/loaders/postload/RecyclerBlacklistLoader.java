package gregtech.loaders.postload;

import static gregtech.GTLoggers.GT_FML_LOGGER;
import static gregtech.api.enums.Mods.Chisel;
import static gregtech.api.util.GTModHandler.addToRecyclerBlackList;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import gregtech.api.enums.ItemList;
import gregtech.api.enums.Mods;
import gregtech.api.util.GTModHandler;

public class RecyclerBlacklistLoader implements Runnable {

    @Override
    public void run() {
        GT_FML_LOGGER.debug("GTMod: Adding Stuff to the Recycler Blacklist.");
        addToRecyclerBlackList(new ItemStack(Items.arrow, 1, 0));
        addToRecyclerBlackList(new ItemStack(Items.bone, 1, 0));
        addToRecyclerBlackList(ItemList.Dye_Bonemeal.get(1L));

        addToRecyclerBlackList(new ItemStack(Items.rotten_flesh, 1, 0));

        addToRecyclerBlackList(new ItemStack(Items.string, 1, 0));

        addToRecyclerBlackList(new ItemStack(Items.egg, 1, 0));
        ItemStack tStack = new ItemStack(Blocks.cobblestone, 1, 0);
        while (tStack != null) {
            addToRecyclerBlackList(tStack);
            tStack = GTModHandler
                .getRecipeOutput(tStack, tStack, tStack, tStack, tStack, tStack, tStack, tStack, tStack);
        }
        addToRecyclerBlackList(new ItemStack(Blocks.gravel, 1, 32767));
        addToRecyclerBlackList(new ItemStack(Items.flint, 1, 32767));
        addToRecyclerBlackList(new ItemStack(Blocks.cobblestone_wall, 1, 32767));
        addToRecyclerBlackList(new ItemStack(Blocks.sandstone_stairs, 1, 32767));
        addToRecyclerBlackList(new ItemStack(Blocks.stone_stairs, 1, 32767));
        addToRecyclerBlackList(new ItemStack(Blocks.stone_brick_stairs, 1, 32767));
        addToRecyclerBlackList(GTModHandler.getSmeltingOutput(new ItemStack(Blocks.stone, 1, 0), false, null));
        addToRecyclerBlackList(
            GTModHandler
                .getRecipeOutput(new ItemStack(Blocks.glass, 1, 0), null, null, new ItemStack(Blocks.glass, 1, 0)));
        addToRecyclerBlackList(
            GTModHandler
                .getRecipeOutput(new ItemStack(Blocks.stone, 1, 0), null, null, new ItemStack(Blocks.stone, 1, 0)));
        addToRecyclerBlackList(
            GTModHandler.getRecipeOutput(
                new ItemStack(Blocks.cobblestone, 1, 0),
                null,
                null,
                new ItemStack(Blocks.cobblestone, 1, 0)));
        addToRecyclerBlackList(
            GTModHandler.getRecipeOutput(
                new ItemStack(Blocks.stone, 1, 0),
                null,
                new ItemStack(Blocks.stone, 1, 0),
                null,
                new ItemStack(Blocks.stone, 1, 0)));
        addToRecyclerBlackList(
            GTModHandler.getRecipeOutput(
                new ItemStack(Blocks.stone, 1, 0),
                new ItemStack(Blocks.glass, 1, 0),
                new ItemStack(Blocks.stone, 1, 0)));
        addToRecyclerBlackList(
            GTModHandler.getRecipeOutput(
                new ItemStack(Blocks.cobblestone, 1, 0),
                new ItemStack(Blocks.glass, 1, 0),
                new ItemStack(Blocks.cobblestone, 1, 0)));
        addToRecyclerBlackList(
            GTModHandler.getRecipeOutput(
                new ItemStack(Blocks.sandstone, 1, 0),
                new ItemStack(Blocks.glass, 1, 0),
                new ItemStack(Blocks.sandstone, 1, 0)));
        addToRecyclerBlackList(
            GTModHandler.getRecipeOutput(
                new ItemStack(Blocks.sand, 1, 0),
                new ItemStack(Blocks.glass, 1, 0),
                new ItemStack(Blocks.sand, 1, 0)));
        addToRecyclerBlackList(
            GTModHandler.getRecipeOutput(
                new ItemStack(Blocks.sandstone, 1, 0),
                new ItemStack(Blocks.sandstone, 1, 0),
                new ItemStack(Blocks.sandstone, 1, 0),
                new ItemStack(Blocks.sandstone, 1, 0),
                new ItemStack(Blocks.sandstone, 1, 0),
                new ItemStack(Blocks.sandstone, 1, 0)));
        addToRecyclerBlackList(GTModHandler.getRecipeOutput(new ItemStack(Blocks.glass, 1, 0)));
        addToRecyclerBlackList(
            GTModHandler.getRecipeOutput(new ItemStack(Blocks.glass, 1, 0), new ItemStack(Blocks.glass, 1, 0)));
        if (Chisel.isModLoaded()) {
            for (int i = 1; i <= 15; i++) {
                addToRecyclerBlackList(GTModHandler.getModItem(Chisel.ID, "cobblestone", 1, i));
            }
            for (int i = 0; i <= 15; i++) {
                addToRecyclerBlackList(GTModHandler.getModItem(Chisel.ID, "stonebricksmooth", 1, i));
            }
        }
        // Soft AE2FC dependency: avoid hard class refs so missing ae2fc cannot NCDFE this loader.
        if (Mods.AE2FluidCraft.isModLoaded()) {
            addAe2FcBlacklist("com.glodblock.github.loader.ItemAndBlockHolder", "DROP");
            addAe2FcBlacklist("com.glodblock.github.loader.ItemAndBlockHolder", "PACKET");
        }
    }

    private static void addAe2FcBlacklist(String holderClass, String fieldName) {
        try {
            Class<?> holder = Class.forName(holderClass);
            Object item = holder.getField(fieldName)
                .get(null);
            if (item instanceof Item) {
                addToRecyclerBlackList(new ItemStack((Item) item));
            }
        } catch (Throwable t) {
            GT_FML_LOGGER
                .info("Skipping AE2FC recycler blacklist entry {}.{} ({})", holderClass, fieldName, t.toString());
        }
    }
}
