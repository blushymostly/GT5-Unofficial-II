package gregtech.common.iis;

import static gregtech.api.enums.HatchElement.InputHatch;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import com.gtnewhorizon.structurelib.structure.IStructureDefinition;

import gregtech.api.enums.Materials;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.IIconContainer;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEFluidPipe;
import gregtech.api.metatileentity.implementations.MTEHatchInput;
import gregtech.api.metatileentity.implementations.MTEHatchOutput;
import gregtech.api.render.TextureFactory;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.common.blocks.BlockCasingsIIS;

public class MTEWaterPumpPrimitive extends MTEWaterPumpBase {

    private static final IStructureDefinition<MTEWaterPumpPrimitive> STRUCTURE = buildControllerCubeStructure(
        MTEWaterPumpPrimitive.class,
        InputHatch,
        BlockCasingsIIS.pumpBodyTextureId(0));

    private static final IIconContainer[] FACES = new IIconContainer[] {
        Textures.BlockIcons.OVERLAY_PRIMITIVE_PUMP_ACTIVE, Textures.BlockIcons.OVERLAY_PRIMITIVE_PUMP_INACTIVE };

    public MTEWaterPumpPrimitive(int id, String name, String localName) {
        super(id, name, localName);
    }

    public MTEWaterPumpPrimitive(String name) {
        super(name);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tile) {
        return new MTEWaterPumpPrimitive(mName);
    }

    @Override
    public int getRadius() {
        return 16;
    }

    @Override
    public int getSurfaceBlocksCount() {
        return 128;
    }

    @Override
    public int getPipeLength() {
        return 10;
    }

    @Override
    public double getOutputRate() {
        return 6.25d;
    }

    @Override
    public int getFilterMeta() {
        return 0;
    }

    @Override
    protected Materials getStructurePipeMaterial() {
        return Materials.Bronze;
    }

    @Override
    public IStructureDefinition<MTEWaterPumpPrimitive> getStructureDefinition() {
        return STRUCTURE;
    }

    @Override
    public boolean checkRecipe(ItemStack stack) {
        super.checkRecipe(stack);
        if (!depleteInput(GTModHandler.getSteam(40))) return false;
        mMaxProgresstime = 10;
        mEUt = 0;
        return true;
    }

    @Override
    public boolean onRunningTick(ItemStack stack) {
        outputPumpedFluid();
        return true;
    }

    @Override
    public boolean addToStructure(TileEntity input, TileEntity pipe, TileEntity output, boolean doAdd) {
        if (input instanceof IGregTechTileEntity gtIn && gtIn.getMetaTileEntity() instanceof MTEHatchInput
            && output instanceof IGregTechTileEntity gtOut
            && gtOut.getMetaTileEntity() instanceof MTEHatchOutput
            && pipe instanceof IGregTechTileEntity gtPipe
            && gtPipe.getMetaTileEntity() instanceof MTEFluidPipe fluidPipe
            && fluidPipe.mMaterial == Materials.Bronze) {
            if (doAdd) {
                addToMachineList((IGregTechTileEntity) input, BlockCasingsIIS.pumpBodyTextureId(0));
                addToMachineList((IGregTechTileEntity) output, BlockCasingsIIS.pumpBodyTextureId(0));
            }
            return true;
        }
        return false;
    }

    @Override
    public ITexture getBaseTexture() {
        return TextureFactory.of(Textures.BlockIcons.MACHINE_CASING_PUMP_ULV);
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
        return (getBaseMetaTileEntity().isActive() ? 40 : 0) + " L/t";
    }

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        return new MultiblockTooltipBuilder().addMachineType("Water Pump")
            .addInfo("Controller Block for the Primitive Water Pump")
            .addInfo("Structure 2x2x1: controller, steam input hatch, bronze fluid pipe, water output hatch")
            .addInfo("Input side connects to a bronze pipe (up to 10) ending at a Primitive Pump Intake")
            .addInfo("Intake sits in the top water layer of a river, ocean, or swamp")
            .addInfo("River → water, ocean → salt water, swamp → dirty water")
            .addInfo("Must cover 128 surface water blocks in a radius of 16")
            .addInfo("Nearby pumps and clogging reduce efficiency; sneak-plunger clears clog")
            .addInfo("Uses 200 L of steam per second")
            .beginStructureBlock(3, 2, 1, false)
            .addController("Front left")
            .addInputHatch("ULV steam input", 1)
            .addOutputHatch("ULV only", 2)
            .addOtherStructurePart("Bronze Fluid Pipe", "Above controller")
            .addOtherStructurePart("Primitive Pump Intake", "Above energy/steam hatch")
            .toolTipFinisher();
    }
}
