package gregtech.common.tools;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

import gregtech.api.enums.OrePrefixes;
import gregtech.api.interfaces.IIconContainer;
import gregtech.api.items.MetaGeneratedTool;

public class ToolPrimitiveDrill extends GTTool {

    @Override
    public float getBaseDamage() {
        return 2.0F;
    }

    @Override
    public boolean isMinableBlock(Block block, int metadata) {
        return false;
    }

    @Override
    public boolean isMiningTool() {
        return false;
    }

    @Override
    public IIconContainer getIcon(boolean head, ItemStack stack) {
        return head ? MetaGeneratedTool.getPrimaryMaterial(stack).mIconSet.mTextures[OrePrefixes.toolHeadDrill
            .getTextureIndex()] : null;
    }

    @Override
    public short[] getRGBa(boolean head, ItemStack stack) {
        return MetaGeneratedTool.getPrimaryMaterial(stack).mRGBa;
    }

    @Override
    public ItemStack getBrokenItem(ItemStack stack) {
        return null;
    }
}
