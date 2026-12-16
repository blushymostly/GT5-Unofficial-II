package gregtech.common.iis;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * GTNH CoreMod {@code WoodenBrickForm} stand-in for IIS (no dreamcraft dependency).
 * Durable crafting container: returned with +1 damage until broken.
 */
public final class IISWoodenBrickForm extends Item {

    private static final int MAX_DURABILITY = 300;

    public IISWoodenBrickForm() {
        setMaxDamage(MAX_DURABILITY);
        setMaxStackSize(1);
        setNoRepair();
    }

    @Override
    public boolean doesContainerItemLeaveCraftingGrid(ItemStack stack) {
        return false;
    }

    @Deprecated
    @Override
    public boolean hasContainerItem() {
        return true;
    }

    @Override
    public boolean hasContainerItem(ItemStack stack) {
        return true;
    }

    @Override
    public boolean isRepairable() {
        return false;
    }

    @Override
    public ItemStack getContainerItem(ItemStack stack) {
        ItemStack ret = stack.copy();
        ret.stackSize = 1;
        if (ret.getItemDamage() < getMaxDamage()) {
            ret.setItemDamage(ret.getItemDamage() + 1);
            return ret;
        }
        return null;
    }
}
