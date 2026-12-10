package gregtech.api.items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.ResourceLocation;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.util.GTConfig;

public class ItemShapeExtruder extends GTGenericItem {

    private static final List<ItemShapeExtruder> instances = new ArrayList<>();
    public static final List<ItemShapeExtruder> shapes = Collections.unmodifiableList(instances);

    private final int legacyTextureId;

    public ItemShapeExtruder(String aUnlocalizedOutput) {
        this(aUnlocalizedOutput, -1);
    }

    public ItemShapeExtruder(String aUnlocalizedOutput, int legacyTextureId) {
        super(
            "shape_extruder." + aUnlocalizedOutput,
            "shape_extruder." + aUnlocalizedOutput + ".name",
            "shape_extruder." + aUnlocalizedOutput + ".tooltip");
        this.legacyTextureId = legacyTextureId;
        instances.add(this);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        if (!GTConfig.troll && legacyTextureId >= 0) {
            var packs = Minecraft.getMinecraft()
                .getResourcePackRepository()
                .getRepositoryEntries();
            String legacyIcon = "gt.metaitem.01/" + legacyTextureId;
            var legacy = new ResourceLocation("gregtech", "textures/items/" + legacyIcon + ".png");
            var current = new ResourceLocation("gregtech", "textures/items/" + getUnlocalizedName() + ".png");
            for (int i = packs.size() - 1; i >= 0; i--) {
                var pack = packs.get(i)
                    .getResourcePack();
                if (pack.resourceExists(current)) break;
                if (pack.resourceExists(legacy)) {
                    mIcon = register.registerIcon("gregtech:" + legacyIcon);
                    return;
                }
            }
        }
        super.registerIcons(register);
    }
}
