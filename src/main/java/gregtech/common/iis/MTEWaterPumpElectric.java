package gregtech.common.iis;

import static gregtech.api.enums.HatchElement.Energy;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import com.gtnewhorizon.structurelib.structure.IStructureDefinition;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.IIconContainer;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEFluidPipe;
import gregtech.api.metatileentity.implementations.MTEHatchEnergy;
import gregtech.api.metatileentity.implementations.MTEHatchOutput;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.common.blocks.BlockCasingsIIS;

public class MTEWaterPumpElectric extends MTEWaterPumpBase {

    public static final int[] SPEED = new int[] { 80, 80, 40, 20, 10, 5, 5, 2, 2, 2, 2 };
    public static final int[] ENERGY = new int[] { 8, 4, 16, 64, 256, 1024, 2048, 32768, 131072, 524288 };
    public static final Materials[] TIER_MATERIALS = new Materials[] { Materials.Bronze, Materials.Steel,
        Materials.StainlessSteel, Materials.Titanium, Materials.TungstenSteel };

    private static final IIconContainer[] FACES = new IIconContainer[] {
        Textures.BlockIcons.OVERLAY_ELECTRIC_PUMP_ACTIVE, Textures.BlockIcons.OVERLAY_ELECTRIC_PUMP_INACTIVE };

    /** One structure def per tier so pipe-material previews stay correct. */
    @SuppressWarnings("unchecked")
    private static final IStructureDefinition<MTEWaterPumpElectric>[] STRUCTURES = new IStructureDefinition[6];

    static {
        for (int tier = 1; tier <= 5; tier++) {
            STRUCTURES[tier] = buildControllerCubeStructure(
                MTEWaterPumpElectric.class,
                Energy,
                BlockCasingsIIS.pumpBodyTextureId(tier));
        }
    }

    public final int mTier;

    public MTEWaterPumpElectric(int id, String name, String localName, int tier) {
        super(id, name, localName);
        mTier = tier;
    }

    public MTEWaterPumpElectric(String name, int tier) {
        super(name);
        mTier = tier;
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tile) {
        return new MTEWaterPumpElectric(mName, mTier);
    }

    public int getTier() {
        return mTier;
    }

    @Override
    protected int getPreviewHatchTier() {
        return getTier();
    }

    public Materials getFrameMaterial() {
        return TIER_MATERIALS[Math.max(0, Math.min(TIER_MATERIALS.length - 1, getTier() - 1))];
    }

    @Override
    public boolean checkRecipe(ItemStack stack) {
        super.checkRecipe(stack);
        recalculateEfficiency();
        if (mEnergyHatches.isEmpty()) return false;
        long needed = (long) ENERGY[getTier()] * 10L;
        if (mEnergyHatches.get(0)
            .getEUVar() >= needed) {
            mEUt = -ENERGY[getTier()];
            mMaxProgresstime = 10;
            return true;
        }
        return false;
    }

    @Override
    public boolean addToStructure(TileEntity input, TileEntity pipe, TileEntity output, boolean doAdd) {
        if (input instanceof IGregTechTileEntity gtIn && gtIn.getMetaTileEntity() instanceof MTEHatchEnergy
            && output instanceof IGregTechTileEntity gtOut
            && gtOut.getMetaTileEntity() instanceof MTEHatchOutput
            && pipe instanceof IGregTechTileEntity gtPipe
            && gtPipe.getMetaTileEntity() instanceof MTEFluidPipe fluidPipe
            && fluidPipe.mMaterial == getFrameMaterial()) {
            if (doAdd) {
                int tex = BlockCasingsIIS.pumpBodyTextureId(getTier());
                addToMachineList((IGregTechTileEntity) input, tex);
                addToMachineList((IGregTechTileEntity) output, tex);
            }
            return true;
        }
        return false;
    }

    @Override
    public int getRadius() {
        return 16 + 4 * getTier();
    }

    @Override
    public int getSurfaceBlocksCount() {
        return 128 + 32 * getTier();
    }

    @Override
    public int getPipeLength() {
        return 10 + 4 * getTier();
    }

    @Override
    public double getOutputRate() {
        return 1000d / SPEED[getTier()];
    }

    @Override
    public int getFilterMeta() {
        return getTier();
    }

    @Override
    protected Materials getStructurePipeMaterial() {
        return getFrameMaterial();
    }

    @Override
    public IStructureDefinition<MTEWaterPumpElectric> getStructureDefinition() {
        return STRUCTURES[getTier()];
    }

    @Override
    public ITexture getBaseTexture() {
        return Textures.BlockIcons.getCasingTextureForId(BlockCasingsIIS.pumpBodyTextureId(getTier()));
    }

    @Override
    public IIconContainer getInputFacing() {
        return Textures.BlockIcons.OVERLAY_PIPE_IN;
    }

    @Override
    public IIconContainer[] getFacings() {
        return FACES;
    }

    @Override
    protected String getConsumptionDescription() {
        return (getBaseMetaTileEntity().isActive() ? ENERGY[getTier()] : 0) + " EU/t";
    }

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        return new MultiblockTooltipBuilder().addMachineType("Water Pump")
            .addInfo("Controller Block for the " + GTValues.VN[getTier()] + " Electric Water Pump")
            .addInfo(
                "Structure 2x2x1: controller, energy hatch, " + getFrameMaterial().mDefaultLocalName
                    + " fluid pipe, output hatch")
            .addInfo(
                "Input side connects to a " + getFrameMaterial().mDefaultLocalName
                    + " pipe (up to "
                    + getPipeLength()
                    + ") ending at a Pump Intake")
            .addInfo("Uses " + ENERGY[getTier()] + " EU/t")
            .addInfo("River → water, ocean → salt water, swamp → dirty water")
            .addInfo("Must cover " + getSurfaceBlocksCount() + " surface water blocks in a radius of " + getRadius())
            .addInfo("Nearby pumps and clogging reduce efficiency; sneak-plunger clears clog")
            .beginStructureBlock(3, 2, 1, false)
            .addController("Front left")
            .addEnergyHatch(GTValues.VN[getTier()] + " only", 1)
            .addOutputHatch(GTValues.VN[getTier()] + " only", 2)
            .addOtherStructurePart(getFrameMaterial().mDefaultLocalName + " Fluid Pipe", "Above controller")
            .addOtherStructurePart("Pump Intake (" + GTValues.VN[getTier()] + ")", "Above energy hatch")
            .toolTipFinisher();
    }
}
