package gregtech.common.tileentities.machines.multi;

import static com.gtnewhorizon.structurelib.structure.StructureUtility.isAir;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.lazy;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlockAnyMeta;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofChain;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;

import net.minecraft.init.Blocks;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;

import com.gtnewhorizon.structurelib.structure.IStructureDefinition;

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
 * <p>
 * Owns a separate structure definition so StructureLib {@code lazy} caching cannot
 * make Bricked BF require bronze plated bricks (or vice versa).
 */
@IMetaTileEntity.SkipGenerateDescription
public class MTEBronzeBlastFurnace extends MTEBrickedBlastFurnace {

    private static final IStructureDefinition<MTEBrickedBlastFurnace> STRUCTURE_DEFINITION = IStructureDefinition
        .<MTEBrickedBlastFurnace>builder()
        .addShape(
            "main",
            transpose(
                new String[][] { { "ccc", "c-c", "ccc" }, { "ccc", "clc", "ccc" }, { "c~c", "clc", "ccc" },
                    { "ccc", "ccc", "ccc" }, }))
        .addElement('c', lazy(t -> ofBlock(GregTechAPI.sBlockCasings1, 10)))
        .addElement('l', ofChain(ofBlockAnyMeta(Blocks.lava, 1), ofBlockAnyMeta(Blocks.flowing_lava, 1), isAir()))
        .build();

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
    public IStructureDefinition<MTEBrickedBlastFurnace> getStructureDefinition() {
        return STRUCTURE_DEFINITION;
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
