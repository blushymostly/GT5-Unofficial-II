package gregtech.common.iis;

import static gregtech.api.util.GTRecipeBuilder.WILDCARD;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.common.registry.GameRegistry;
import gregtech.api.GregTechAPI;
import gregtech.api.enums.Mods;
import gregtech.api.util.GTLanguageManager;

/**
 * GTNH CoreMod coke-oven brick / wooden form items for IIS.
 * <p>
 * Registry and texture names match NewHorizonsCoreMod ({@code dreamcraft:CokeOvenBrick},
 * {@code dreamcraft:itemCokeOvenBrick}, …) so GTNH Faithful / FTI packs map automatically.
 * When CoreMod is present, bind to its items instead of registering duplicates.
 */
public final class IISCokeOvenItems {

    /** Same as {@link Mods.ModIDs#NEW_HORIZONS_CORE_MOD}. */
    public static final String DREAMCRAFT = Mods.ModIDs.NEW_HORIZONS_CORE_MOD;

    public static Item cokeOvenBrick;
    public static Item unfiredCokeOvenBrick;
    public static Item woodenBrickForm;

    private IISCokeOvenItems() {}

    public static void register() {
        if (Mods.NewHorizonsCoreMod.isModLoaded()) {
            cokeOvenBrick = GameRegistry.findItem(DREAMCRAFT, "CokeOvenBrick");
            unfiredCokeOvenBrick = GameRegistry.findItem(DREAMCRAFT, "UnfiredCokeOvenBrick");
            woodenBrickForm = GameRegistry.findItem(DREAMCRAFT, "WoodenBrickForm");
            return;
        }

        // NHItemList: unlocalizedName = name; texture = dreamcraft:item{name}; registerItem(item, name).
        cokeOvenBrick = new Item().setUnlocalizedName("CokeOvenBrick")
            .setTextureName(DREAMCRAFT + ":itemCokeOvenBrick")
            .setCreativeTab(GregTechAPI.TAB_GREGTECH)
            .setMaxStackSize(64);
        unfiredCokeOvenBrick = new Item().setUnlocalizedName("UnfiredCokeOvenBrick")
            .setTextureName(DREAMCRAFT + ":itemUnfiredCokeOvenBrick")
            .setCreativeTab(GregTechAPI.TAB_GREGTECH)
            .setMaxStackSize(64);
        woodenBrickForm = new IISWoodenBrickForm().setUnlocalizedName("WoodenBrickForm")
            .setTextureName(DREAMCRAFT + ":itemWoodenBrickForm")
            .setCreativeTab(GregTechAPI.TAB_GREGTECH);

        GameRegistry.registerItem(cokeOvenBrick, "CokeOvenBrick", DREAMCRAFT);
        GameRegistry.registerItem(unfiredCokeOvenBrick, "UnfiredCokeOvenBrick", DREAMCRAFT);
        GameRegistry.registerItem(woodenBrickForm, "WoodenBrickForm", DREAMCRAFT);

        GTLanguageManager.addStringLocalization("item.CokeOvenBrick.name", "Coke Oven Brick");
        GTLanguageManager.addStringLocalization("item.UnfiredCokeOvenBrick.name", "Unfired Coke Oven Brick");
        GTLanguageManager.addStringLocalization("item.WoodenBrickForm.name", "Wooden Form (Brick)");
    }

    public static ItemStack brick(long amount) {
        return new ItemStack(cokeOvenBrick, (int) amount);
    }

    public static ItemStack unfired(long amount) {
        return new ItemStack(unfiredCokeOvenBrick, (int) amount);
    }

    public static ItemStack woodenForm(long amount) {
        return new ItemStack(woodenBrickForm, (int) amount);
    }

    /** Any damage value of the wooden form (crafting ingredient). */
    public static ItemStack woodenFormAny() {
        return new ItemStack(woodenBrickForm, 1, WILDCARD);
    }
}
