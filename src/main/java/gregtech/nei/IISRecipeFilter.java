package gregtech.nei;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

import codechicken.nei.PositionedStack;
import codechicken.nei.api.IRecipeFilter;
import codechicken.nei.recipe.FurnaceRecipeHandler;
import codechicken.nei.recipe.IRecipeHandler;
import codechicken.nei.recipe.ShapedRecipeHandler;
import codechicken.nei.recipe.ShapelessRecipeHandler;
import cpw.mods.fml.common.registry.GameRegistry;
import gregtech.api.enums.Mods;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTRecipe.GTRecipe_WithAlt;
import gregtech.api.util.GTUtility;

/** Only filters NEI pages. Never remove recipes from crafting, smelting or machine registries. */
final class IISRecipeFilter implements IRecipeFilter {

    private record Stack(Item item, int damage, int count, NBTTagCompound tag) {

        static Stack of(ItemStack stack) {
            return stack == null || stack.getItem() == null ? null
                : new Stack(stack.getItem(), stack.getItemDamage(), stack.stackSize, stack.getTagCompound());
        }
    }

    private record Key(Object... values) {

        @Override
        public int hashCode() {
            return Arrays.deepHashCode(values);
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Key key && Arrays.deepEquals(values, key.values);
        }
    }

    private static Object stacks(Object value) {
        if (value instanceof ItemStack item) return Stack.of(item);
        if (value instanceof FluidStack fluid) {
            return new Key(fluid.getFluid(), GTUtility.getFluidAmount(fluid), fluid.tag);
        }
        if (value instanceof Object[] array) {
            return Arrays.stream(array).map(IISRecipeFilter::stacks).toArray();
        }
        return value;
    }

    // One set per sorted category cache. Preserve slot order, non-consumed tools and machine-specific requirements.
    static Predicate<GTRecipe> distinctMachines() {
        Set<Key> seen = new HashSet<>();
        return r -> {
            GTRecipe_WithAlt alt = r instanceof GTRecipe_WithAlt a ? a : null;
            return seen.add(new Key(
                r.getClass(), stacks(r.mInputs), stacks(r.mOutputs), stacks(r.mFluidInputs), stacks(r.mFluidOutputs),
                stacks(r.mSpecialItems), stacks(r.mAltFluidInputs), alt == null ? null : stacks(alt.mOreDictAlt),
                alt == null ? null : alt.mOreDictIds, r.mDuration, r.mEUt, r.mSpecialValue, r.mInputChances,
                r.mOutputChances, r.mFluidInputChances, r.mFluidOutputChances, r.mFakeRecipe, r.mEnabled,
                r.mNeedsEmptyOutput, r.isNBTSensitive, r.getNeiDesc(), r.getMetadataStorage().getEntries()));
        };
    }

    private static Set<Stack> choices(PositionedStack slot) {
        Set<Stack> choices = new HashSet<>();
        for (ItemStack item : slot.items) choices.add(Stack.of(item));
        return choices;
    }

    // NEI asks for a fresh filter per query. Index the whole result once so repeated and out-of-order lookups agree.
    private IRecipeHandler indexed;
    private final BitSet hidden = new BitSet();

    @Override
    public boolean matches(IRecipeHandler handler, int index) {
        Class<?> type = handler.getClass();
        if (type != ShapedRecipeHandler.class && type != ShapelessRecipeHandler.class
            && type != FurnaceRecipeHandler.class) return true;
        if (indexed != handler) {
            hidden.clear();
            if (type == FurnaceRecipeHandler.class) groupStone(handler);
            Set<Key> seen = new HashSet<>();
            for (int i = 0; i < handler.numRecipes(); i++) {
                if (hidden.get(i)) continue;
                PositionedStack output = handler.getResultStack(i);
                if (output == null) continue;
                Map<Key, Integer> ingredients = new HashMap<>();
                for (PositionedStack slot : handler.getIngredientStacks(i)) {
                    Key key = type == ShapelessRecipeHandler.class ? new Key(choices(slot))
                        : new Key(slot.relx, slot.rely, choices(slot));
                    ingredients.merge(key, 1, Integer::sum);
                }
                if (!seen.add(new Key(choices(output), ingredients))) hidden.set(i);
            }
            indexed = handler;
        }
        return !hidden.get(index);
    }

    // Merge only actual matching furnace rows in this query. A usage lookup for a specific rock stays specific.
    private void groupStone(IRecipeHandler handler) {
        Item smooth = GameRegistry.findItem(Mods.EtFuturumRequiem.ID, "smooth_stone");
        if (smooth == null) return;
        List<ItemStack> tag = OreDictionary.getOres("iisSmoothStoneInput", false);
        if (tag.isEmpty()) return;
        Set<Stack> allowed = new HashSet<>();
        for (ItemStack stone : tag) allowed.add(Stack.of(stone));
        Set<Stack> present = new HashSet<>();
        PositionedStack first = null;
        Stack target = new Stack(smooth, 0, 1, null);
        for (int i = 0; i < handler.numRecipes(); i++) {
            PositionedStack result = handler.getResultStack(i);
            if (result.items.length != 1 || !target.equals(Stack.of(result.items[0]))) continue;
            PositionedStack input = handler.getIngredientStacks(i).get(0);
            Set<Stack> options = choices(input);
            if (options.isEmpty() || !allowed.containsAll(options)) continue;
            present.addAll(options);
            if (first == null) first = input;
            else hidden.set(i);
        }
        if (first != null && present.size() > 1) {
            // Forge 1.7 wraps a backing list and only delegates iteration, not ArrayList.stream().
            List<ItemStack> variants = new ArrayList<>();
            for (ItemStack stone : tag) {
                if (present.remove(Stack.of(stone))) variants.add(stone.copy());
            }
            first.items = variants.toArray(new ItemStack[0]);
            first.setPermutationToRender(0);
        }
    }
}
