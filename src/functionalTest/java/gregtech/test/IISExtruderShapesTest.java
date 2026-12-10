package gregtech.test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;

import org.junit.jupiter.api.Test;

import gregtech.api.items.ItemShapeExtruder;
import gregtech.api.recipe.RecipeMap;
import gregtech.common.iis.IISProgression;

class IISExtruderShapesTest {

    @Test
    void availableShapesHaveManufacturingRecipes() throws Exception {
        org.junit.jupiter.api.Assertions
            .assertFalse(IISProgression.isDisabled(gregtech.api.enums.ItemList.Shape_Extruder_Small_Gear.get(1)));
        var blank = gregtech.api.enums.ItemList.Shape_Empty.get(1);
        assertTrue(
            CraftingManager.getInstance()
                .getRecipeList()
                .stream()
                .anyMatch(entry -> entry instanceof IRecipe crafting && same(crafting.getRecipeOutput(), blank)),
            "The empty steel shape plate must be craftable");
        var missing = new ArrayList<String>();
        var report = new ArrayList<String>();
        for (var shape : ItemShapeExtruder.shapes) {
            var stack = new ItemStack(shape);
            boolean disabled = IISProgression.isDisabled(stack);
            boolean recipe = CraftingManager.getInstance()
                .getRecipeList()
                .stream()
                .anyMatch(entry -> entry instanceof IRecipe crafting && same(crafting.getRecipeOutput(), stack));
            if (!recipe) recipe = RecipeMap.ALL_RECIPE_MAPS.values()
                .stream()
                .flatMap(
                    map -> map.getAllRecipes()
                        .stream())
                .anyMatch(
                    entry -> java.util.Arrays.stream(entry.mOutputs)
                        .anyMatch(output -> same(output, stack)));
            report.add(shape.getUnlocalizedName() + "\t" + (disabled ? "disabled" : "enabled") + "\t" + recipe);
            if (!disabled && !recipe) missing.add(shape.getUnlocalizedName());
        }
        Files.write(Path.of("../../scratch/iis-extruder-shapes-audit.tsv"), report);
        assertTrue(missing.isEmpty(), "Extruder shapes without a manufacturing recipe: " + missing);
    }

    @Test
    void shapesHaveEnglishAndRussianNamesAndTooltips() throws Exception {
        for (String locale : new String[] { "en_US", "ru_RU" }) {
            Map<String, String> translations = new HashMap<>();
            try (var stream = getClass().getResourceAsStream("/assets/gregtech/lang/" + locale + ".lang")) {
                assertNotNull(stream);
                for (String line : new String(stream.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                    if (line.startsWith("#")) continue;
                    String[] entry = line.strip()
                        .split("=", 2);
                    if (entry.length == 2) translations.put(entry[0], entry[1]);
                }
            }
            var missing = new ArrayList<String>();
            for (var shape : ItemShapeExtruder.shapes) {
                for (String suffix : new String[] { ".name", ".tooltip" }) {
                    String key = shape.getUnlocalizedName() + suffix;
                    if (!translations.containsKey(key) || translations.get(key)
                        .isBlank()) missing.add(key);
                }
            }
            assertTrue(missing.isEmpty(), locale + " has no translations for " + missing);
        }
    }

    private static boolean same(ItemStack output, ItemStack expected) {
        return output != null && output.isItemEqual(expected);
    }
}
