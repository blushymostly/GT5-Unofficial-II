package gregtech.common.iis;

import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static gregtech.api.util.GTStructureUtility.buildHatchAdder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenOcean;
import net.minecraft.world.biome.BiomeGenRiver;
import net.minecraft.world.biome.BiomeGenSwamp;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;

import com.gtnewhorizon.structurelib.StructureLibAPI;
import com.gtnewhorizon.structurelib.alignment.constructable.ISurvivalConstructable;
import com.gtnewhorizon.structurelib.alignment.enumerable.ExtendedFacing;
import com.gtnewhorizon.structurelib.structure.AutoPlaceEnvironment;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.IStructureElement;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;
import com.gtnewhorizon.structurelib.structure.StructureUtility;
import com.gtnewhorizon.structurelib.util.ItemStackPredicate;

import gregtech.api.GregTechAPI;
import gregtech.api.enums.HatchElement;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.interfaces.IHatchElement;
import gregtech.api.interfaces.IIconContainer;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEFluidPipe;
import gregtech.api.metatileentity.implementations.MTETooltipMultiBlockBase;
import gregtech.api.render.TextureFactory;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.common.blocks.ItemMachines;

@IMetaTileEntity.SkipGenerateDescription
public abstract class MTEWaterPumpBase extends MTETooltipMultiBlockBase implements ISurvivalConstructable {

    public static final Map<Integer, Map<Long, MTEWaterPumpBase>> mPumps = new HashMap<>();

    public final List<MTEWaterPumpBase> mConnectedPumps = new ArrayList<>(2);
    protected final List<MTEFluidPipe> mPipes = new ArrayList<>();
    protected MTEFluidPipe mPipe;
    public double mPumpingEfficiency;
    public double mEfficiencyRate = 1d;
    protected int mWorkCycles;
    public int mWaterSurface;
    public ForgeDirection mMainFacing = ForgeDirection.NORTH;
    protected int mFilledPipes;
    protected boolean mRiver;
    protected boolean mOcean;
    protected boolean mSwamp;
    protected int mHeadX;
    protected int mHeadY = -1;
    protected int mHeadZ;
    protected double waterToOutput;

    public MTEWaterPumpBase(int id, String name, String localName) {
        super(id, name, localName);
    }

    public MTEWaterPumpBase(String name) {
        super(name);
    }

    public abstract int getRadius();

    public abstract int getSurfaceBlocksCount();

    public abstract int getPipeLength();

    public abstract double getOutputRate();

    /** Meta on {@link GregTechAPI#sBlockCasingsIIS} for this pump's intake. */
    public abstract int getFilterMeta();

    public abstract ITexture getBaseTexture();

    public abstract IIconContainer getInputFacing();

    public abstract IIconContainer[] getFacings();

    protected abstract String getConsumptionDescription();

    /** Material of the fluid pipe above the controller (preview + structure check). */
    protected abstract Materials getStructurePipeMaterial();

    /**
     * Compact StructureLib / BlockRenderer preview (runtime still uses {@link #checkMachine}).
     * Hatch adders match Distillation Tower dedicated slots: {@code atLeast(...).hint(n).build()} with no
     * exclusive {@code newAny} chain. Pipe and intake use explicit {@code getBlocksToPlace} stacks.
     */
    protected static <T extends MTEWaterPumpBase> IStructureDefinition<T> buildControllerCubeStructure(Class<T> type,
        IHatchElement<? super T> powerHatch, int casingTextureId) {
        return StructureDefinition.<T>builder()
            .addShape("main", transpose(new String[][] { { "PIO" }, { "~H-" } }))
            .addElement(
                'H',
                buildHatchAdder(type).atLeast(powerHatch)
                    .casingIndex(casingTextureId)
                    .hint(1)
                    .hatchItemFilterAnd(t -> stack -> matchesPumpHatchTier(t, stack))
                    .build())
            .addElement(
                'O',
                buildHatchAdder(type).atLeast(HatchElement.OutputHatch)
                    .casingIndex(casingTextureId)
                    .hint(2)
                    .hatchItemFilterAnd(t -> stack -> matchesPumpHatchTier(t, stack))
                    .build())
            .addElement('P', ofFluidPipe(T::getStructurePipeMaterial))
            .addElement('I', ofIntakeCasing(T::getFilterMeta))
            .build();
    }

    /** Primitive = ULV (tier 0); electric pumps use {@link MTEWaterPumpElectric#getTier()}. */
    protected int getPreviewHatchTier() {
        return 0;
    }

    private static boolean matchesPumpHatchTier(MTEWaterPumpBase pump, ItemStack stack) {
        if (!(ItemMachines
            .getMetaTileEntity(stack) instanceof gregtech.api.metatileentity.implementations.MTEHatch hatch)) {
            return false;
        }
        return hatch.mTier == pump.getPreviewHatchTier();
    }

    protected static <T extends MTEWaterPumpBase> IStructureElement<T> ofIntakeCasing(
        java.util.function.ToIntFunction<T> filterMeta) {
        return new IStructureElement<>() {

            private ItemStack stackFor(T t) {
                return new ItemStack(GregTechAPI.sBlockCasingsIIS, 1, filterMeta.applyAsInt(t));
            }

            @Override
            public boolean check(T t, World world, int x, int y, int z) {
                return world.getBlock(x, y, z) == GregTechAPI.sBlockCasingsIIS
                    && world.getBlockMetadata(x, y, z) == filterMeta.applyAsInt(t);
            }

            @Override
            public boolean spawnHint(T t, World world, int x, int y, int z, ItemStack trigger) {
                StructureLibAPI.hintParticle(world, x, y, z, GregTechAPI.sBlockCasingsIIS, filterMeta.applyAsInt(t));
                return true;
            }

            @Override
            public boolean placeBlock(T t, World world, int x, int y, int z, ItemStack trigger) {
                return world.setBlock(x, y, z, GregTechAPI.sBlockCasingsIIS, filterMeta.applyAsInt(t), 2);
            }

            @Override
            public BlocksToPlace getBlocksToPlace(T t, World world, int x, int y, int z, ItemStack trigger,
                AutoPlaceEnvironment env) {
                return BlocksToPlace.create(stackFor(t));
            }

            @Override
            public PlaceResult survivalPlaceBlock(T t, World world, int x, int y, int z, ItemStack trigger,
                AutoPlaceEnvironment env) {
                if (check(t, world, x, y, z)) return PlaceResult.SKIP;
                if (!StructureLibAPI.isBlockTriviallyReplaceable(world, x, y, z, env.getActor())) {
                    return PlaceResult.REJECT;
                }
                return StructureUtility.survivalPlaceBlock(
                    stackFor(t),
                    ItemStackPredicate.NBTMode.EXACT,
                    null,
                    true,
                    world,
                    x,
                    y,
                    z,
                    env.getSource(),
                    env.getActor(),
                    env.getChatter());
            }
        };
    }

    /** Non-caching pipe element so Electric tiers keep their own pipe material in previews. */
    protected static <T extends MTEWaterPumpBase> IStructureElement<T> ofFluidPipe(Function<T, Materials> material) {
        return new IStructureElement<>() {

            private ItemStack stackFor(T t) {
                Materials mat = material.apply(t);
                return mat == null ? null : GTOreDictUnificator.get(OrePrefixes.pipeMedium, mat, 1);
            }

            @Override
            public boolean check(T t, World world, int x, int y, int z) {
                TileEntity te = world.getTileEntity(x, y, z);
                if (!(te instanceof IGregTechTileEntity gt) || !(gt.getMetaTileEntity() instanceof MTEFluidPipe pipe)) {
                    return false;
                }
                Materials mat = material.apply(t);
                return mat != null && pipe.mMaterial == mat;
            }

            @Override
            public boolean spawnHint(T t, World world, int x, int y, int z, ItemStack trigger) {
                StructureLibAPI.hintParticle(world, x, y, z, GregTechAPI.sBlockMachines, 0);
                return true;
            }

            @Override
            public boolean placeBlock(T t, World world, int x, int y, int z, ItemStack trigger) {
                ItemStack stack = stackFor(t);
                if (stack == null || !(stack.getItem() instanceof ItemMachines item)) return false;
                return item.placeBlockAt(stack, null, world, x, y, z, ForgeDirection.UP.ordinal(), 0.5f, 0.5f, 0.5f, 0);
            }

            @Override
            public BlocksToPlace getBlocksToPlace(T t, World world, int x, int y, int z, ItemStack trigger,
                AutoPlaceEnvironment env) {
                ItemStack stack = stackFor(t);
                return stack == null ? BlocksToPlace.createEmpty() : BlocksToPlace.create(stack);
            }

            @Override
            public PlaceResult survivalPlaceBlock(T t, World world, int x, int y, int z, ItemStack trigger,
                AutoPlaceEnvironment env) {
                if (check(t, world, x, y, z)) return PlaceResult.SKIP;
                if (!StructureLibAPI.isBlockTriviallyReplaceable(world, x, y, z, env.getActor())) {
                    return PlaceResult.REJECT;
                }
                ItemStack stack = stackFor(t);
                if (stack == null) return PlaceResult.REJECT;
                return StructureUtility.survivalPlaceBlock(
                    stack,
                    ItemStackPredicate.NBTMode.EXACT,
                    null,
                    false,
                    world,
                    x,
                    y,
                    z,
                    env.getSource(),
                    env.getActor(),
                    env.getChatter());
            }
        };
    }

    @Override
    public abstract IStructureDefinition<? extends MTEWaterPumpBase> getStructureDefinition();

    @Override
    public String[] getStructureDescription(ItemStack stackSize) {
        return getTooltip().getStructureHint();
    }

    private ExtendedFacing structureFacing() {
        return ExtendedFacing.of(getBaseMetaTileEntity().getFrontFacing());
    }

    @Override
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void construct(ItemStack stackSize, boolean hintsOnly) {
        IStructureDefinition def = getStructureDefinition();
        def.buildOrHints(
            this,
            stackSize,
            "main",
            getBaseMetaTileEntity().getWorld(),
            structureFacing(),
            getBaseMetaTileEntity().getXCoord(),
            getBaseMetaTileEntity().getYCoord(),
            getBaseMetaTileEntity().getZCoord(),
            0,
            1,
            0,
            hintsOnly);
    }

    @Override
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public int survivalConstruct(ItemStack stackSize, int elementBudget, ISurvivalBuildEnvironment env) {
        if (mMachine) return -1;
        IStructureDefinition def = getStructureDefinition();
        return def.survivalBuild(
            this,
            stackSize,
            "main",
            getBaseMetaTileEntity().getWorld(),
            structureFacing(),
            getBaseMetaTileEntity().getXCoord(),
            getBaseMetaTileEntity().getYCoord(),
            getBaseMetaTileEntity().getZCoord(),
            0,
            1,
            0,
            elementBudget,
            env,
            false);
    }

    @Override
    public boolean checkRecipe(ItemStack stack) {
        mScrewdriver = mWrench = mCrowbar = mHardHammer = mSoftMallet = mSolderingTool = true;
        mEfficiencyIncrease = 10000;
        return false;
    }

    @Override
    public void loadNBTData(NBTTagCompound nbt) {
        int facing = nbt.getInteger("mMainF");
        mMainFacing = ForgeDirection.getOrientation(facing);
        if (mMainFacing == ForgeDirection.UNKNOWN || mMainFacing == ForgeDirection.UP
            || mMainFacing == ForgeDirection.DOWN) {
            mMainFacing = ForgeDirection.NORTH;
        }
        mEfficiencyRate = nbt.getDouble("mEffRate");
        if (mEfficiencyRate < 0.0000001d) mEfficiencyRate = 1d;
        mWorkCycles = nbt.getInteger("mCycles");
        super.loadNBTData(nbt);
    }

    @Override
    public void saveNBTData(NBTTagCompound nbt) {
        nbt.setInteger("mMainF", mMainFacing.ordinal());
        nbt.setDouble("mEffRate", mEfficiencyRate);
        nbt.setInteger("mCycles", mWorkCycles);
        super.saveNBTData(nbt);
    }

    @Override
    protected void outputAfterRecipe() {
        if (++mWorkCycles >= 16800) {
            mWorkCycles = 0;
            mEfficiencyRate *= 0.99d;
        }
    }

    @Override
    public boolean onRunningTick(ItemStack stack) {
        if (!super.onRunningTick(stack)) return false;
        outputPumpedFluid();
        return true;
    }

    protected void outputPumpedFluid() {
        double tOut = getOutputRate() * (mPumpingEfficiency / 10000) + waterToOutput;
        tOut *= mEfficiencyRate;
        int rOut = (int) tOut;
        waterToOutput = tOut - rOut;
        if (rOut <= 0) return;
        if (mRiver) {
            addOutput(GTModHandler.getWater(rOut));
        } else if (mOcean) {
            addOutput(Materials.SaltWater.getFluid(rOut));
        } else if (mSwamp) {
            addOutput(IISContent.dirtyWater(rOut));
        }
    }

    public boolean checkBiome(BiomeGenBase biome) {
        if (biome instanceof BiomeGenRiver && mRiver) return true;
        if (biome instanceof BiomeGenOcean && mOcean) return true;
        return biome instanceof BiomeGenSwamp && mSwamp;
    }

    @Override
    public boolean addOutput(FluidStack liquid) {
        if (liquid == null || liquid.amount <= 0) return false;
        FluidStack remaining = liquid.copy();
        while (mFilledPipes < mPipes.size() && remaining.amount > 0) {
            MTEFluidPipe pipe = mPipes.get(mFilledPipes);
            int consumed = pipe.fill_default(ForgeDirection.DOWN, remaining, true);
            if (consumed <= 0) {
                mFilledPipes++;
            } else {
                remaining.amount -= consumed;
            }
        }
        if (mFilledPipes >= mPipes.size() && mPipe != null && remaining.amount > 0) {
            int consumed = mPipe.fill_default(ForgeDirection.DOWN, remaining, true);
            if (consumed <= 0) mFilledPipes++;
            else remaining.amount -= consumed;
        }
        if (remaining.amount <= 0) return true;
        return super.addOutput(remaining);
    }

    public boolean constructStructure(ForgeDirection dir) {
        IGregTechTileEntity base = getBaseMetaTileEntity();
        TileEntity input = base.getTileEntityAtSide(dir);
        TileEntity pipe = base.getTileEntityAtSide(ForgeDirection.UP);
        TileEntity output = base.getTileEntityOffset(dir.offsetX, 1, dir.offsetZ);
        if (!addToStructure(input, pipe, output, false)) return false;
        return addToStructure(input, pipe, output, true);
    }

    public abstract boolean addToStructure(TileEntity input, TileEntity pipe, TileEntity output, boolean doAdd);

    @Override
    public void clearHatches() {
        clearPumpStructureFlags();
        unregisterPumpHead();
        for (MTEWaterPumpBase pump : mConnectedPumps) {
            pump.onRemoved(this);
        }
        mConnectedPumps.clear();
        mPipes.clear();
        mPipe = null;
        mFilledPipes = 0;
        mRiver = mOcean = mSwamp = false;
        mWaterSurface = 0;
        mPumpingEfficiency = 0;
        super.clearHatches();
    }

    private void clearPumpStructureFlags() {
        for (MTEFluidPipe pipe : mPipes) {
            if (pipe != null) pipe.mPumpStructurePart = false;
        }
        if (mPipe != null) mPipe.mPumpStructurePart = false;
    }

    private void unregisterPumpHead() {
        IGregTechTileEntity base = getBaseMetaTileEntity();
        if (base == null || base.getWorld() == null) return;
        Map<Long, MTEWaterPumpBase> dim = mPumps.get(base.getWorld().provider.dimensionId);
        if (dim != null) dim.remove(getCoordID(getHeadX(), getHeadZ()));
    }

    @Override
    public boolean checkMachine(IGregTechTileEntity base, ItemStack stack) {
        mScrewdriver = mWrench = mCrowbar = mHardHammer = mSoftMallet = mSolderingTool = true;

        ForgeDirection structureDir = ForgeDirection.UNKNOWN;
        for (ForgeDirection dir : new ForgeDirection[] { ForgeDirection.NORTH, ForgeDirection.SOUTH,
            ForgeDirection.WEST, ForgeDirection.EAST }) {
            if (dir == base.getFrontFacing()) continue;
            if (constructStructure(dir)) {
                structureDir = dir;
                break;
            }
        }
        if (structureDir == ForgeDirection.UNKNOWN || structureDir == mMainFacing
            || base.getFrontFacing() == mMainFacing) {
            return false;
        }

        TileEntity pipeTile = base.getTileEntityAtSide(ForgeDirection.UP);
        if (!(pipeTile instanceof IGregTechTileEntity gtPipe)
            || !(gtPipe.getMetaTileEntity() instanceof MTEFluidPipe qPipe)) {
            return false;
        }
        qPipe.mPumpStructurePart = true;
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            qPipe.disconnect(side);
        }
        qPipe.connect(ForgeDirection.DOWN);
        qPipe.connect(structureDir);
        mPipe = qPipe;

        mPipes.clear();
        TileEntity mainPipeTile = base.getTileEntityAtSide(mMainFacing);
        MTEFluidPipe headPipe = null;
        if (mainPipeTile instanceof IGregTechTileEntity gt && gt.getMetaTileEntity() instanceof MTEFluidPipe candidate
            && candidate.isConnectedAtSide(mMainFacing.getOpposite())) {
            headPipe = candidate;
        }
        if (headPipe == null) return false;
        if (!checkHead(mPipes, 0, headPipe, mMainFacing)) return false;
        for (MTEFluidPipe pipe : mPipes) {
            pipe.mPumpStructurePart = true;
        }

        int aX = getHeadX();
        int aZ = getHeadZ();
        BiomeGenBase biome = base.getWorld()
            .getBiomeGenForCoords(aX, aZ);
        mRiver = biome instanceof BiomeGenRiver;
        mOcean = biome instanceof BiomeGenOcean;
        mSwamp = biome instanceof BiomeGenSwamp;
        if (!mRiver && !mOcean && !mSwamp) return false;

        mConnectedPumps.clear();
        ArrayList<MTEWaterPumpBase> affected = new ArrayList<>();
        mWaterSurface = 0;
        mPumps.computeIfAbsent(base.getWorld().provider.dimensionId, k -> new HashMap<>());
        fillList(affected, new HashSet<>(), getHeadX(), getHeadZ(), 0);
        for (MTEWaterPumpBase p : affected) {
            if (Math.abs(getHeadX() - p.getHeadX()) <= 4 && Math.abs(getHeadZ() - p.getHeadZ()) <= 4) {
                return false;
            }
        }
        for (MTEWaterPumpBase pump : affected) {
            pump.onAdded(this);
        }
        mPumps.get(base.getWorld().provider.dimensionId)
            .put(getCoordID(aX, aZ), this);
        mConnectedPumps.addAll(affected);
        recalculateEfficiency();
        return true;
    }

    public boolean checkHead(List<MTEFluidPipe> pipes, int depth, MTEFluidPipe current, ForgeDirection fromSide) {
        if (depth > getPipeLength()) return false;
        if (current.mCapacity < getOutputRate()) return false;

        ForgeDirection back = fromSide.getOpposite();
        ForgeDirection nextSide = ForgeDirection.UNKNOWN;
        int connections = 0;
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            if (current.isConnectedAtSide(side)) {
                if (side != back) nextSide = side;
                connections++;
            }
        }
        if (connections > 2) return false;

        if (nextSide != ForgeDirection.UNKNOWN) {
            TileEntity next = current.getBaseMetaTileEntity()
                .getTileEntityAtSide(nextSide);
            if (next instanceof IGregTechTileEntity gt && gt.getMetaTileEntity() instanceof MTEFluidPipe nextPipe) {
                if (checkHead(pipes, depth + 1, nextPipe, nextSide)) {
                    pipes.add(current);
                    return true;
                }
                current.mPumpStructurePart = false;
            }
        }

        int occurrences = 0;
        ForgeDirection filterSide = ForgeDirection.UNKNOWN;
        IGregTechTileEntity pipeBase = current.getBaseMetaTileEntity();
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            if (pipeBase.getBlockAtSide(side) == GregTechAPI.sBlockCasingsIIS
                && pipeBase.getMetaIDAtSide(side) == getFilterMeta()) {
                occurrences++;
                filterSide = side;
            }
        }
        if (occurrences == 1) {
            mHeadX = pipeBase.getOffsetX(filterSide, 1);
            mHeadY = pipeBase.getOffsetY(filterSide, 1);
            mHeadZ = pipeBase.getOffsetZ(filterSide, 1);
            pipes.add(current);
            current.mPumpStructurePart = true;
            current.connect(filterSide);
            return true;
        }
        return false;
    }

    @Override
    public int getCapacity() {
        return 1;
    }

    @Override
    public FluidTankInfo[] getTankInfo(ForgeDirection side) {
        if (side != getBaseMetaTileEntity().getFrontFacing() && (side == mMainFacing || side == ForgeDirection.UP)) {
            return super.getTankInfo(side);
        }
        return new FluidTankInfo[0];
    }

    public void fillList(ArrayList<MTEWaterPumpBase> affected, HashSet<Long> passed, int x, int z, int depth) {
        if (Math.abs(getHeadX() - x) > getRadius() || Math.abs(getHeadZ() - z) > getRadius() || depth > 128) return;
        long position = getCoordID(x, z);
        World world = getBaseMetaTileEntity().getWorld();
        if (depth != 0 && (passed.contains(position) || !checkBiome(world.getBiomeGenForCoords(x, z))
            || ((world.getBlock(x, getHeadY(), z) != Blocks.water)
                && !(world.getBlock(x, getHeadY(), z) == GregTechAPI.sBlockCasingsIIS
                    && world.getBlockMetadata(x, getHeadY(), z) <= 5)))) {
            return;
        }
        mWaterSurface++;
        passed.add(position);
        depth++;
        MTEWaterPumpBase other = mPumps.get(world.provider.dimensionId)
            .get(position);
        if (other != null && other != this) affected.add(other);
        fillList(affected, passed, x + 1, z, depth);
        fillList(affected, passed, x, z + 1, depth);
        fillList(affected, passed, x - 1, z, depth);
        fillList(affected, passed, x, z - 1, depth);
    }

    @Override
    public void onRemoval() {
        clearPumpStructureFlags();
        unregisterPumpHead();
        for (MTEWaterPumpBase pump : mConnectedPumps) {
            pump.onRemoved(this);
        }
        mConnectedPumps.clear();
        super.onRemoval();
    }

    @Override
    public void onUnload() {
        if (getBaseMetaTileEntity() != null && getBaseMetaTileEntity().isServerSide()) {
            clearPumpStructureFlags();
            unregisterPumpHead();
            for (MTEWaterPumpBase pump : new ArrayList<>(mConnectedPumps)) {
                pump.onRemoved(this);
            }
            mConnectedPumps.clear();
        }
        super.onUnload();
    }

    @Override
    public boolean onWrenchRightClick(ForgeDirection side, ForgeDirection wrenchingSide, EntityPlayer player, float x,
        float y, float z, ItemStack tool) {
        if (!player.isSneaking()) {
            if (wrenchingSide.ordinal() > 1 && getBaseMetaTileEntity().isServerSide()) {
                mMainFacing = wrenchingSide;
                getBaseMetaTileEntity().sendBlockEvent(
                    gregtech.api.metatileentity.GregTechTileClientEvents.CHANGE_CUSTOM_DATA,
                    (byte) mMainFacing.ordinal());
                GregTechAPI.causeMachineUpdate(
                    getBaseMetaTileEntity().getWorld(),
                    getBaseMetaTileEntity().getXCoord(),
                    getBaseMetaTileEntity().getYCoord(),
                    getBaseMetaTileEntity().getZCoord());
                return true;
            }
        } else if (getBaseMetaTileEntity().isValidFacing(wrenchingSide)) {
            getBaseMetaTileEntity().setFrontFacing(wrenchingSide);
            return true;
        }
        return false;
    }

    @Override
    public void onValueUpdate(byte value) {
        ForgeDirection facing = ForgeDirection.getOrientation(value);
        if (facing != mMainFacing && facing != ForgeDirection.UNKNOWN) {
            mMainFacing = facing;
        }
    }

    @Override
    public byte getUpdateData() {
        return (byte) mMainFacing.ordinal();
    }

    @Override
    public ITexture[] getTexture(IGregTechTileEntity base, ForgeDirection side, ForgeDirection facing, int color,
        boolean active, boolean redstone) {
        if (side == facing) {
            return new ITexture[] { getBaseTexture(), TextureFactory.of(getFacings()[active ? 0 : 1]) };
        }
        if (side == mMainFacing) {
            return new ITexture[] { getBaseTexture(), TextureFactory.of(getInputFacing()) };
        }
        return new ITexture[] { getBaseTexture() };
    }

    @Override
    public boolean isCorrectMachinePart(ItemStack stack) {
        return true;
    }

    @Override
    public boolean isFacingValid(ForgeDirection facing) {
        return facing != null && facing.ordinal() > 1;
    }

    @Override
    public int getMaxEfficiency(ItemStack stack) {
        return 10000;
    }

    @Override
    public int getPollutionPerTick(ItemStack stack) {
        return 0;
    }

    @Override
    public int getDamageToComponent(ItemStack stack) {
        return 0;
    }

    @Override
    public boolean explodesOnComponentBreak(ItemStack stack) {
        return false;
    }

    @Override
    public long maxEUStore() {
        return 0;
    }

    @Override
    public void onServerStart() {
        mPumps.clear();
    }

    public int getHeadX() {
        return mHeadX;
    }

    public int getHeadY() {
        return mHeadY;
    }

    public int getHeadZ() {
        return mHeadZ;
    }

    public boolean onAdded(MTEWaterPumpBase newPump) {
        if (mConnectedPumps.contains(newPump) && newPump.getBaseMetaTileEntity() != null
            && !newPump.getBaseMetaTileEntity()
                .isDead()) {
            return false;
        }
        mConnectedPumps.add(newPump);
        recalculateEfficiency();
        return true;
    }

    public void onRemoved(MTEWaterPumpBase pump) {
        mConnectedPumps.remove(pump);
        recalculateEfficiency();
    }

    public void recalculateEfficiency() {
        mPumpingEfficiency = 10000d;
        if (!mConnectedPumps.isEmpty()) {
            mPumpingEfficiency *= 1d / (mConnectedPumps.size() + 1);
        }
        if (mWaterSurface < getSurfaceBlocksCount()) {
            mPumpingEfficiency *= ((double) mWaterSurface) / getSurfaceBlocksCount();
        }
    }

    @Override
    public String[] getInfoData() {
        return new String[] { "Progress: ", (mProgresstime / 20) + " secs", "Efficiency: ",
            (int) (mPumpingEfficiency / 100.0F) + "." + ((int) mPumpingEfficiency) % 100 + "%", "Intake efficiency: ",
            (int) (mEfficiencyRate * 100) + "." + ((int) (mEfficiencyRate * 1000)) % 100 + "%",
            "Water surface covered: ",
            (Math.min(getSurfaceBlocksCount(), mWaterSurface)) + "/" + getSurfaceBlocksCount() + " blocks", "Pumps: ",
            (int) (getOutputRate() * (mPumpingEfficiency / 10000) + waterToOutput) + "L of Water", "Uses: ",
            getConsumptionDescription() };
    }

    protected long getCoordID(int x, int z) {
        return ((long) x << 32) | (((long) z) & 0xFFFFFFFFL);
    }

    /** Resets clogging efficiency (plunger sneak). */
    public void clearIntakeClog() {
        mEfficiencyRate = 1d;
    }
}
