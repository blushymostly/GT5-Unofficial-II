package gregtech.common.iis;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.common.registry.GameRegistry;
import gregtech.api.GregTechAPI;
import gregtech.api.enums.Mods;
import gregtech.api.util.GTLanguageManager;

/**
 * Minimal GTNH CoreMod coke-oven brick items for IIS (no dreamcraft dependency).
 */
public final class IISCokeOvenItems {

    public static Item cokeOvenBrick;
    public static Item unfiredCokeOvenBrick;

    private IISCokeOvenItems() {}

    public static void register() {
        cokeOvenBrick = new Item().setUnlocalizedName("iis.coke_oven_brick")
            .setTextureName("gregtech:iis_coke_oven_brick")
            .setCreativeTab(GregTechAPI.TAB_GREGTECH)
            .setMaxStackSize(64);
        unfiredCokeOvenBrick = new Item().setUnlocalizedName("iis.unfired_coke_oven_brick")
            .setTextureName("gregtech:iis_unfired_coke_oven_brick")
            .setCreativeTab(GregTechAPI.TAB_GREGTECH)
            .setMaxStackSize(64);

        GameRegistry.registerItem(cokeOvenBrick, "iis_coke_oven_brick", Mods.GregTech.ID);
        GameRegistry.registerItem(unfiredCokeOvenBrick, "iis_unfired_coke_oven_brick", Mods.GregTech.ID);

        GTLanguageManager.addStringLocalization("item.iis.coke_oven_brick.name", "Coke Oven Brick");
        GTLanguageManager.addStringLocalization("item.iis.unfired_coke_oven_brick.name", "Unfired Coke Oven Brick");
    }

    public static ItemStack brick(long amount) {
        return new ItemStack(cokeOvenBrick, (int) amount);
    }

    public static ItemStack unfired(long amount) {
        return new ItemStack(unfiredCokeOvenBrick, (int) amount);
    }
}
