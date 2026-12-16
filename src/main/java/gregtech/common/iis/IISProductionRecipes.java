package gregtech.common.iis;

import static gregtech.api.recipe.RecipeMaps.blastFurnaceRecipes;
import static gregtech.api.recipe.RecipeMaps.vacuumFreezerRecipes;
import static gregtech.api.util.GTOreDictUnificator.get;
import static gregtech.api.util.GTRecipeConstants.COIL_HEAT;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.TierEU;
import gregtech.api.util.GTRecipeBuilder;

final class IISProductionRecipes {

    private IISProductionRecipes() {}

    static void register() {
        registerAluminium();
        registerTitanium();
    }

    private static void registerTitanium() {
        ilmenite(OrePrefixes.dust, OrePrefixes.dust, 4, 800);
        ilmenite(OrePrefixes.dustSmall, OrePrefixes.dustSmall, 1, 200);
        ilmenite(OrePrefixes.gem, OrePrefixes.dust, 4, 800);

        var titanium = Materials.Titanium;
        var hotIngot = get(OrePrefixes.ingotHot, titanium, 1);
        int heat = titanium.mBlastFurnaceTemp;
        long duration = Math.max(titanium.getMass() / 40L, 1L) * heat;
        for (var prefix : new OrePrefixes[] { OrePrefixes.dust, OrePrefixes.dustSmall, OrePrefixes.dustTiny }) {
            int amount = (int) (GTValues.M / prefix.getMaterialAmount());
            blast(duration, 120, heat)
                .itemInputs(get(prefix, titanium, amount))
                .itemOutputs(hotIngot)
                .addTo(blastFurnaceRecipes);
        }

        blast(800, 480, heat + 200)
            .itemInputs(Materials.Magnesium.getDust(2))
            .fluidInputs(Materials.Titaniumtetrachloride.getFluid(1_000))
            .itemOutputs(hotIngot, Materials.Magnesiumchloride.getDust(2))
            .addTo(blastFurnaceRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(hotIngot)
            .itemOutputs(get(OrePrefixes.ingot, titanium, 1))
            .duration(titanium.getMass() * 3)
            .eut(TierEU.RECIPE_MV)
            .addTo(vacuumFreezerRecipes);
    }

    private static void ilmenite(OrePrefixes ore, OrePrefixes carbon, int amount, int duration) {
        var input = get(ore, Materials.Ilmenite, 1);
        if (input == null) return;
        blast(duration, 500, 1_700)
            .itemInputs(input, get(carbon, Materials.Carbon, 1))
            .itemOutputs(
                get(OrePrefixes.nugget, Materials.WroughtIron, amount),
                get(OrePrefixes.dustTiny, Materials.Rutile, amount))
            .addTo(blastFurnaceRecipes);
    }

    private static void registerAluminium() {
        var aluminium = Materials.Aluminium;
        int heat = aluminium.mBlastFurnaceTemp;
        long duration = Math.max(aluminium.getMass() / 40L, 1L) * heat;
        for (var prefix : new OrePrefixes[] { OrePrefixes.dust, OrePrefixes.dustSmall, OrePrefixes.dustTiny }) {
            int amount = (int) (GTValues.M / prefix.getMaterialAmount());
            blast(duration, 120, heat)
                .itemInputs(get(prefix, aluminium, amount))
                .itemOutputs(get(OrePrefixes.ingot, aluminium, 1))
                .addTo(blastFurnaceRecipes);
        }

        for (var gemstone : new Materials[] { Materials.Ruby, Materials.GreenSapphire, Materials.Sapphire }) {
            for (var prefix : new OrePrefixes[] { OrePrefixes.dust, OrePrefixes.gem }) {
                var recipe = blast(prefix == OrePrefixes.dust ? 400 : 320, 100, 1_200)
                    .itemInputs(get(prefix, gemstone, 1));
                var nuggets = get(OrePrefixes.nugget, aluminium, 3);
                if (gemstone == Materials.Sapphire) recipe.itemOutputs(nuggets);
                else recipe.itemOutputs(nuggets, get(OrePrefixes.dustTiny, Materials.AshDark, 1));
                recipe.addTo(blastFurnaceRecipes);
            }
        }
    }

    private static GTRecipeBuilder blast(long duration, int eut, int heat) {
        return GTValues.RA.stdBuilder()
            .duration(duration)
            .eut(eut)
            .metadata(COIL_HEAT, heat);
    }
}
