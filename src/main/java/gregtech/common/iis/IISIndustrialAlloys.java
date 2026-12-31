package gregtech.common.iis;

import java.util.List;

import bartworks.system.material.Werkstoff;
import bartworks.system.material.WerkstoffLoader;
import goodgenerator.items.GGMaterial;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.TierEU;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTUtility;
import gtPlusPlus.core.material.Material;
import gtPlusPlus.core.material.MaterialsAlloy;
import gtPlusPlus.core.material.MaterialsElements;

final class IISIndustrialAlloys {

    private IISIndustrialAlloys() {}

    static final List<Material> ALLOYS = List.of(
        MaterialsAlloy.STABALLOY, MaterialsAlloy.TANTALLOY_60, MaterialsAlloy.TANTALLOY_61,
        MaterialsAlloy.TUMBAGA, MaterialsAlloy.POTIN, MaterialsAlloy.INCONEL_625,
        MaterialsAlloy.INCONEL_690, MaterialsAlloy.INCONEL_792, MaterialsAlloy.ZERON_100,
        MaterialsAlloy.MARAGING250, MaterialsAlloy.MARAGING300, MaterialsAlloy.MARAGING350,
        MaterialsAlloy.AQUATIC_STEEL, MaterialsAlloy.TALONITE, MaterialsAlloy.HASTELLOY_W,
        MaterialsAlloy.HASTELLOY_X, MaterialsAlloy.HASTELLOY_N, MaterialsAlloy.HASTELLOY_C276,
        MaterialsAlloy.INCOLOY_DS, MaterialsAlloy.INCOLOY_MA956, MaterialsAlloy.TANTALUM_CARBIDE,
        MaterialsAlloy.ZIRCONIUM_CARBIDE, MaterialsAlloy.NIOBIUM_CARBIDE, MaterialsAlloy.LEAGRISIUM,
        MaterialsAlloy.EGLIN_STEEL_BASE, MaterialsAlloy.EGLIN_STEEL, MaterialsAlloy.TRINIUM_NAQUADAH,
        MaterialsAlloy.TRINIUM_NAQUADAH_CARBON, MaterialsAlloy.PIKYONIUM, MaterialsAlloy.BABBIT_ALLOY,
        MaterialsAlloy.STELLITE, MaterialsAlloy.NITINOL_60, MaterialsAlloy.TUNGSTEN_TITANIUM_CARBIDE,
        MaterialsElements.STANDALONE.BLACK_METAL);

    static final List<Werkstoff> METALS = List.of(
        GGMaterial.incoloy903, GGMaterial.marM200, GGMaterial.marCeM200, GGMaterial.zircaloy4,
        WerkstoffLoader.HDCS, WerkstoffLoader.Ruridit, WerkstoffLoader.RhodiumPlatedPalladium,
        WerkstoffLoader.Ruthenium, WerkstoffLoader.Zirconium, WerkstoffLoader.Rhodium);

    static void register() {
        GTValues.RA.stdBuilder()
            .itemInputs(MaterialsAlloy.BABBIT_ALLOY.getDust(1), ItemList.Shape_Mold_Ingot.get(0))
            .itemOutputs(MaterialsAlloy.BABBIT_ALLOY.getIngot(1))
            .duration(100)
            .eut(TierEU.RECIPE_LV)
            .addTo(RecipeMaps.alloySmelterRecipes);
        mix(MaterialsAlloy.INCONEL_625, TierEU.RECIPE_HV);
        mix(MaterialsAlloy.HASTELLOY_W, TierEU.RECIPE_HV);
        mix(MaterialsAlloy.HASTELLOY_X, TierEU.RECIPE_HV);
        mix(MaterialsAlloy.ZERON_100, TierEU.RECIPE_EV);
        mix(MaterialsAlloy.MARAGING350, TierEU.RECIPE_EV);
        mix(MaterialsAlloy.AQUATIC_STEEL, TierEU.RECIPE_EV);
        mix(MaterialsAlloy.HASTELLOY_N, TierEU.RECIPE_EV);
        mix(MaterialsAlloy.HASTELLOY_C276, TierEU.RECIPE_EV);
        mix(MaterialsAlloy.PIKYONIUM, TierEU.RECIPE_IV);
    }

    // GT++ skips mixes with more than four constituents. Use the same reduced ratios as decomposition.
    private static void mix(Material alloy, long eut) {
        if (IISMassProduction.produces(RecipeMaps.mixerRecipes, alloy.getDust(1))) return;
        var inputs = alloy.getMaterialComposites();
        int total = 0;
        for (int i = 0; i < inputs.length; i++) {
            int amount = Math.toIntExact(alloy.smallestRatio[i]);
            inputs[i] = GTUtility.copyAmount(amount, inputs[i]);
            total += amount;
        }
        GTValues.RA.stdBuilder()
            .itemInputs(inputs)
            .itemOutputs(alloy.getDust(total))
            .duration(total * 20)
            .eut(eut)
            .addTo(RecipeMaps.mixerRecipes);
    }
}
