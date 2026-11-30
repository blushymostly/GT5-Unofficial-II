package gregtech.test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fluids.FluidStack;

import org.junit.jupiter.api.Test;

import gregtech.api.GregTechAPI;
import gregtech.api.enums.Materials;
import gregtech.api.enums.MetaTileEntityIDs;
import gregtech.api.items.MetaGeneratedTool;
import gregtech.api.metatileentity.BaseMetaTileEntity;
import gregtech.api.objects.GTUOFluid;
import gregtech.api.util.GTChunkAssociatedData;
import gregtech.api.util.GTUtility;
import gregtech.common.UndergroundOil;
import gregtech.common.blocks.TileEntityOres;
import gregtech.common.iis.IISContent;
import gregtech.common.iis.MTEPrimitiveMiningMachine;
import gregtech.common.iis.MTEWell;
import gregtech.common.items.IDMetaTool01;
import gregtech.common.items.MetaGeneratedTool01;

public class IISPrimitiveMachinesTest {

    @Test
    void primitiveMachinesAndDrillHaveSurvivalRecipes() {
        for (ItemStack stack : new ItemStack[] { IISContent.mineDigger, IISContent.miner, IISContent.well, drill() }) {
            assertTrue(
                CraftingManager.getInstance()
                    .getRecipeList()
                    .stream()
                    .anyMatch(recipe -> GTUtility.areStacksEqual(stack, recipe.getRecipeOutput())),
                stack.getDisplayName());
        }
    }

    @Test
    void diggerMinesStoneAndInstallsASupportedLadder() {
        try (Fixture fixture = new Fixture(true)) {
            fixture.world.setBlock(fixture.x, 99, fixture.z, Blocks.stone);
            fixture.world.setBlock(fixture.x, 99, fixture.z + 1, Blocks.stone);
            fixture.run(10);
            assertEquals(Blocks.ladder, fixture.world.getBlock(fixture.x, 99, fixture.z));
            Blocks.ladder.onNeighborBlockChange(fixture.world, fixture.x, 99, fixture.z, Blocks.stone);
            assertEquals(Blocks.ladder, fixture.world.getBlock(fixture.x, 99, fixture.z));
            assertEquals(31, fixture.machine.getStackInSlot(fixture.machine.getInputSlot() + 1).stackSize);
            assertEquals(32, fixture.machine.getStackInSlot(fixture.machine.getInputSlot() + 2).stackSize);
            assertEquals(
                63,
                fixture.state()
                    .getInteger("iisMuscle"));
            assertEquals(
                98,
                fixture.state()
                    .getInteger("iisDepth"));
            assertNotNull(fixture.machine.getStackInSlot(fixture.machine.getOutputSlot()));
            assertTrue(
                MetaGeneratedTool.getToolDamage(fixture.machine.getStackInSlot(fixture.machine.getInputSlot())) > 0);
        }
    }

    @Test
    void diggerBackfillsAnEmptyShaftDuringRecovery() {
        try (Fixture fixture = new Fixture(true)) {
            NBTTagCompound state = fixture.state();
            state.setInteger("iisDepth", 98);
            fixture.machine.loadNBTData(state);
            fixture.machine.setInventorySlotContents(fixture.machine.getInputSlot(), null);
            fixture.machine.setInventorySlotContents(fixture.machine.getInputSlot() + 1, null);
            fixture.run(5);
            assertEquals(Blocks.cobblestone, fixture.world.getBlock(fixture.x, 99, fixture.z));
            assertEquals(31, fixture.machine.getStackInSlot(fixture.machine.getInputSlot() + 2).stackSize);
        }
    }

    @Test
    void protectionDenialPreservesBlocksAndResources() {
        try (Fixture fixture = new Fixture(true)) {
            fixture.world.setBlock(fixture.x, 99, fixture.z, Blocks.stone);
            fixture.world.setBlock(fixture.x, 99, fixture.z + 1, Blocks.stone);
            Object protection = new Protection(fixture.x, fixture.z);
            MinecraftForge.EVENT_BUS.register(protection);
            try {
                fixture.run(10);
                assertEquals(Blocks.stone, fixture.world.getBlock(fixture.x, 99, fixture.z));
                assertEquals(
                    64,
                    fixture.state()
                        .getInteger("iisMuscle"));
                assertEquals(32, fixture.machine.getStackInSlot(fixture.machine.getInputSlot() + 1).stackSize);
            } finally {
                MinecraftForge.EVENT_BUS.unregister(protection);
            }
        }
    }

    @Test
    void wellOnlyExtractsWaterOrOilAndStopsWhenFull() throws Exception {
        WorldServer world = MinecraftServer.getServer()
            .worldServerForDimension(0);
        var tile = tile(MetaTileEntityIDs.IIS_Well.ID, world, 3200, 100, 3200);
        var well = (MTEWell) tile.getMetaTileEntity();
        var storageField = UndergroundOil.class.getDeclaredField("STORAGE");
        storageField.setAccessible(true);
        var storage = (GTChunkAssociatedData<?>) storageField.get(null);
        Object previous = storage.get(tile);
        var setter = java.util.Arrays.stream(GTChunkAssociatedData.class.getDeclaredMethods())
            .filter(
                method -> method.getName()
                    .equals("set"))
            .findFirst()
            .orElseThrow();
        setter.setAccessible(true);
        var chunkType = previous.getClass();
        var constructor = chunkType.getDeclaredConstructor(int.class, GTUOFluid.class, String.class);
        constructor.setAccessible(true);
        try {
            for (FluidStack fluid : new FluidStack[] { Materials.Water.getFluid(1), Materials.Oil.getFluid(1),
                Materials.Lava.getFluid(1) }) {
                var vein = new GTUOFluid(new ConfigCategory("iisPrimitiveTest"));
                vein.Registry = fluid.getFluid()
                    .getName();
                setter.invoke(storage, world, 200, 200, constructor.newInstance(500000, vein, "iis-test"));
                well.mFluid = null;
                well.onPostTick(tile, 60);
                if (fluid.isFluidEqual(Materials.Lava.getFluid(1))) {
                    assertNull(well.mFluid);
                    assertEquals(100, UndergroundOil.undergroundOilReadInformation(tile).amount);
                } else {
                    assertNotNull(well.mFluid);
                    assertTrue(well.mFluid.isFluidEqual(fluid));
                    assertEquals(100, well.mFluid.amount);
                    well.mFluid.amount = 1000;
                    int remaining = UndergroundOil.undergroundOilReadInformation(tile).amount;
                    well.onPostTick(tile, 120);
                    assertEquals(remaining, UndergroundOil.undergroundOilReadInformation(tile).amount);
                    NBTTagCompound saved = new NBTTagCompound();
                    well.saveNBTData(saved);
                    well.mFluid = null;
                    well.loadNBTData(saved);
                    assertEquals(1000, well.mFluid.amount);
                    assertTrue(well.mFluid.isFluidEqual(fluid));
                }
            }
        } finally {
            setter.invoke(storage, world, 200, 200, previous);
        }
    }

    @Test
    void diggerCrossesAnAirPocketAndBuildsLadderSupport() {
        try (Fixture fixture = new Fixture(true)) {
            fixture.run(10);
            assertEquals(Blocks.ladder, fixture.world.getBlock(fixture.x, 99, fixture.z));
            assertEquals(Blocks.cobblestone, fixture.world.getBlock(fixture.x, 99, fixture.z + 1));
            assertEquals(31, fixture.machine.getStackInSlot(fixture.machine.getInputSlot() + 2).stackSize);
        }
    }

    @Test
    void fullOutputsDoNotConsumeInputsOrChangeTheWorld() {
        try (Fixture fixture = new Fixture(true)) {
            fixture.world.setBlock(fixture.x, 99, fixture.z, Blocks.stone);
            fixture.world.setBlock(fixture.x, 99, fixture.z + 1, Blocks.stone);
            for (int i = 0; i < 24; i++) fixture.machine
                .setInventorySlotContents(fixture.machine.getOutputSlot() + i, new ItemStack(Items.apple, 64));
            fixture.run(10);
            assertEquals(Blocks.stone, fixture.world.getBlock(fixture.x, 99, fixture.z));
            assertEquals(32, fixture.machine.getStackInSlot(fixture.machine.getInputSlot() + 1).stackSize);
            assertEquals(
                64,
                fixture.state()
                    .getInteger("iisMuscle"));
        }
    }

    @Test
    void smallOreMinerExtractsAndBackfillsOre() {
        try (Fixture fixture = new Fixture(false)) {
            fixture.world.setBlock(fixture.x - 3, 99, fixture.z - 3, GregTechAPI.sBlockOres1);
            TileEntityOres ore = (TileEntityOres) fixture.world.getTileEntity(fixture.x - 3, 99, fixture.z - 3);
            ore.mMetaData = (short) (16000 + Materials.Iron.mMetaItemSubID);
            fixture.run(240);
            assertEquals(Blocks.cobblestone, fixture.world.getBlock(fixture.x - 3, 99, fixture.z - 3));
            assertNotNull(fixture.machine.getStackInSlot(fixture.machine.getOutputSlot()));
            assertEquals(
                63,
                fixture.state()
                    .getInteger("iisMuscle"));
        }
    }

    @Test
    void diggerStopsBeforeLargeOreAndBedrock() {
        for (boolean largeOre : new boolean[] { true, false }) {
            try (Fixture fixture = new Fixture(true)) {
                if (largeOre) {
                    fixture.world.setBlock(fixture.x, 99, fixture.z, GregTechAPI.sBlockOres1);
                    ((TileEntityOres) fixture.world
                        .getTileEntity(fixture.x, 99, fixture.z)).mMetaData = (short) Materials.Iron.mMetaItemSubID;
                } else fixture.world.setBlock(fixture.x, 99, fixture.z, Blocks.bedrock);
                fixture.run(10);
                assertTrue(
                    fixture.state()
                        .getBoolean("iisFinished"));
                assertEquals(
                    99,
                    fixture.state()
                        .getInteger("iisDepth"));
                assertEquals(
                    64,
                    fixture.state()
                        .getInteger("iisMuscle"));
                assertEquals(32, fixture.machine.getStackInSlot(fixture.machine.getInputSlot() + 1).stackSize);
            }
        }
    }

    @Test
    void smallOreMinerLeavesLargeVeinsUntouched() {
        try (Fixture fixture = new Fixture(false)) {
            fixture.world.setBlock(fixture.x - 3, 99, fixture.z - 3, GregTechAPI.sBlockOres1);
            var ore = (TileEntityOres) fixture.world.getTileEntity(fixture.x - 3, 99, fixture.z - 3);
            ore.mMetaData = (short) Materials.Iron.mMetaItemSubID;
            fixture.run(240);
            assertSame(ore, fixture.world.getTileEntity(fixture.x - 3, 99, fixture.z - 3));
            assertNull(fixture.machine.getStackInSlot(fixture.machine.getOutputSlot()));
            assertEquals(
                64,
                fixture.state()
                    .getInteger("iisMuscle"));
            assertEquals(32, fixture.machine.getStackInSlot(fixture.machine.getInputSlot() + 2).stackSize);
        }
    }

    @Test
    void miningProgressSurvivesReload() {
        try (Fixture fixture = new Fixture(true)) {
            fixture.run(4);
            NBTTagCompound saved = fixture.state();
            var restored = (MTEPrimitiveMiningMachine) GregTechAPI.METATILEENTITIES[MetaTileEntityIDs.IIS_PrimitiveMineDigger.ID]
                .newMetaEntity(null);
            restored.setBaseMetaTileEntity(fixture.tile);
            restored.loadNBTData(saved);
            NBTTagCompound copy = new NBTTagCompound();
            restored.saveNBTData(copy);
            for (String key : new String[] { "iisDepth", "iisMuscle", "iisLayerCursor", "iisPickupY", "mProgresstime" })
                assertEquals(saved.getInteger(key), copy.getInteger(key), key);
        }
    }

    @Test
    void wellFillsSingleContainersAndPreservesInsufficientFluid() {
        WorldServer world = MinecraftServer.getServer()
            .worldServerForDimension(0);
        var tile = tile(MetaTileEntityIDs.IIS_Well.ID, world, 0, 100, 0);
        var well = (MTEWell) tile.getMetaTileEntity();
        var player = GTUtility.getFakePlayer(tile);
        for (ItemStack empty : new ItemStack[] { new ItemStack(Items.bucket), new ItemStack(Items.glass_bottle) }) {
            well.mFluid = Materials.Water.getFluid(1000);
            player.setCurrentItemOrArmor(0, empty.copy());
            well.onRightclick(tile, player);
            assertNotEquals(
                empty.getItem(),
                player.getHeldItem()
                    .getItem());
            assertNull(well.mFluid);
            well.mFluid = Materials.Water.getFluid(500);
            player.setCurrentItemOrArmor(0, empty.copy());
            well.onRightclick(tile, player);
            assertEquals(
                empty.getItem(),
                player.getHeldItem()
                    .getItem());
            assertEquals(500, well.mFluid.amount);
        }
    }

    private static ItemStack drill() {
        return MetaGeneratedTool01.INSTANCE
            .getToolWithStats(IDMetaTool01.IIS_PRIMITIVE_DRILL.ID, 1, Materials.Flint, Materials.Stone, null);
    }

    public static class Protection {

        private final int x;
        private final int z;

        Protection(int x, int z) {
            this.x = x;
            this.z = z;
        }

        @cpw.mods.fml.common.eventhandler.SubscribeEvent
        public void onBreak(BlockEvent.BreakEvent event) {
            if (event.x == x && event.y == 99 && event.z == z) event.setCanceled(true);
        }
    }

    private static BaseMetaTileEntity tile(int id, WorldServer world, int x, int y, int z) {
        var tile = (BaseMetaTileEntity) GregTechAPI.constructBaseMetaTileEntity();
        tile.setWorldObj(world);
        tile.xCoord = x;
        tile.yCoord = y;
        tile.zCoord = z;
        tile.setInitialValuesAsNBT(null, (short) id);
        tile.setOwnerName("IISPrimitiveTest");
        tile.setOwnerUuid(UUID.fromString("57195ff8-e202-4a31-9b12-dd4fe1f83241"));
        tile.setFrontFacing(ForgeDirection.NORTH);
        tile.enableWorking();
        return tile;
    }

    private static class Fixture implements AutoCloseable {

        final WorldServer world = MinecraftServer.getServer()
            .worldServerForDimension(0);
        final int x = 1600;
        final int z = 1600;
        final BaseMetaTileEntity tile;
        final MTEPrimitiveMiningMachine machine;

        Fixture(boolean digger) {
            world.getChunkFromBlockCoords(x - 3, z - 3);
            world.getChunkFromBlockCoords(x + 3, z + 3);
            clear();
            tile = tile(
                digger ? MetaTileEntityIDs.IIS_PrimitiveMineDigger.ID : MetaTileEntityIDs.IIS_PrimitiveMiner.ID,
                world,
                x,
                100,
                z);
            machine = (MTEPrimitiveMiningMachine) tile.getMetaTileEntity();
            NBTTagCompound state = new NBTTagCompound();
            state.setInteger("iisMuscle", 64);
            state.setInteger("iisDepth", 99);
            machine.loadNBTData(state);
            machine.setInventorySlotContents(machine.getInputSlot(), drill());
            machine.setInventorySlotContents(machine.getInputSlot() + 1, new ItemStack(Blocks.ladder, 32));
            machine.setInventorySlotContents(machine.getInputSlot() + 2, new ItemStack(Blocks.cobblestone, 32));
        }

        void run(int ticks) {
            for (int i = 1; i <= ticks; i++) machine.onPostTick(tile, i);
        }

        NBTTagCompound state() {
            NBTTagCompound nbt = new NBTTagCompound();
            machine.saveNBTData(nbt);
            return nbt;
        }

        void clear() {
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) world.setBlockToAir(x + dx, 99, z + dz);
        }

        @Override
        public void close() {
            clear();
        }
    }
}
