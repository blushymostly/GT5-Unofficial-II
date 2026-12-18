package gregtech.nei;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.function.Predicate;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.Test;

import gregtech.api.recipe.metadata.EmptyRecipeMetadataStorage;
import gregtech.api.util.GTRecipe;

class IISRecipeFilterTest {

    private final Item item = mock(Item.class);

    private ItemStack stack(int count, int damage) {
        ItemStack stack = mock(ItemStack.class);
        when(stack.getItem()).thenReturn(item);
        when(stack.getItemDamage()).thenReturn(damage);
        stack.stackSize = count;
        return stack;
    }

    private GTRecipe recipe() {
        GTRecipe recipe = mock(GTRecipe.class);
        when(recipe.getMetadataStorage()).thenReturn(EmptyRecipeMetadataStorage.INSTANCE);
        recipe.mInputs = new ItemStack[] { stack(1, 0) };
        recipe.mOutputs = new ItemStack[] { stack(2, 1) };
        recipe.mDuration = 40;
        recipe.mEUt = 8;
        recipe.mOutputChances = new int[] { 5000 };
        return recipe;
    }

    @Test
    void identicalCopiesAreHiddenOnlyWithinTheSameCache() {
        Predicate<GTRecipe> pages = IISRecipeFilter.distinctMachines();
        assertTrue(pages.test(recipe()));
        assertFalse(pages.test(recipe()));
        assertTrue(IISRecipeFilter.distinctMachines().test(recipe()));
    }

    @Test
    void distinctMachineRequirementsAndProductsRemainVisible() {
        Predicate<GTRecipe> pages = IISRecipeFilter.distinctMachines();
        assertTrue(pages.test(recipe()));
        GTRecipe variant = recipe();
        variant.mDuration++;
        assertTrue(pages.test(variant));
        variant = recipe();
        variant.mEUt++;
        assertTrue(pages.test(variant));
        variant = recipe();
        variant.mOutputChances[0]++;
        assertTrue(pages.test(variant));
        variant = recipe();
        variant.mInputs[0].stackSize = 0;
        assertTrue(pages.test(variant));
        variant = recipe();
        variant.mOutputs[0].stackSize++;
        assertTrue(pages.test(variant));
        variant = recipe();
        when(variant.mOutputs[0].getTagCompound()).thenReturn(new NBTTagCompound());
        assertTrue(pages.test(variant));
    }
}
