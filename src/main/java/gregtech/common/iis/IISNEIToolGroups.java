package gregtech.common.iis;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import gregtech.api.enums.Materials;
import gregtech.api.items.MetaGeneratedTool;

/** Adapts the upstream tool variants to native NEI groups without changing creative or crafting registrations. */
public final class IISNEIToolGroups {

    private IISNEIToolGroups() {}

    public static String filterFor(MetaGeneratedTool tool, int id) {
        return Item.itemRegistry.getNameForObject(tool) + " " + id + "-" + (id + 1);
    }

    public static Map<Integer, List<ItemStack>> groupVariants(MetaGeneratedTool tool, List<ItemStack> variants) {
        Map<Integer, List<ItemStack>> groups = new LinkedHashMap<>();
        for (ItemStack stack : variants) {
            if (stack == null || stack.getItem() != tool || IISProgression.isDisabled(stack)) continue;
            groups.computeIfAbsent(stack.getItemDamage() & ~1, id -> new ArrayList<>())
                .add(stack.copy());
        }
        Comparator<ItemStack> materialFirst = Comparator
            .comparing(stack -> MetaGeneratedTool.getPrimaryMaterial(stack) == Materials._NULL);
        groups.values()
            .forEach(group -> group.sort(materialFirst));
        return groups;
    }
}
