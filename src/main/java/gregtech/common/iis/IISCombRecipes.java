package gregtech.common.iis;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.GTRecipeConstants;
import gregtech.api.util.GTUtility;
import gregtech.common.items.CombType;
import gregtech.common.items.ItemComb;

/** Water-based ore processing from GT5Unofficial-IIA-dev 1.19.2b, ItemComb.initCombsRecipes. */
public final class IISCombRecipes {

    private IISCombRecipes() {}

    public static void register(ItemComb combs) {
        register(combs, CombType.LIGNIE, Materials.Lignite);
        register(combs, CombType.COAL, Materials.Coal);
        register(combs, CombType.OIL, Materials.Oilsands);
        register(
            combs,
            CombType.STONE,
            Materials.Soapstone,
            Materials.Talc,
            Materials.Apatite,
            Materials.Phosphate,
            Materials.TricalciumPhosphate);
        register(combs, CombType.CERTUS, Materials.CertusQuartz, Materials.Quartzite, Materials.Barite);
        register(combs, CombType.REDSTONE, Materials.Redstone, Materials.Cinnabar);
        register(combs, CombType.LAPIS, Materials.Lapis, Materials.Sodalite, Materials.Lazurite, Materials.Calcite);
        register(combs, CombType.RUBY, Materials.Ruby, Materials.Redstone);
        register(
            combs,
            CombType.SAPPHIRE,
            Materials.Sapphire,
            Materials.GreenSapphire,
            Materials.Almandine,
            Materials.Pyrope);
        register(combs, CombType.DIAMOND, Materials.Diamond, Materials.Graphite);
        register(
            combs,
            CombType.OLIVINE,
            Materials.Olivine,
            Materials.Bentonite,
            Materials.Magnesite,
            Materials.Glauconite);
        register(combs, CombType.EMERALD, Materials.Emerald, Materials.Beryllium, Materials.Thorium);
        register(
            combs,
            CombType.SLAG,
            Materials.Salt,
            Materials.RockSalt,
            Materials.Lepidolite,
            Materials.Spodumene,
            Materials.Monazite);
        register(
            combs,
            CombType.COPPER,
            Materials.Copper,
            Materials.Tetrahedrite,
            Materials.Chalcopyrite,
            Materials.Malachite,
            Materials.Pyrite,
            Materials.Stibnite);
        register(combs, CombType.TIN, Materials.Tin, Materials.Cassiterite);
        register(combs, CombType.LEAD, Materials.Lead, Materials.Galena);
        register(
            combs,
            CombType.IRON,
            Materials.Iron,
            Materials.Magnetite,
            Materials.BrownLimonite,
            Materials.YellowLimonite,
            Materials.VanadiumMagnetite,
            Materials.BandedIron,
            Materials.Pyrite,
            Materials.MeteoricIron);
        register(
            combs,
            CombType.STEEL,
            Materials.Iron,
            Materials.Magnetite,
            Materials.BrownLimonite,
            Materials.YellowLimonite,
            Materials.VanadiumMagnetite,
            Materials.BandedIron,
            Materials.Pyrite,
            Materials.MeteoricIron,
            Materials.Molybdenite,
            Materials.Molybdenum);
        register(
            combs,
            CombType.NICKEL,
            Materials.Nickel,
            Materials.Garnierite,
            Materials.Pentlandite,
            Materials.Cobaltite,
            Materials.Wulfenite,
            Materials.Powellite);
        register(combs, CombType.ZINC, Materials.Zinc, Materials.Sphalerite, Materials.Sulfur);
        register(combs, CombType.SILVER, Materials.Silver, Materials.Galena);
        register(combs, CombType.GOLD, Materials.Gold);
        registerConversion(combs, CombType.GOLD, Materials.Magnetite, Materials.Gold);
        register(combs, CombType.ALUMINIUM, Materials.Aluminium, Materials.Bauxite);
        register(
            combs,
            CombType.MANGANESE,
            Materials.Manganese,
            Materials.Grossular,
            Materials.Spessartine,
            Materials.Pyrolusite,
            Materials.Tantalite);
        register(combs, CombType.TITANIUM, Materials.Titanium, Materials.Ilmenite, Materials.Bauxite);
        register(combs, CombType.CHROME, Materials.Chrome, Materials.Ruby);
        register(combs, CombType.TUNGSTEN, Materials.Tungstate, Materials.Scheelite, Materials.Lithium);
        register(combs, CombType.PLATINUM, Materials.Platinum, Materials.Cooperite, Materials.Palladium);
        register(combs, CombType.IRIDIUM, Materials.Iridium, Materials.Osmium);
        register(
            combs,
            CombType.URANIUM,
            Materials.Uranium,
            Materials.Pitchblende,
            Materials.Uraninite,
            Materials.Uranium235);
        register(combs, CombType.PLUTONIUM, Materials.Plutonium);
        registerConversion(combs, CombType.PLUTONIUM, Materials.Uranium235, Materials.Plutonium);
        register(combs, CombType.NAQUADAH, Materials.Naquadah, Materials.NaquadahEnriched, Materials.Naquadria);
    }

    private static void register(ItemComb combs, CombType comb, Materials... materials) {
        for (Materials material : materials) registerConversion(combs, comb, material, material);
    }

    /** Supply a direct resource route where the modern base only registered chemical processing. */
    public static void registerMissingCentrifugeRecipes(ItemComb combs) {
        for (CombType type : CombType.VALUES) {
            if (type == CombType._NULL || type.isIISMagical()) continue;
            ItemStack comb = combs.getStackForType(type);
            boolean existing = RecipeMaps.centrifugeRecipes.getAllRecipes()
                .stream()
                .anyMatch(recipe -> recipe.mInputs.length == 1 && GTUtility.areStacksEqual(recipe.mInputs[0], comb));
            if (existing) continue;

            Materials material = type == CombType.OIL ? Materials.Oilsands : type.material;
            if (material == Materials._NULL) continue;
            ItemStack resource = GTOreDictUnificator.get(OrePrefixes.dustTiny, material, 1);
            // Gas combs use fluid extraction instead; do not manufacture nonexistent dusts for them.
            if (resource == null) continue;
            GTValues.RA.stdBuilder()
                .itemInputs(comb)
                .itemOutputs(resource, ItemList.FR_Wax.get(1))
                .outputChances(type.chance * 100, 3000)
                .duration(128)
                .eut(5)
                .addTo(RecipeMaps.centrifugeRecipes);
        }
    }

    private static void registerConversion(ItemComb combs, CombType comb, Materials input, Materials output) {
        ItemStack ore = GTOreDictUnificator.get(OrePrefixes.crushed, input, 1);
        ItemStack purified = GTOreDictUnificator.get(OrePrefixes.crushedPurified, output, 4);
        if (ore == null || purified == null) return;

        var recipe = GTValues.RA.stdBuilder()
            .itemInputs(combs.getStackForType(comb, 9), ore)
            .itemOutputs(purified)
            .fluidInputs(Materials.Water.getFluid(1000))
            .duration(96)
            .eut(24);
        // IIS returns one ingot of the input ore's first molten byproduct, when it has one.
        if (!input.mOreByProducts.isEmpty()) {
            FluidStack byproduct = input.mOreByProducts.get(0)
                .getMolten(144);
            if (byproduct != null) recipe.fluidOutputs(byproduct);
        }
        recipe.addTo(GTRecipeConstants.UniversalChemical);
    }
}
