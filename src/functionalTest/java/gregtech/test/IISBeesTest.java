package gregtech.test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import forestry.api.apiculture.BeeManager;
import forestry.api.genetics.AlleleManager;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Mods;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.common.items.CombType;
import gregtech.loaders.misc.GTBees;

class IISBeesTest {

    @BeforeAll
    static void requireForestry() {
        org.junit.jupiter.api.Assumptions.assumeTrue(Mods.Forestry.isModLoaded());
    }

    @Test
    void magicalBeesHaveNoObtainableTemplates() {
        for (String species : new String[] { "Thaumiumdust", "Thaumiumshard", "Amber", "Quicksilver", "Salismundus",
            "Tainted", "Mithril", "Astralsilver", "Thauminite", "Shadowmetal", "Divided", "Caelestis", "Sparkeling",
            "Essentia", "Drake", "Air", "Fire", "Water", "Earth", "Order", "Chaos", "Nethershard", "Endshard",
            "Manasteel", "Mmm", "Elven", "Terrasteel", "Gaiaspirit" }) {
            String uid = "gregtech.bee.species" + species;
            assertFalse(
                BeeManager.beeRoot.getGenomeTemplates()
                    .containsKey(uid),
                species);
            assertTrue(AlleleManager.alleleRegistry.isBlacklisted(uid), species);
            for (var mutation : BeeManager.beeRoot.getMutations(false)) {
                assertFalse(
                    mutation.getTemplate()[0].getUID()
                        .equals(uid),
                    "Mutation produces " + species);
                assertFalse(
                    mutation.getAllele0()
                        .getUID()
                        .equals(uid),
                    "Mutation requires " + species);
                assertFalse(
                    mutation.getAllele1()
                        .getUID()
                        .equals(uid),
                    "Mutation requires " + species);
            }
        }
        assertTrue(
            BeeManager.beeRoot.getGenomeTemplates()
                .containsKey("gregtech.bee.speciesCopper"));
    }

    @Test
    void originalTungstenCombStillProcessesScheelite() {
        var comb = GTBees.combs.getStackForType(CombType.TUNGSTEN, 9);
        var ore = GTOreDictUnificator.get(OrePrefixes.crushed, Materials.Scheelite, 1);
        assertTrue(
            RecipeMaps.chemicalReactorRecipes.findRecipeQuery()
                .items(comb, ore)
                .fluids(Materials.Water.getFluid(1000))
                .find() != null,
            "Original IIS: 9 tungsten combs + crushed Scheelite + water must produce purified Scheelite");
    }

    @Test
    void originalChemicalRoutesRemainAvailable() throws Exception {
        var missing = new ArrayList<String>();
        var unavailable = new ArrayList<String>();
        String reference = """
            LIGNIE,Lignite,Lignite
            COAL,Coal,Coal
            OIL,Oilsands,Oilsands
            STONE,Soapstone,Soapstone
            STONE,Talc,Talc
            STONE,Apatite,Apatite
            STONE,Phosphate,Phosphate
            STONE,TricalciumPhosphate,TricalciumPhosphate
            CERTUS,CertusQuartz,CertusQuartz
            CERTUS,Quartzite,Quartzite
            CERTUS,Barite,Barite
            REDSTONE,Redstone,Redstone
            REDSTONE,Cinnabar,Cinnabar
            LAPIS,Lapis,Lapis
            LAPIS,Sodalite,Sodalite
            LAPIS,Lazurite,Lazurite
            LAPIS,Calcite,Calcite
            RUBY,Ruby,Ruby
            RUBY,Redstone,Redstone
            SAPPHIRE,Sapphire,Sapphire
            SAPPHIRE,GreenSapphire,GreenSapphire
            SAPPHIRE,Almandine,Almandine
            SAPPHIRE,Pyrope,Pyrope
            DIAMOND,Diamond,Diamond
            DIAMOND,Graphite,Graphite
            OLIVINE,Olivine,Olivine
            OLIVINE,Bentonite,Bentonite
            OLIVINE,Magnesite,Magnesite
            OLIVINE,Glauconite,Glauconite
            EMERALD,Emerald,Emerald
            EMERALD,Beryllium,Beryllium
            EMERALD,Thorium,Thorium
            SLAG,Salt,Salt
            SLAG,RockSalt,RockSalt
            SLAG,Lepidolite,Lepidolite
            SLAG,Spodumene,Spodumene
            SLAG,Monazite,Monazite
            COPPER,Copper,Copper
            COPPER,Tetrahedrite,Tetrahedrite
            COPPER,Chalcopyrite,Chalcopyrite
            COPPER,Malachite,Malachite
            COPPER,Pyrite,Pyrite
            COPPER,Stibnite,Stibnite
            TIN,Tin,Tin
            TIN,Cassiterite,Cassiterite
            LEAD,Lead,Lead
            LEAD,Galena,Galena
            IRON,Iron,Iron
            IRON,Magnetite,Magnetite
            IRON,BrownLimonite,BrownLimonite
            IRON,YellowLimonite,YellowLimonite
            IRON,VanadiumMagnetite,VanadiumMagnetite
            IRON,BandedIron,BandedIron
            IRON,Pyrite,Pyrite
            IRON,MeteoricIron,MeteoricIron
            STEEL,Iron,Iron
            STEEL,Magnetite,Magnetite
            STEEL,BrownLimonite,BrownLimonite
            STEEL,YellowLimonite,YellowLimonite
            STEEL,VanadiumMagnetite,VanadiumMagnetite
            STEEL,BandedIron,BandedIron
            STEEL,Pyrite,Pyrite
            STEEL,MeteoricIron,MeteoricIron
            STEEL,Molybdenite,Molybdenite
            STEEL,Molybdenum,Molybdenum
            NICKEL,Nickel,Nickel
            NICKEL,Garnierite,Garnierite
            NICKEL,Pentlandite,Pentlandite
            NICKEL,Cobaltite,Cobaltite
            NICKEL,Wulfenite,Wulfenite
            NICKEL,Powellite,Powellite
            ZINC,Zinc,Zinc
            ZINC,Sphalerite,Sphalerite
            ZINC,Sulfur,Sulfur
            SILVER,Silver,Silver
            SILVER,Galena,Galena
            GOLD,Gold,Gold
            GOLD,Magnetite,Gold
            ALUMINIUM,Aluminium,Aluminium
            ALUMINIUM,Bauxite,Bauxite
            MANGANESE,Manganese,Manganese
            MANGANESE,Grossular,Grossular
            MANGANESE,Spessartine,Spessartine
            MANGANESE,Pyrolusite,Pyrolusite
            MANGANESE,Tantalite,Tantalite
            TITANIUM,Titanium,Titanium
            TITANIUM,Ilmenite,Ilmenite
            TITANIUM,Bauxite,Bauxite
            CHROME,Chrome,Chrome
            CHROME,Ruby,Ruby
            TUNGSTEN,Tungstate,Tungstate
            TUNGSTEN,Scheelite,Scheelite
            TUNGSTEN,Lithium,Lithium
            PLATINUM,Platinum,Platinum
            PLATINUM,Cooperite,Cooperite
            PLATINUM,Palladium,Palladium
            IRIDIUM,Iridium,Iridium
            IRIDIUM,Osmium,Osmium
            URANIUM,Uranium,Uranium
            URANIUM,Pitchblende,Pitchblende
            URANIUM,Uraninite,Uraninite
            URANIUM,Uranium235,Uranium235
            PLUTONIUM,Plutonium,Plutonium
            PLUTONIUM,Uranium235,Plutonium
            NAQUADAH,Naquadah,Naquadah
            NAQUADAH,NaquadahEnriched,NaquadahEnriched
            NAQUADAH,Naquadria,Naquadria
            """;
        for (String line : reference.strip()
            .split("\n")) {
            String[] fields = line.strip()
                .split(",");
            var comb = GTBees.combs.getStackForType(CombType.valueOf(fields[0]), 9);
            var ore = GTOreDictUnificator.get(OrePrefixes.crushed, Materials.get(fields[1]), 1);
            var output = GTOreDictUnificator.get(OrePrefixes.crushedPurified, Materials.get(fields[2]), 4);
            if (ore == null || output == null) {
                unavailable.add(line.strip());
                continue;
            }
            for (var map : new gregtech.api.recipe.RecipeMap<?>[] { RecipeMaps.chemicalReactorRecipes,
                RecipeMaps.multiblockChemicalReactorRecipes }) {
                var recipe = map.findRecipeQuery()
                    .items(comb, ore)
                    .fluids(Materials.Water.getFluid(1000))
                    .find();
                if (recipe == null || java.util.Arrays.stream(recipe.mOutputs)
                    .noneMatch(stack -> stack != null && stack.isItemEqual(output) && stack.stackSize == 4)) {
                    missing.add(map.unlocalizedName + ": " + line.strip());
                } else {
                    org.junit.jupiter.api.Assertions.assertEquals(96, recipe.mDuration, line);
                    org.junit.jupiter.api.Assertions.assertEquals(24, recipe.mEUt, line);
                    assertTrue(
                        java.util.Arrays.stream(recipe.mInputs)
                            .anyMatch(stack -> stack.isItemEqual(comb) && stack.stackSize == 9),
                        line);
                }
            }
        }
        assertTrue(unavailable.isEmpty(), "Original IIS ore forms are missing: " + unavailable);
        Files.write(Path.of("../../scratch/iis-comb-unavailable-forms.txt"), unavailable);
        Files.write(Path.of("../../scratch/iis-comb-missing-routes.txt"), missing);
        assertTrue(missing.isEmpty(), "Missing original IIS chemical recipes: " + missing);
    }

    @Test
    void originalCombsHaveResourceOutputsInGregTechCentrifuge() throws Exception {
        var report = new ArrayList<String>();
        var missing = new ArrayList<String>();
        report.add("comb\tprofile\tcentrifuge outputs\texpected resource");
        for (CombType type : CombType.VALUES) {
            if (type == CombType._NULL) continue;
            var comb = GTBees.combs.getStackForType(type);
            boolean disabled = gregtech.common.iis.IISProgression.isDisabled(comb);
            var recipe = RecipeMaps.centrifugeRecipes.findRecipeQuery()
                .items(comb)
                .find();
            String outputs = recipe == null ? "NO RECIPE" : java.util.Arrays.toString(recipe.mOutputs);
            boolean resource = recipe != null && java.util.Arrays.stream(recipe.mOutputs)
                .anyMatch(stack -> isExpectedCombResource(type, stack));
            report.add(type.name() + "\t" + (disabled ? "disabled" : "enabled") + "\t" + outputs + "\t" + resource);
            if (java.util.Set
                .of(
                    "ALUMINIUM",
                    "CERTUS",
                    "CHROME",
                    "COAL",
                    "COPPER",
                    "DIAMOND",
                    "EMERALD",
                    "GOLD",
                    "IRIDIUM",
                    "IRON",
                    "LAPIS",
                    "LEAD",
                    "LIGNIE",
                    "MANGANESE",
                    "NAQUADAH",
                    "NICKEL",
                    "OIL",
                    "OLIVINE",
                    "PLATINUM",
                    "PLUTONIUM",
                    "REDSTONE",
                    "RUBY",
                    "SAPPHIRE",
                    "SILVER",
                    "SLAG",
                    "STEEL",
                    "STICKY",
                    "STONE",
                    "TIN",
                    "TITANIUM",
                    "TUNGSTEN",
                    "URANIUM",
                    "ZINC")
                .contains(type.name()) && (disabled || !resource)) missing.add(type.name() + ": " + outputs);
        }
        Files.write(Path.of("../../scratch/iis-comb-centrifuge-audit.tsv"), report);
        var all = new ArrayList<String>();
        all.add("comb\tcentrifuge outputs");
        for (var comb : net.minecraftforge.oredict.OreDictionary.getOres("beeComb")) {
            if (gregtech.common.iis.IISProgression.isDisabled(comb)) continue;
            var recipe = RecipeMaps.centrifugeRecipes.findRecipeQuery()
                .items(comb)
                .find();
            all.add(
                net.minecraft.item.Item.itemRegistry.getNameForObject(comb.getItem()) + ":"
                    + comb.getItemDamage()
                    + "\t"
                    + (recipe == null ? "NO RECIPE" : java.util.Arrays.toString(recipe.mOutputs)));
        }
        Files.write(Path.of("../../scratch/iis-all-comb-centrifuge-audit.tsv"), all);
        assertTrue(missing.isEmpty(), "Combs without their resource in the GT centrifuge: " + missing);
    }

    private static boolean isExpectedCombResource(CombType type, net.minecraft.item.ItemStack stack) {
        if (stack == null) return false;
        if (type == CombType.STICKY) return stack.isItemEqual(gregtech.api.enums.ItemList.IC2_Resin.get(1));
        Materials expected = type == CombType.STONE || type == CombType.SLAG ? Materials.Stone
            : type == CombType.OIL ? Materials.Oilsands : type.material;
        var data = GTOreDictUnificator.getAssociation(stack);
        return data != null && data.mMaterial.mMaterial == expected;
    }

    @Test
    void gasCombsKeepTheirFluidExtractionRecipes() {
        for (var entry : java.util.Map.of(CombType.HYDROGEN, Materials.Hydrogen, CombType.HELIUM, Materials.Helium)
            .entrySet()) {
            var comb = GTBees.combs.getStackForType(entry.getKey());
            assertFalse(
                gregtech.common.iis.IISProgression.isDisabled(comb),
                entry.getKey()
                    .name());
            var recipe = RecipeMaps.fluidExtractionRecipes.findRecipeQuery()
                .items(comb)
                .find();
            org.junit.jupiter.api.Assertions.assertNotNull(
                recipe,
                entry.getKey()
                    .name());
            assertTrue(
                java.util.Arrays.stream(recipe.mFluidOutputs)
                    .anyMatch(
                        fluid -> fluid.getFluid() == entry.getValue()
                            .getGas(1)
                            .getFluid() && fluid.amount > 0));
        }
    }

    @Test
    void conductiveIronCombReturnsConductiveIron() {
        var comb = GTBees.combs.getStackForType(CombType.CONDUCTIVEIRON);
        assertFalse(gregtech.common.iis.IISProgression.isDisabled(comb));
        var recipe = RecipeMaps.centrifugeRecipes.findRecipeQuery()
            .items(comb)
            .find();
        org.junit.jupiter.api.Assertions.assertNotNull(recipe);
        assertTrue(
            java.util.Arrays.stream(recipe.mOutputs)
                .anyMatch(stack -> isExpectedCombResource(CombType.CONDUCTIVEIRON, stack)));
    }

    @Test
    void dragonBloodBeeIsNotObtainable() {
        String uid = gtPlusPlus.xmod.forestry.bees.registry.GTPP_BeeDefinition.DRAGONBLOOD.getTemplate()[0].getUID();
        assertFalse(
            BeeManager.beeRoot.getGenomeTemplates()
                .containsKey(uid),
            uid);
        assertTrue(AlleleManager.alleleRegistry.isBlacklisted(uid), uid);
        for (var mutation : BeeManager.beeRoot.getMutations(false)) {
            assertFalse(
                mutation.getTemplate()[0].getUID()
                    .equals(uid),
                "Mutation produces Dragon Blood");
        }
    }

    @Test
    void everyRetainedGregTechCombHasAResourceRoute() {
        var missing = new ArrayList<String>();
        int checked = 0;
        for (CombType type : CombType.VALUES) {
            if (type == CombType._NULL) continue;
            var comb = GTBees.combs.getStackForType(type);
            if (gregtech.common.iis.IISProgression.isDisabled(comb)) continue;
            checked++;
            var centrifuge = RecipeMaps.centrifugeRecipes.findRecipeQuery()
                .items(comb)
                .find();
            boolean resource = centrifuge != null && java.util.Arrays.stream(centrifuge.mOutputs)
                .anyMatch(stack -> isExpectedCombResource(type, stack));
            var extractor = RecipeMaps.fluidExtractionRecipes.findRecipeQuery()
                .items(comb)
                .find();
            if (!resource && extractor != null && type.material != Materials._NULL) {
                var expected = type.material.getGas(1);
                resource = expected != null && java.util.Arrays.stream(extractor.mFluidOutputs)
                    .anyMatch(fluid -> fluid.getFluid() == expected.getFluid() && fluid.amount > 0);
            }
            if (!resource) missing.add(type.name());
        }
        assertTrue(checked >= 82, "Supported non-magical material combs must remain available");
        assertTrue(missing.isEmpty(), "Retained combs with no matching resource route: " + missing);
    }

    @Test
    void forestryAndExtraBeesCombRecipesRemainUsable() throws Exception {
        var missing = new ArrayList<String>();
        var report = new ArrayList<String>();
        int checked = 0;
        for (var source : forestry.api.recipes.RecipeManagers.centrifugeManager.recipes()) {
            var comb = source.getInput();
            String key = net.minecraft.item.Item.itemRegistry.getNameForObject(comb.getItem()) + ":"
                + comb.getItemDamage();
            if (!key.toLowerCase(java.util.Locale.ROOT)
                .contains("comb") || key.startsWith("gregtech:")) continue;
            if (source.getAllProducts()
                .isEmpty() || gregtech.common.iis.IISProgression.isDisabled(comb)) continue;
            if (source.getAllProducts()
                .keySet()
                .stream()
                .anyMatch(gregtech.common.iis.IISProgression::isDisabled)) continue;
            checked++;
            var recipe = RecipeMaps.centrifugeRecipes.findRecipeQuery()
                .items(comb)
                .find();
            boolean resource = recipe != null && recipe.mOutputs.length > 0;
            report.add(key + "\t" + (resource ? java.util.Arrays.toString(recipe.mOutputs) : "NO RECIPE"));
            if (!resource) missing.add(key);
        }
        Files.write(Path.of("../../scratch/iis-forestry-extrabees-centrifuge-audit.tsv"), report);
        assertTrue(checked >= 13, "Forestry must supply its 13 productive comb recipes");
        assertTrue(missing.isEmpty(), "Forestry/Extra Bees combs lost their GT centrifuge recipes: " + missing);
    }

}
