package gregtech.common.iis;

import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofChain;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.onElementPass;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.InputHatch;
import static gregtech.api.enums.HatchElement.Maintenance;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.enums.HatchElement.OutputHatch;

import java.util.List;
import java.util.stream.Stream;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

import com.gtnewhorizon.structurelib.alignment.constructable.ISurvivalConstructable;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;

import gregtech.GTMod;
import gregtech.api.GregTechAPI;
import gregtech.api.casing.Casings;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.ICleanroom;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.ICasingTextureProvider;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.metatileentity.implementations.MTEBasicMachine;
import gregtech.api.metatileentity.implementations.MTEBasicMachineWithRecipe;
import gregtech.api.metatileentity.implementations.MTEExtendedPowerMultiBlockBase;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.recipe.check.SimpleCheckRecipeResult;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTRecipeConstants;
import gregtech.api.util.GTUtility;
import gregtech.api.util.MultiblockTooltipBuilder;

public class MTEAdvancedProcessingArray extends MTEExtendedPowerMultiBlockBase<MTEAdvancedProcessingArray>
    implements ICasingTextureProvider, ISurvivalConstructable {

    private static final int CASING_TEXTURE = Casings.RobustTungstenSteelMachineCasing.getTextureId();

    /**
     * Hollow 5×5×5 shell. Written as Y-layers (bottom→top) for {@code transpose}; controller at front-center of
     * the middle layer so construct offsets (2,2,0) match {@code ~}. Distinct hatch hint dots so BlockRenderer
     * lists each hatch/bus type and its tiers.
     */
    private static final IStructureDefinition<MTEAdvancedProcessingArray> STRUCTURE = StructureDefinition
        .<MTEAdvancedProcessingArray>builder()
        .addShape(
            "main",
            transpose(
                new String[][] {
                    // y=0 bottom
                    { "CCCCC", "CCCCC", "CCCCC", "CCCCC", "CCCCC" },
                    // y=1
                    { "CCCCC", "C---C", "C---C", "C---C", "CCCCC" },
                    // y=2 middle — controller on front (z=0)
                    { "CC~CC", "C---C", "C---C", "C---C", "CCCCC" },
                    // y=3
                    { "CCCCC", "C---C", "C---C", "C---C", "CCCCC" },
                    // y=4 top
                    { "CCCCC", "CCCCC", "CCCCC", "CCCCC", "CCCCC" }, }))
        .addElement(
            'C',
            ofChain(
                InputBus.newAny(CASING_TEXTURE, 1),
                OutputBus.newAny(CASING_TEXTURE, 2),
                InputHatch.newAny(CASING_TEXTURE, 3),
                OutputHatch.newAny(CASING_TEXTURE, 4),
                Energy.newAny(CASING_TEXTURE, 5),
                Maintenance.newAny(CASING_TEXTURE, 6),
                onElementPass(machine -> machine.casings++, ofBlock(GregTechAPI.sBlockCasings4, 0))))
        .build();

    private int casings;
    private boolean autocanning;

    public MTEAdvancedProcessingArray(int id, String name, String localName) {
        super(id, name, localName);
    }

    private MTEAdvancedProcessingArray(String name) {
        super(name);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tile) {
        return new MTEAdvancedProcessingArray(mName);
    }

    private MTEBasicMachine installedMachine() {
        ItemStack stack = getControllerSlot();
        if (stack == null || stack.stackSize <= 0
            || stack.getItem() != Item.getItemFromBlock(GregTechAPI.sBlockMachines)) return null;
        int id = stack.getItemDamage();
        if (id < 0 || id >= GregTechAPI.METATILEENTITIES.length) return null;
        var prototype = GregTechAPI.METATILEENTITIES[id];
        if (prototype instanceof MTEIISMachine machine && machine.getRecipeMap() == IISRecipeMaps.FILTER)
            return machine;
        if (!(prototype instanceof MTEBasicMachineWithRecipe machine)) return null;
        // A rock breaker needs neighboring blocks, rather than just a matching recipe.
        if (machine.getRecipeMap() == gregtech.api.recipe.RecipeMaps.rockBreakerFakeRecipes) return null;
        return machine;
    }

    @Override
    public RecipeMap<?> getRecipeMap() {
        MTEBasicMachine machine = installedMachine();
        return machine == null ? null : machine.getRecipeMap();
    }

    @Override
    protected boolean canUseControllerSlotForRecipe() {
        return false;
    }

    @Override
    protected ProcessingLogic createProcessingLogic() {
        return new ProcessingLogic() {

            @Override
            protected Stream<GTRecipe> findRecipeMatches(RecipeMap<?> map) {
                Stream<GTRecipe> normal = super.findRecipeMatches(map);
                if (!autocanning || map == null) return normal;
                return Stream.concat(
                    normal,
                    IISAutocanning.recipes(map)
                        .stream()
                        .filter(recipe -> recipe.isRecipeInputEqual(false, inputFluids, inputItems)));
            }

            @Override
            protected CheckRecipeResult validateRecipe(GTRecipe recipe) {
                MTEBasicMachine installed = installedMachine();
                if (installed == null || recipe.mEUt > GTValues.V[installed.mTier] * installed.mAmperage)
                    return CheckRecipeResultRegistry.NO_RECIPE;
                if (recipe.getMetadataOrDefault(GTRecipeConstants.COMPRESSION_TIER, 0) > 0
                    || recipe.getMetadataOrDefault(GTRecipeConstants.EXPLODE, false)
                    || recipe.getMetadataOrDefault(GTRecipeConstants.ON_FIRE, false))
                    return CheckRecipeResultRegistry.NO_RECIPE;
                if (GTMod.proxy.mLowGravProcessing && (recipe.mSpecialValue == -100 || recipe.mSpecialValue == -300)
                    && !MTEBasicMachine
                        .isValidForLowGravity(recipe, getBaseMetaTileEntity().getWorld().provider.dimensionId))
                    return SimpleCheckRecipeResult.ofFailure("low_gravity");
                if (recipe.mSpecialValue == -200 || recipe.mSpecialValue == -300) {
                    ICleanroom room = cleanroomReference.getCleanroom();
                    if (room == null || !room.isValidCleanroom() || room.getCleanness() <= 0)
                        return SimpleCheckRecipeResult.ofFailure("no_cleanroom");
                }
                return CheckRecipeResultRegistry.SUCCESSFUL;
            }

            @Override
            protected CheckRecipeResult applyRecipe(GTRecipe recipe, gregtech.api.util.ParallelHelper helper,
                gregtech.api.util.OverclockCalculator calculator, CheckRecipeResult result) {
                CheckRecipeResult applied = super.applyRecipe(recipe, helper, calculator, result);
                if (applied.wasSuccessful() && (recipe.mSpecialValue == -200 || recipe.mSpecialValue == -300)) {
                    ICleanroom room = cleanroomReference.getCleanroom();
                    int cleanness = room == null ? 0 : room.getCleanness();
                    for (int i = 0; i < outputItems.length; i++) {
                        if (getBaseMetaTileEntity().getRandomNumber(10000) >= cleanness) outputItems[i] = null;
                    }
                }
                return applied;
            }
        }.setMaxParallelSupplier(() -> installedMachine() == null ? 0 : Math.min(64, getControllerSlot().stackSize))
            .setEuModifierSupplier(
                () -> installedMachine() instanceof MTEBasicMachineWithRecipe machine
                    ? (double) machine.getMachineEUtMultiplier()
                    : 1.0)
            .noRecipeCaching();
    }

    @Override
    protected void setProcessingLogicPower(ProcessingLogic logic) {
        MTEBasicMachine machine = installedMachine();
        long voltage = machine == null ? 0 : Math.min(getMaxInputVoltage(), GTValues.V[machine.mTier]);
        long power = getAverageInputVoltage() * getMaxInputAmps();
        logic.setAvailableVoltage(voltage)
            .setAvailableAmperage(voltage == 0 ? 0 : power / voltage)
            .setAmperageOC(false);
    }

    @Override
    public IStructureDefinition<MTEAdvancedProcessingArray> getStructureDefinition() {
        return STRUCTURE;
    }

    @Override
    public void construct(ItemStack stack, boolean hintsOnly) {
        buildPiece("main", stack, hintsOnly, 2, 2, 0);
    }

    @Override
    public int survivalConstruct(ItemStack stack, int elementBudget, ISurvivalBuildEnvironment env) {
        if (mMachine) return -1;
        return survivalBuildPiece("main", stack, 2, 2, 0, elementBudget, env, false, true);
    }

    @Override
    public void checkMachine(IGregTechTileEntity tile, ItemStack stack, List<StructureError> errors) {
        casings = 0;
        if (!checkPiece("main", 2, 2, 0, errors)) return;
        checkCasingMin(errors, casings, 60);
        checkHasEnergyHatch(errors);
        checkHasMaintenanceHatch(errors);
        checkHasInputBus(errors);
        checkHasOutputBus(errors);
    }

    @Override
    public ITexture getCasingTexture() {
        return Casings.RobustTungstenSteelMachineCasing.getCasingTexture();
    }

    @Override
    public ITexture[] getTexture(IGregTechTileEntity tile, ForgeDirection side, ForgeDirection facing, int color,
        boolean active, boolean redstone) {
        if (side != facing) return new ITexture[] { getCasingTexture() };
        return new ITexture[] { getCasingTexture(),
            gregtech.api.render.TextureFactory.of(Textures.BlockIcons.OVERLAY_FRONT_VACUUM_FREEZER) };
    }

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        return new MultiblockTooltipBuilder().addMachineType("Advanced Processing Array")
            .addInfo("Place up to 64 identical standard single-block machines in the controller")
            .addInfo("Processes the installed machine's recipes in parallel, limited by supplied power")
            .addInfo("Sneak-right-click with a screwdriver to toggle fluid autocanning")
            .addInfo("Autocanning supports centrifuges, electrolyzers and mixers")
            .addInfo("Cleanroom recipes keep the current cleanroom requirements and failure chance")
            .beginStructureBlock(5, 5, 5, true)
            .addController("Front center")
            .addCasingInfoMin("Robust Tungstensteel Machine Casing", 60, false)
            .addAir("Interior")
            .addInputBus("Any casing", 1)
            .addOutputBus("Any casing", 2)
            .addInputHatch("Any casing", 3)
            .addOutputHatch("Any casing", 4)
            .addEnergyHatch("Any casing", 5)
            .addMaintenanceHatch("Any casing", 6)
            .toolTipFinisher();
    }

    @Override
    public void onScrewdriverRightClick(ForgeDirection side, EntityPlayer player, float x, float y, float z,
        ItemStack tool) {
        if (player.isSneaking()) {
            if (getBaseMetaTileEntity().isServerSide()) {
                autocanning = !autocanning;
                GTUtility.sendChatToPlayer(player, "Fluid autocanning: " + (autocanning ? "enabled" : "disabled"));
                markDirty();
            }
        } else super.onScrewdriverRightClick(side, player, x, y, z, tool);
    }

    @Override
    public void saveNBTData(NBTTagCompound nbt) {
        super.saveNBTData(nbt);
        nbt.setBoolean("iisAutocanning", autocanning);
    }

    @Override
    public void loadNBTData(NBTTagCompound nbt) {
        super.loadNBTData(nbt);
        autocanning = nbt.getBoolean("iisAutocanning");
    }

    @Override
    public boolean supportsInputSeparation() {
        return true;
    }

    @Override
    public boolean supportsVoidProtection() {
        return true;
    }

    @Override
    public boolean supportsBatchMode() {
        return true;
    }
}
