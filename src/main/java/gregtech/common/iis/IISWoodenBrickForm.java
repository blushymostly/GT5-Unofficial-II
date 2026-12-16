package gregtech.common.iis;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * GTNH CoreMod {@code dreamcraft:WoodenBrickForm} stand-in for IIS.
 * Durable crafting container: returned with +1 damage until broken.
 */
public final class IISWoodenBrickForm extends Item {

    private static final int MAX_DURABILITY = 300;

    public IISWoodenBrickForm() {
        setMaxDamage(MAX_DURABILITY);
        setMaxStackSize(1);
        setNoRepair();
        // Vanilla/Forge crafting returns the form via container-item hooks.
        setContainerItem(this);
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
        int nextDamage = stack.getItemDamage() + 1;
        if (nextDamage >= getMaxDamage()) return null;
        ItemStack ret = stack.copy();
        ret.stackSize = 1;
        ret.setItemDamage(nextDamage);
        return ret;
    }
}
