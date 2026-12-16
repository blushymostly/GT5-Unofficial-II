package gregtech.common.iis;

import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;

import gregtech.api.enums.GTValues;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.MetaTileEntity;

public class MTEDisassembler extends MTEIISMachine {

    public MTEDisassembler(int id, String name, String localName, int tier) {
        super(
            id,
            name,
            localName,
            tier,
            new String[] { "Returns components from reversible crafting and assembler recipes",
                "Recovery chance per component: " + IISDisassembly.recoveryChance(tier) + "%",
                "Fluids and non-consumed tools are not recovered" },
            1,
            9,
            IISRecipeMaps.DISASSEMBLER);
    }

    private MTEDisassembler(String name, int tier, String[] description, ITexture[][][] textures) {
        super(name, tier, description, textures, 1, 9, IISRecipeMaps.DISASSEMBLER);
    }

    @Override
    public MetaTileEntity newMetaEntity(IGregTechTileEntity tile) {
        return new MTEDisassembler(mName, mTier, mDescriptionArray, mTextures);
    }

    @Override
    public int checkRecipe() {
        ItemStack input = getInputAt(0);
        if (input != null && input.getItem() == net.minecraft.init.Items.egg) {
            ItemStack output = gregtech.api.enums.ItemList.Circuit_Chip_Stemcell.get(1);
            if (!canOutput(output)) return FOUND_RECIPE_BUT_DID_NOT_MEET_REQUIREMENTS;
            input.stackSize--;
            mEUt = (int) GTValues.VP[mTier];
            mMaxProgresstime = Math.max(1, 2400 >> mTier);
            mOutputItems[0] = getBaseMetaTileEntity().getRandomNumber(100) < IISDisassembly.eggChance(mTier) ? output
                : null;
            return FOUND_AND_SUCCESSFULLY_USED_RECIPE;
        }
        int result = super.checkRecipe();
        if (result == FOUND_AND_SUCCESSFULLY_USED_RECIPE) {
            for (int i = 0; i < mOutputItems.length; i++) {
                if (getBaseMetaTileEntity().getRandomNumber(100) >= IISDisassembly.recoveryChance(mTier)) {
                    mOutputItems[i] = null;
                }
            }
        }
        return result;
    }

    @Override
    protected boolean allowPutStackValidated(IGregTechTileEntity tile, int slot, ForgeDirection side, ItemStack stack) {
        return IISRecipeMaps.DISASSEMBLER.containsInput(stack);
    }
}
