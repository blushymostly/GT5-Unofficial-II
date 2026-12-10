package gregtech.common.iis;

import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMapBackend;
import gregtech.api.recipe.RecipeMapBuilder;

public final class IISRecipeMaps {

    public static final RecipeMap<RecipeMapBackend> FILTER = RecipeMapBuilder.of("gt.recipe.iis.filter")
        .maxIO(1, 6, 1, 1)
        .minInputs(0, 1)
        .build();
    public static final RecipeMap<RecipeMapBackend> ORGANIC_REPLICATOR = RecipeMapBuilder
        .of("gt.recipe.iis.organic_replicator")
        .maxIO(1, 1, 1, 0)
        .minInputs(1, 1)
        .build();
    public static final RecipeMap<RecipeMapBackend> DISASSEMBLER = RecipeMapBuilder.of("gt.recipe.iis.disassembler")
        .maxIO(1, 9, 0, 0)
        .frontend(IISDisassemblerFrontend::new)
        .minInputs(1, 0)
        .build();

    private IISRecipeMaps() {}
}
