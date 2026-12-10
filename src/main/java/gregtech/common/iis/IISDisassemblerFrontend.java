package gregtech.common.iis;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.init.Items;
import net.minecraft.util.StatCollector;

import codechicken.nei.recipe.Badge;
import gregtech.api.enums.GTValues;
import gregtech.api.recipe.BasicUIPropertiesBuilder;
import gregtech.api.recipe.NEIRecipePropertiesBuilder;
import gregtech.api.recipe.RecipeMapFrontend;
import gregtech.nei.GTNEIDefaultHandler.CachedDefaultRecipe;
import gregtech.nei.GTNEIDefaultHandler.FixedPositionedStack;

public class IISDisassemblerFrontend extends RecipeMapFrontend {

    public IISDisassemblerFrontend(BasicUIPropertiesBuilder uiPropertiesBuilder,
        NEIRecipePropertiesBuilder neiPropertiesBuilder) {
        super(uiPropertiesBuilder, neiPropertiesBuilder);
    }

    @Override
    public void prepareRecipe(CachedDefaultRecipe recipe) {
        boolean egg = recipe.mRecipe.mInputs[0].getItem() == Items.egg;
        int minimum = chance(egg, 1);
        List<String> tooltip = new ArrayList<>();
        tooltip.add(StatCollector.translateToLocal("gt.recipe.iis.disassembler.chance_by_tier"));
        for (int tier = 1; tier < IISContent.DISASSEMBLERS.length; tier++) {
            tooltip.add(GTValues.VN[tier] + " " + chance(egg, tier) + "%");
        }
        for (var output : recipe.mOutputs) {
            if (output instanceof FixedPositionedStack stack) {
                Badge style = Badge.outputChance(minimum / 100f);
                stack.setCustomBadge(
                    new Badge(minimum + "%+", tooltip.toArray(new String[0])).setColor(style.getColor())
                        .setShadow(style.hasShadow())
                        .setAlignment(style.getAlignment()));
            }
        }
    }

    private static int chance(boolean egg, int tier) {
        return egg ? IISDisassembly.eggChance(tier) : IISDisassembly.recoveryChance(tier);
    }
}
