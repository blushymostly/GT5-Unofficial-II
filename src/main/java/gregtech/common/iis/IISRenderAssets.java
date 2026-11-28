package gregtech.common.iis;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.util.ResourceLocation;

import gregtech.api.enums.Textures;
import gregtech.api.interfaces.IIconContainer;

public final class IISRenderAssets {

    static final ResourceLocation WATER_STILL = new ResourceLocation("minecraft", "water_still");
    static final ResourceLocation WATER_FLOW = new ResourceLocation("minecraft", "water_flow");

    private static final Map<String, IIconContainer> MINING_ICONS = new HashMap<>();

    private IISRenderAssets() {}

    static void registerMiningIcons() {
        for (String machine : new String[] { "primitive_digger", "primitive_miner" }) {
            String icon = "iis/" + machine + "/OVERLAY_FRONT";
            MINING_ICONS.put(icon, Textures.BlockIcons.custom("gregtech", icon));
            MINING_ICONS.put(icon + "_ACTIVE", Textures.BlockIcons.custom("gregtech", icon + "_ACTIVE"));
        }
    }

    static IIconContainer miningIcon(String domain, String path) {
        return MINING_ICONS.get(path);
    }
}
