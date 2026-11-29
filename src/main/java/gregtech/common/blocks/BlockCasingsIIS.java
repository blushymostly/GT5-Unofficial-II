package gregtech.common.blocks;

import net.minecraft.util.IIcon;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Textures;
import gregtech.api.render.TextureFactory;
import gregtech.api.util.GTUtility;

/**
 * Dedicated IIS pump intake casings. Metas 0–5 = Primitive + LV–IV intakes.
 * Controllers also register pump-body casing textures on this page (indices 10–15).
 */
public class BlockCasingsIIS extends BlockCasingsAbstract {

    /** Texture page reserved for IIS casings / pump body icons. */
    public static final int TEXTURE_PAGE = 18;

    static {
        // Ensure page exists before super() indexes into casingTexturePages[18].
        // Also pre-allocated in Textures.BlockIcons; this is belt-and-suspenders.
        GTUtility.addTexturePage((byte) TEXTURE_PAGE);
    }

    public BlockCasingsIIS() {
        super(ItemCasings.class, "gt.blockcasingsiis", MaterialCasings.INSTANCE, 6);

        register(0, ItemList.Casing_IIS_Pump_Intake_Primitive);
        register(1, ItemList.Casing_IIS_Pump_Intake_LV);
        register(2, ItemList.Casing_IIS_Pump_Intake_MV);
        register(3, ItemList.Casing_IIS_Pump_Intake_HV);
        register(4, ItemList.Casing_IIS_Pump_Intake_EV);
        register(5, ItemList.Casing_IIS_Pump_Intake_IV);

        // Pump controller body textures (hatch face / base texture indices 10–15).
        Textures.BlockIcons.setCasingTexture(
            (byte) TEXTURE_PAGE,
            (byte) 10,
            TextureFactory.of(Textures.BlockIcons.MACHINE_CASING_PUMP_ULV));
        Textures.BlockIcons.setCasingTexture(
            (byte) TEXTURE_PAGE,
            (byte) 11,
            TextureFactory.of(Textures.BlockIcons.MACHINE_CASING_PUMP_LV));
        Textures.BlockIcons.setCasingTexture(
            (byte) TEXTURE_PAGE,
            (byte) 12,
            TextureFactory.of(Textures.BlockIcons.MACHINE_CASING_PUMP_MV));
        Textures.BlockIcons.setCasingTexture(
            (byte) TEXTURE_PAGE,
            (byte) 13,
            TextureFactory.of(Textures.BlockIcons.MACHINE_CASING_PUMP_HV));
        Textures.BlockIcons.setCasingTexture(
            (byte) TEXTURE_PAGE,
            (byte) 14,
            TextureFactory.of(Textures.BlockIcons.MACHINE_CASING_PUMP_EV));
        Textures.BlockIcons.setCasingTexture(
            (byte) TEXTURE_PAGE,
            (byte) 15,
            TextureFactory.of(Textures.BlockIcons.MACHINE_CASING_PUMP_IV));
    }

    /** Hatch/controller casing texture id for Primitive (ULV) through IV. */
    public static int pumpBodyTextureId(int tier) {
        return (TEXTURE_PAGE << 7) | (10 + Math.max(0, Math.min(5, tier)));
    }

    @Override
    public int getTextureIndex(int aMeta) {
        return (TEXTURE_PAGE << 7) | (aMeta % 16);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int ordinalSide, int aMeta) {
        return switch (aMeta) {
            case 0 -> ordinalSide == 1 ? Textures.BlockIcons.MACHINE_CASING_PUMP_FILTER_ULV_UP.getIcon()
                : Textures.BlockIcons.MACHINE_CASING_PUMP_FILTER_ULV.getIcon();
            case 1 -> ordinalSide == 1 ? Textures.BlockIcons.MACHINE_CASING_PUMP_FILTER_LV_UP.getIcon()
                : Textures.BlockIcons.MACHINE_CASING_PUMP_FILTER_LV.getIcon();
            case 2 -> ordinalSide == 1 ? Textures.BlockIcons.MACHINE_CASING_PUMP_FILTER_MV_UP.getIcon()
                : Textures.BlockIcons.MACHINE_CASING_PUMP_FILTER_MV.getIcon();
            case 3 -> ordinalSide == 1 ? Textures.BlockIcons.MACHINE_CASING_PUMP_FILTER_HV_UP.getIcon()
                : Textures.BlockIcons.MACHINE_CASING_PUMP_FILTER_HV.getIcon();
            case 4 -> ordinalSide == 1 ? Textures.BlockIcons.MACHINE_CASING_PUMP_FILTER_EV_UP.getIcon()
                : Textures.BlockIcons.MACHINE_CASING_PUMP_FILTER_EV.getIcon();
            case 5 -> ordinalSide == 1 ? Textures.BlockIcons.MACHINE_CASING_PUMP_FILTER_IV_UP.getIcon()
                : Textures.BlockIcons.MACHINE_CASING_PUMP_FILTER_IV.getIcon();
            default -> Textures.BlockIcons.MACHINE_CASING_ROBUST_TUNGSTENSTEEL.getIcon();
        };
    }
}
