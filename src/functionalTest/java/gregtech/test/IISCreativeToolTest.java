package gregtech.test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;

import org.junit.jupiter.api.Test;

import codechicken.nei.util.ItemStackFilterParser;
import gregtech.api.enums.Materials;
import gregtech.api.items.MetaGeneratedTool;
import gregtech.common.iis.IISNEIToolGroups;
import gregtech.common.iis.IISProgression;
import gregtech.common.items.IDMetaTool01;
import gregtech.common.items.MetaGeneratedTool01;

class IISCreativeToolTest {

    private static List<ItemStack> upstreamVariants(IDMetaTool01 id) throws Exception {
        var provider = MetaGeneratedTool.class.getDeclaredMethod("addCreativeVariants", ItemStack.class, List.class);
        provider.setAccessible(true);
        List<ItemStack> variants = new ArrayList<>();
        provider.invoke(MetaGeneratedTool01.INSTANCE, new ItemStack(MetaGeneratedTool01.INSTANCE, 1, id.ID), variants);
        return variants;
    }

    @Test
    void upstreamCreativeVariantsKeepTheGtnhContract() throws Exception {
        List<ItemStack> variants = upstreamVariants(IDMetaTool01.PICKAXE);
        assertEquals(2, variants.size());
        assertEquals(Materials._NULL, MetaGeneratedTool.getPrimaryMaterial(variants.get(0)));
        assertEquals(Materials.Neutronium, MetaGeneratedTool.getPrimaryMaterial(variants.get(1)));
    }

    @Test
    void collapsedToolGroupsPreferMaterialExamplesAndRetainTheTemplate() throws Exception {
        for (IDMetaTool01 id : new IDMetaTool01[] { IDMetaTool01.PICKAXE, IDMetaTool01.SAW, IDMetaTool01.SOFTMALLET,
            IDMetaTool01.IIS_PRIMITIVE_DRILL }) {
            List<ItemStack> upstream = upstreamVariants(id);
            var groups = IISNEIToolGroups.groupVariants(MetaGeneratedTool01.INSTANCE, upstream);
            List<ItemStack> group = groups.get(id.ID);
            assertNotNull(group, id.name());
            assertEquals(2, group.size(), id.name());
            assertEquals(
                Materials.Neutronium,
                MetaGeneratedTool.getPrimaryMaterial(group.get(0)),
                "Collapsed group must start with the GTNH material example");
            assertEquals(Materials._NULL, MetaGeneratedTool.getPrimaryMaterial(group.get(1)));
            assertFalse(IISProgression.isDisabled(group.get(0)));
            assertEquals(
                Materials._NULL,
                MetaGeneratedTool.getPrimaryMaterial(upstream.get(0)),
                "The NEI adapter must not reorder the upstream creative list");
        }
    }

    @Test
    void iisGroupsExcludeBannedMaterialsAndToolFamilies() throws Exception {
        List<ItemStack> variants = upstreamVariants(IDMetaTool01.SOFTMALLET);
        variants.add(
            MetaGeneratedTool01.INSTANCE
                .getToolWithStats(IDMetaTool01.SOFTMALLET.ID, 1, Materials.Steeleaf, Materials.Wood, null));
        variants.addAll(upstreamVariants(IDMetaTool01.FILE_LV));
        var groups = IISNEIToolGroups.groupVariants(MetaGeneratedTool01.INSTANCE, variants);
        assertEquals(1, groups.size());
        assertEquals(
            2,
            groups.get(IDMetaTool01.SOFTMALLET.ID)
                .size());
        assertTrue(
            groups.values()
                .stream()
                .flatMap(List::stream)
                .noneMatch(IISProgression::isDisabled));
    }

    @Test
    void nativeNeiFilterGroupsBothVariantsAndKeepsToolTypesSeparate() throws Exception {
        var tool = MetaGeneratedTool01.INSTANCE;
        var filter = ItemStackFilterParser.parse(IISNEIToolGroups.filterFor(tool, IDMetaTool01.SOFTMALLET.ID));
        assertNotNull(filter);
        for (ItemStack stack : upstreamVariants(IDMetaTool01.SOFTMALLET)) assertTrue(filter.matches(stack));
        assertTrue(filter.matches(new ItemStack(tool, 1, IDMetaTool01.SOFTMALLET.ID + 1)));
        for (ItemStack stack : upstreamVariants(IDMetaTool01.HARDHAMMER)) assertFalse(filter.matches(stack));
    }
}
