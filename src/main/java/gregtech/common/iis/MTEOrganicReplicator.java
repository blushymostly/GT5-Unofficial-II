package gregtech.common.iis;

import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.Materials;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.util.GTUtility;
import ic2.api.crops.CropCard;
import ic2.api.crops.Crops;
import ic2.core.item.ItemCropSeed;

public class MTEOrganicReplicator extends MTEIISMachine {

    public MTEOrganicReplicator(int id, String name, String localName, int tier) {
        super(
            id,
            name,
            localName,
            tier,
            new String[] { "Copies fully scanned IC2 seeds without consuming the sample",
                "Success chance: " + Math.min(100, 50 + tier * 10) + "%",
                "UU cost: 2 x (4 x crop tier + growth + gain + resistance)" },
            1,
            1,
            IISRecipeMaps.ORGANIC_REPLICATOR);
    }

    private MTEOrganicReplicator(String name, int tier, String[] description, ITexture[][][] textures) {
        super(name, tier, description, textures, 1, 1, IISRecipeMaps.ORGANIC_REPLICATOR);
    }

    @Override
    public MetaTileEntity newMetaEntity(IGregTechTileEntity tile) {
        return new MTEOrganicReplicator(mName, mTier, mDescriptionArray, mTextures);
    }

    @Override
    public int checkRecipe() {
        ItemStack sample = getInputAt(0);
        FluidStack uu = getFillableStack();
        if (gregtech.api.enums.ItemList.Circuit_Chip_Stemcell.isStackEqual(sample)) {
            int result = super.checkRecipe();
            if (result == FOUND_AND_SUCCESSFULLY_USED_RECIPE
                && getBaseMetaTileEntity().getRandomNumber(100) >= Math.min(100, 50 + mTier * 10))
                mOutputItems[0] = null;
            return result;
        }
        if (sample == null || !(sample.getItem() instanceof ItemCropSeed)
            || !sample.hasTagCompound()
            || sample.getTagCompound()
                .getByte("scan") != 4
            || uu == null
            || !uu.isFluidEqual(Materials.UUMatter.getFluid(1))) return DID_NOT_FIND_RECIPE;
        CropCard crop = Crops.instance.getCropCard(sample);
        if (crop == null) return DID_NOT_FIND_RECIPE;
        int cost = Math.max(
            1,
            2 * (4 * crop.tier() + ItemCropSeed.getGrowthFromStack(sample)
                + ItemCropSeed.getGainFromStack(sample)
                + ItemCropSeed.getResistanceFromStack(sample)));
        ItemStack copy = GTUtility.copyAmount(1, sample);
        if (uu.amount < cost || !canOutput(copy)) return FOUND_RECIPE_BUT_DID_NOT_MEET_REQUIREMENTS;
        uu.amount -= cost;
        mEUt = (int) GTValues.VP[mTier];
        mMaxProgresstime = Math.max(1, (crop.tier() + 1) * 500 / (1 << (mTier - 1)));
        mOutputItems[0] = getBaseMetaTileEntity().getRandomNumber(100) < Math.min(100, 50 + mTier * 10) ? copy : null;
        return FOUND_AND_SUCCESSFULLY_USED_RECIPE;
    }

    @Override
    public boolean isFluidInputAllowed(FluidStack fluid) {
        return fluid != null && fluid.isFluidEqual(Materials.UUMatter.getFluid(1));
    }

    @Override
    protected boolean allowPutStackValidated(IGregTechTileEntity tile, int slot, ForgeDirection side, ItemStack stack) {
        return stack.getItem() instanceof ItemCropSeed
            || gregtech.api.enums.ItemList.Circuit_Chip_Stemcell.isStackEqual(stack);
    }
}
