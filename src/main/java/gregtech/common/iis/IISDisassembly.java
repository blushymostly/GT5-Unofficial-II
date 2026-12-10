package gregtech.common.iis;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.items.MetaGeneratedTool;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTUtility;

/** Conservative shared-component recovery prevents choosing the richest of alternative recipes. */
public final class IISDisassembly {

    private static final Map<GTUtility.ItemId, Recovery> RECOVERIES = new LinkedHashMap<>();

    private IISDisassembly() {}

    public static int recoveryChance(int tier) {
        return Math.min(100, 50 + tier * 10);
    }

    public static int eggChance(int tier) {
        return tier + 1;
    }

    public static void recordCrafting(ItemStack output, ItemStack[] components) {
        record(output, components, 16);
    }

    private static void record(ItemStack output, ItemStack[] components, int eut) {
        if (output == null || output.stackSize <= 0 || output.getItem() instanceof MetaGeneratedTool) return;
        Map<GTUtility.ItemId, ItemStack> amounts = new LinkedHashMap<>();
        for (ItemStack component : components) {
            if (component == null || component.stackSize <= 0 || component.getItem() instanceof MetaGeneratedTool)
                continue;
            GTUtility.ItemId id = GTUtility.ItemId.create(component);
            ItemStack existing = amounts.get(id);
            if (existing == null) amounts.put(id, component.copy());
            else existing.stackSize += component.stackSize;
        }
        // Recover only whole components per item, accounting for multi-output crafts.
        amounts.values()
            .forEach(stack -> stack.stackSize /= output.stackSize);
        amounts.values()
            .removeIf(stack -> stack.stackSize <= 0);
        GTUtility.ItemId outputId = GTUtility.ItemId.create(output);
        amounts.remove(outputId);
        Recovery existing = RECOVERIES.get(outputId);
        if (existing == null) RECOVERIES.put(outputId, new Recovery(GTUtility.copyAmount(1, output), amounts, eut));
        else {
            existing.parts.entrySet()
                .removeIf(entry -> !amounts.containsKey(entry.getKey()));
            existing.parts
                .forEach((id, stack) -> stack.stackSize = Math.min(stack.stackSize, amounts.get(id).stackSize));
            existing.eut = Math.max(existing.eut, eut);
        }
    }

    public static void registerRecipes() {
        for (GTRecipe recipe : RecipeMaps.assemblerRecipes.getAllRecipes()) {
            if (!recipe.mEnabled || recipe.mFakeRecipe
                || recipe.mOutputs.length != 1
                || recipe.getOutputChance(0) != 10000) continue;
            // Randomly consumed components cannot safely be recovered as deterministic ingredients.
            boolean deterministic = true;
            for (int i = 0; i < recipe.mInputs.length; i++)
                if (recipe.getInputChance(i) != 10000) deterministic = false;
            if (deterministic) record(recipe.mOutputs[0], recipe.mInputs, recipe.mEUt);
        }
        for (Recovery recovery : RECOVERIES.values()) {
            List<ItemStack> parts = new ArrayList<>();
            for (ItemStack part : recovery.parts.values()) {
                int remaining = part.stackSize;
                while (remaining > 0) {
                    int count = Math.min(part.getMaxStackSize(), remaining);
                    parts.add(GTUtility.copyAmount(count, part));
                    remaining -= count;
                }
            }
            if (parts.isEmpty() || parts.size() > 9) continue;
            GTValues.RA.stdBuilder()
                .itemInputs(recovery.output.copy())
                .itemOutputs(parts.toArray(new ItemStack[0]))
                .duration(80)
                .eut(Math.max(16, recovery.eut))
                .addTo(IISRecipeMaps.DISASSEMBLER);
        }
        RECOVERIES.clear();
        GTValues.RA.stdBuilder()
            .itemInputs(new ItemStack(Items.egg))
            .itemOutputs(ItemList.Circuit_Chip_Stemcell.get(1))
            .outputChances(eggChance(1) * 100)
            .duration(2400)
            .eut(16)
            .addTo(IISRecipeMaps.DISASSEMBLER);
    }

    private static final class Recovery {

        final ItemStack output;
        final Map<GTUtility.ItemId, ItemStack> parts;
        int eut;

        Recovery(ItemStack output, Map<GTUtility.ItemId, ItemStack> parts, int eut) {
            this.output = output;
            this.parts = parts;
            this.eut = eut;
        }
    }
}
