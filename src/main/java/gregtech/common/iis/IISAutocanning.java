package gregtech.common.iis;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.recipe.RecipeMetadataKey;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTRecipeBuilder;
import gregtech.api.util.GTUtility;

/** Converts cell recipes without changing upstream recipe maps or sharing mutable input stacks. */
public final class IISAutocanning {

    private static final Map<RecipeMap<?>, List<GTRecipe>> CACHE = new IdentityHashMap<>();

    private IISAutocanning() {}

    public static List<GTRecipe> recipes(RecipeMap<?> map) {
        if (map != RecipeMaps.centrifugeRecipes && map != RecipeMaps.electrolyzerRecipes
            && map != RecipeMaps.mixerRecipes) return List.of();
        return CACHE.computeIfAbsent(
            map,
            source -> source.getAllRecipes()
                .stream()
                .filter(recipe -> recipe.mEnabled && !recipe.mFakeRecipe)
                .map(IISAutocanning::convert)
                .filter(java.util.Objects::nonNull)
                .toList());
    }

    static GTRecipe convert(GTRecipe source) {
        for (int i = 0; i < source.mFluidInputs.length; i++) if (source.getFluidInputChance(i) != 10000) return null;
        for (int i = 0; i < source.mFluidOutputs.length; i++) if (source.getFluidOutputChance(i) != 10000) return null;
        List<ItemStack> inputs = new ArrayList<>();
        List<ItemStack> outputs = new ArrayList<>();
        List<FluidStack> fluidInputs = new ArrayList<>();
        List<FluidStack> fluidOutputs = new ArrayList<>();
        List<Integer> inputChances = new ArrayList<>();
        List<Integer> outputChances = new ArrayList<>();
        for (FluidStack fluid : source.mFluidInputs) fluidInputs.add(fluid.copy());
        for (FluidStack fluid : source.mFluidOutputs) fluidOutputs.add(fluid.copy());
        boolean changed = false;
        for (int i = 0; i < source.mInputs.length; i++) {
            ItemStack stack = source.mInputs[i];
            if (stack == null) continue;
            FluidStack fluid = cellFluid(stack);
            if ((fluid != null || ItemList.Cell_Empty.isStackEqual(stack, false, true)) && stack.stackSize > 0) {
                if (source.getInputChance(i) != 10000) return null;
                if (fluid != null) fluidInputs.add(fluid);
                changed = true;
            } else {
                inputs.add(stack.copy());
                inputChances.add(source.getInputChance(i));
            }
        }
        for (int i = 0; i < source.mOutputs.length; i++) {
            ItemStack stack = source.mOutputs[i];
            if (stack == null) continue;
            FluidStack fluid = cellFluid(stack);
            if (fluid != null || ItemList.Cell_Empty.isStackEqual(stack, false, true)) {
                if (source.getOutputChance(i) != 10000) return null;
                if (fluid != null) fluidOutputs.add(fluid);
                changed = true;
            } else {
                outputs.add(stack.copy());
                outputChances.add(source.getOutputChance(i));
            }
        }
        if (!changed) return null;
        GTRecipeBuilder builder = GTValues.RA.stdBuilder()
            .itemInputs(inputs.toArray(new ItemStack[0]))
            .itemOutputs(outputs.toArray(new ItemStack[0]))
            .inputChances(
                inputChances.stream()
                    .mapToInt(Integer::intValue)
                    .toArray())
            .outputChances(
                outputChances.stream()
                    .mapToInt(Integer::intValue)
                    .toArray())
            .fluidInputs(mergeFluids(fluidInputs))
            .fluidOutputs(mergeFluids(fluidOutputs))
            .duration(source.mDuration)
            .eut(source.mEUt)
            .specialValue(source.mSpecialValue)
            .special(source.mSpecialItems);
        if (source.isNBTSensitive) builder.nbtSensitive();
        for (var entry : source.getMetadataStorage()
            .getEntries()) copyMetadata(builder, entry.getKey(), entry.getValue());
        return builder.build()
            .orElse(null);
    }

    private static <T> void copyMetadata(GTRecipeBuilder builder, RecipeMetadataKey<T> key, Object value) {
        builder.metadata(key, key.cast(value));
    }

    private static FluidStack cellFluid(ItemStack stack) {
        if (stack.stackSize <= 0) return null;
        FluidStack fluid = GTUtility.getFluidForFilledItem(stack, true);
        ItemStack empty = GTUtility.getContainerItem(stack, false);
        if (fluid == null || empty == null || !ItemList.Cell_Empty.isStackEqual(empty, false, true)) return null;
        long amount = (long) fluid.amount * stack.stackSize;
        if (amount > Integer.MAX_VALUE) return null;
        FluidStack result = fluid.copy();
        result.amount = (int) amount;
        return result;
    }

    private static FluidStack[] mergeFluids(List<FluidStack> stacks) {
        List<FluidStack> merged = new ArrayList<>();
        for (FluidStack stack : stacks) {
            FluidStack existing = merged.stream()
                .filter(fluid -> fluid.isFluidEqual(stack))
                .findFirst()
                .orElse(null);
            if (existing == null) merged.add(stack.copy());
            else existing.amount = Math.addExact(existing.amount, stack.amount);
        }
        return merged.toArray(new FluidStack[0]);
    }
}
