package gregtech.common.iis;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;

import gregtech.api.enums.Materials;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.util.GTUtility;
import gregtech.common.UndergroundOil;

public class MTEWell extends MTEIISMachine {

    public MTEWell(int id, String name, String localName) {
        super(
            id,
            name,
            localName,
            0,
            new String[] { "Collects underground water or oil without electricity",
                "Rate depends on the underground deposit",
                "Right click with a single empty container to collect up to 1000 L" },
            0,
            0,
            null);
    }

    private MTEWell(String name, String[] description, ITexture[][][] textures) {
        super(name, 0, description, textures, 0, 0, null);
    }

    @Override
    public MetaTileEntity newMetaEntity(IGregTechTileEntity tile) {
        return new MTEWell(mName, mDescriptionArray, mTextures);
    }

    @Override
    public boolean isElectric() {
        return false;
    }

    @Override
    public long maxEUStore() {
        return 0;
    }

    @Override
    public int getCapacity() {
        return 1000;
    }

    @Override
    public void onPostTick(IGregTechTileEntity tile, long tick) {
        if (tile.isClientSide() || !tile.isAllowedToWork() || tick % 60 != 0) return;
        if (mFluid != null && mFluid.amount >= getCapacity()) return;
        FluidStack deposit = UndergroundOil.undergroundOilReadInformation(tile);
        if (deposit == null
            || !(deposit.isFluidEqual(Materials.Water.getFluid(1)) || deposit.isFluidEqual(Materials.Oil.getFluid(1))))
            return;
        FluidStack extracted = UndergroundOil.undergroundOil(tile, 1.0f);
        if (extracted == null || extracted.amount <= 0) return;
        if (mFluid == null) mFluid = extracted.copy();
        else if (mFluid.isFluidEqual(extracted)) mFluid.amount += extracted.amount;
        mFluid.amount = Math.min(getCapacity(), mFluid.amount);
        tile.setActive(mFluid.amount >= getCapacity());
        markDirty();
    }

    @Override
    public boolean onRightclick(IGregTechTileEntity tile, EntityPlayer player) {
        if (tile.isClientSide()) return true;
        ItemStack held = player.getHeldItem();
        if (held != null && held.stackSize == 1 && mFluid != null) {
            ItemStack filled = GTUtility.fillFluidContainer(mFluid, held, true, true);
            if (filled != null) {
                player.setCurrentItemOrArmor(0, filled);
                if (filled.getItem() == net.minecraft.init.Items.potionitem) mFluid.amount -= 1000;
                if (mFluid.amount <= 0) mFluid = null;
                tile.setActive(false);
                markDirty();
                return true;
            }
        }
        GTUtility.sendChatToPlayer(player, mFluid == null ? "The well is empty" : mFluid.amount + " / 1000 L");
        return true;
    }

    @Override
    public boolean canTankBeFilled() {
        return false;
    }

    @Override
    public boolean canTankBeEmptied() {
        return false;
    }

    @Override
    public boolean doesFillContainers() {
        return false;
    }

    @Override
    public boolean doesEmptyContainers() {
        return false;
    }

    @Override
    public boolean isLiquidInput(ForgeDirection side) {
        return false;
    }

    @Override
    public boolean isLiquidOutput(ForgeDirection side) {
        return false;
    }
}
