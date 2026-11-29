package gregtech.common.tileentities.machines.multi;

import net.minecraft.block.Block;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;

import gregtech.GTMod;
import gregtech.api.GregTechAPI;
import gregtech.api.casing.Casings;
import gregtech.api.enums.Textures;
import gregtech.api.enums.TieredVariant;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.render.TextureFactory;
import gregtech.api.util.MultiblockTooltipBuilder;

/**
 * IIS Bronze Plated Blast Furnace — same primitive BF behaviour as
 * {@link MTEBrickedBlastFurnace}, but built from Bronze Plated Bricks.
 */
@IMetaTileEntity.SkipGenerateDescription
public class MTEBronzeBlastFurnace extends MTEBrickedBlastFurnace {

    public MTEBronzeBlastFurnace(int aID, String aName, String aNameRegional) {
        super(aID, aName, aNameRegional);
    }

    public MTEBronzeBlastFurnace(String aName) {
        super(aName);
    }

    @Override
    public MetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new MTEBronzeBlastFurnace(this.mName);
    }

    @Override
    protected Block getCasingBlock() {
        return GregTechAPI.sBlockCasings1;
    }

    @Override
    protected int getCasingMeta() {
        return 10;
    }

    @Override
    protected MultiblockTooltipBuilder createTooltipBuilder() {
        MultiblockTooltipBuilder builder = new MultiblockTooltipBuilder();
        builder.addMachineType(StatCollector.translateToLocal("gt.mbtt.machine_type.bronze_blast_furnace"))
            .addInfo(StatCollector.translateToLocal("gt.mbtt.info.bronze_blast_furnace.same_speed"))
            .addPollutionAmount(GTMod.proxy.mPollutionPrimitveBlastFurnacePerSecond)
            .beginStructureBlock(3, 4, 3, true)
            .addController(StatCollector.translateToLocal("gt.mbtt.structure.front_center"))
            .addCasing("32", Casings.BronzePlatedBricks.getLocalizedName(), false)
            .addAir(StatCollector.translateToLocal("gt.mbtt.structure.interior_and_top_center"))
            .addStructureInfo("")
            .addStructureFooter(StatCollector.translateToLocal("gt.mbtt.structure.wallshare_1"))
            .addStructureFooter(StatCollector.translateToLocal("gt.mbtt.structure.wallshare_2"))
            .toolTipFinisher();
        return builder;
    }

    @Override
    public ITexture[] getTexture(IGregTechTileEntity aBaseMetaTileEntity, ForgeDirection side, ForgeDirection aFacing,
        int colorIndex, boolean aActive, boolean redstoneLevel) {
        if (side != aFacing) {
            return new ITexture[] { getCasingTexture() };
        }
        if (aActive) {
            return new ITexture[] { getCasingTexture(),
                TextureFactory.of(Textures.BlockIcons.MACHINE_BRONZEBLASTFURNACE_ACTIVE), TextureFactory.builder()
                    .addIcon(Textures.BlockIcons.MACHINE_BRONZEBLASTFURNACE_ACTIVE_GLOW)
                    .glow()
                    .build() };
        }
        return new ITexture[] { getCasingTexture(), TextureFactory.of(Textures.BlockIcons.MACHINE_BRONZEBLASTFURNACE) };
    }

    @Override
    public ITexture getCasingTexture() {
        return TextureFactory.of(Textures.BlockIcons.MACHINE_BRONZEPLATEDBRICKS);
    }

    @Override
    public TieredVariant getTieredVariant() {
        return TieredVariant.BRONZE;
    }
}
