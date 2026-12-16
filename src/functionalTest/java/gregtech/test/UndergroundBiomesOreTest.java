package gregtech.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S21PacketChunkData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.AnvilChunkLoader;
import net.minecraft.world.chunk.storage.IChunkLoader;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraft.world.storage.ThreadedFileIOBase;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.terraingen.DecorateBiomeEvent;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;

import org.junit.jupiter.api.Test;

import cpw.mods.fml.common.registry.GameRegistry;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.StoneType;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.GTUtility;
import gregtech.common.GTWorldgenerator;
import gregtech.common.WorldgenGTOreSmallPieces;
import gregtech.common.blocks.GTBlockOre;
import gregtech.common.ores.GTOreAdapter;
import gregtech.common.ores.OreInfo;
import gregtech.common.ores.OreManager;

class UndergroundBiomesOreTest {

    @Test
    void worldgenPlacesOrdinaryAndSmallOresInEveryUndergroundBiomeStone() {
        org.junit.jupiter.api.Assumptions.assumeTrue(cpw.mods.fml.common.Loader.isModLoaded("UndergroundBiomes"));
        World world = MinecraftServer.getServer()
            .worldServerForDimension(0);
        int x = 1008, y = 30, z = 1008;
        Block previous = world.getBlock(x, y, z);
        int previousMeta = world.getBlockMetadata(x, y, z);
        try {
            for (String family : new String[] { "igneousStone", "metamorphicStone", "sedimentaryStone" }) {
                Block stone = GameRegistry.findBlock("UndergroundBiomes", family);
                assertNotNull(stone, family);
                for (int meta = 0; meta < 8; meta++) {
                    for (boolean small : new boolean[] { false, true }) {
                        world.setBlock(x, y, z, stone, meta, 2);
                        assertTrue(
                            OreManager.setOreForWorldGen(world, x, y, z, null, Materials.Iron, small),
                            family + ":" + meta + " small=" + small);
                        try (var info = OreManager.getOreInfo(world, x, y, z)) {
                            assertNotNull(info);
                            assertSame(Materials.Iron, info.material);
                            assertTrue(info.stoneType.contains(stone, meta));
                            assertEquals(small, info.isSmall);
                            assertTrue(info.isNatural);
                        }
                    }
                }
            }
        } finally {
            world.setBlock(x, y, z, previous == null ? Blocks.air : previous, previousMeta, 2);
        }
    }

    @Test
    void ubDropsAndProcessingKeepExistingYieldsAndCanonicalOres() {
        org.junit.jupiter.api.Assumptions.assumeTrue(cpw.mods.fml.common.Loader.isModLoaded("UndergroundBiomes"));
        World world = MinecraftServer.getServer()
            .worldServerForDimension(0);
        int x = 1008, y = 30, z = 1008;
        Block previous = world.getBlock(x, y, z);
        int previousMeta = world.getBlockMetadata(x, y, z);
        try (OreInfo<Materials> reference = OreInfo.getNewInfo()) {
            reference.material = Materials.Iron;
            reference.stoneType = StoneType.Stone;
            reference.isNatural = false;
            var baselineRecipe = RecipeMaps.maceratorRecipes.findRecipeQuery()
                .items(GTOreAdapter.INSTANCE.getStack(reference, 1))
                .find();
            assertNotNull(baselineRecipe);
            reference.isNatural = true;
            for (StoneType stone : StoneType.STONE_TYPES) {
                if (!stone.isUndergroundBiomes()) continue;
                for (boolean small : new boolean[] { false, true }) {
                    world.setBlock(
                        x,
                        y,
                        z,
                        stone.getStone()
                            .getBlock(),
                        stone.getStone()
                            .getBlockMeta(),
                        2);
                    assertTrue(OreManager.setOreForWorldGen(world, x, y, z, null, Materials.Iron, small));
                    reference.isSmall = small;
                    List<ItemStack> expected = GTOreAdapter.INSTANCE.getOreDrops(new Random(42), reference, false, 0);
                    List<ItemStack> actual = OreManager.mineBlock(new Random(42), world, x, y, z, false, 0, true, true);
                    assertStacksEqual(expected, actual);
                    GTBlockOre block = (GTBlockOre) world.getBlock(x, y, z);
                    var manualDrops = block.getDrops(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
                    if (!small) {
                        assertStacksEqual(expected, manualDrops);
                    } else {
                        assertFalse(manualDrops.isEmpty());
                        for (ItemStack drop : manualDrops) {
                            var data = GTOreDictUnificator.getItemData(drop);
                            assertNotNull(data);
                            assertTrue(
                                data.mMaterial.mMaterial == Materials.Iron
                                    || data.mMaterial.mMaterial == Materials.Stone);
                        }
                    }
                    ItemStack silkDrop = OreManager.mineBlock(new Random(42), world, x, y, z, true, 0, false, true)
                        .get(0);
                    assertSame(
                        stone.getCobblestone()
                            .getBlock(),
                        world.getBlock(x, y, z));
                    assertEquals(
                        stone.getCobblestone()
                            .getBlockMeta(),
                        world.getBlockMetadata(x, y, z));
                    if (small) continue;
                    try (var info = OreManager.getOreInfo(silkDrop)) {
                        assertNotNull(info);
                        assertSame(stone, info.stoneType);
                        assertFalse(info.isNatural);
                        assertFalse(info.isSmall);
                    }
                    var recipe = RecipeMaps.maceratorRecipes.findRecipeQuery()
                        .items(silkDrop)
                        .find();
                    assertNotNull(recipe, stone.name());
                    assertTrue(GTUtility.areStacksEqual(baselineRecipe.mOutputs[0], recipe.mOutputs[0]));
                    assertEquals(baselineRecipe.mOutputs[0].stackSize, recipe.mOutputs[0].stackSize);
                    assertTrue(GTUtility.areStacksEqual(Materials.Stone.getDust(1), recipe.mOutputs[2]));
                }
            }
            try (var canonical = OreManager.getOreInfo(GTOreDictUnificator.get(OrePrefixes.ore, Materials.Iron, 1))) {
                assertNotNull(canonical);
                assertSame(StoneType.Stone, canonical.stoneType);
            }
            for (StoneType stone : new StoneType[] { StoneType.RedGranite, StoneType.BlackGranite, StoneType.Marble,
                StoneType.Basalt }) {
                try (var info = reference.clone()) {
                    info.stoneType = stone;
                    info.isSmall = false;
                    info.isNatural = false;
                    if (GTOreAdapter.INSTANCE.getBlock(info) == null) continue;
                    var recipe = RecipeMaps.maceratorRecipes.findRecipeQuery()
                        .items(GTOreAdapter.INSTANCE.getStack(info, 1))
                        .find();
                    assertNotNull(recipe);
                    assertTrue(GTUtility.areStacksEqual(stone.getDust(true, 1), recipe.mOutputs[2]), stone.name());
                    try (var canonical = OreManager
                        .getOreInfo(GTOreDictUnificator.get(stone.getPrefix(), Materials.Iron, 1))) {
                        assertNotNull(canonical);
                        assertSame(stone, canonical.stoneType);
                    }
                }
            }
        } finally {
            world.setBlock(x, y, z, previous, previousMeta, 2);
        }
    }

    private static void assertStacksEqual(List<ItemStack> expected, List<ItemStack> actual) {
        assertEquals(expected.size(), actual.size());
        for (int i = 0; i < expected.size(); i++) {
            assertTrue(GTUtility.areStacksEqual(expected.get(i), actual.get(i)));
            assertEquals(expected.get(i).stackSize, actual.get(i).stackSize);
        }
    }

    @Test
    void oreDisplayNamesTranslateTheUndergroundBiomeStone() {
        org.junit.jupiter.api.Assumptions.assumeTrue(cpw.mods.fml.common.Loader.isModLoaded("UndergroundBiomes"));
        for (StoneType stone : StoneType.STONE_TYPES) {
            if (!stone.isUndergroundBiomes()) continue;
            for (boolean small : new boolean[] { false, true }) {
                String name = stone.getLocalizedOreName(Materials.Iron, small);
                assertFalse(name.contains("gt.ore.stone."), name);
            }
        }
    }

    @Test
    void chunkStoragePreservesEveryStoneAndBothOreFlagsAcrossServerRestarts() throws Exception {
        org.junit.jupiter.api.Assumptions.assumeTrue(cpw.mods.fml.common.Loader.isModLoaded("UndergroundBiomes"));
        World world = MinecraftServer.getServer()
            .worldServerForDimension(0);
        File directory = new File(
            world.getSaveHandler()
                .getWorldDirectory(),
            "ub-ore-roundtrip");
        assertTrue(directory.isDirectory() || directory.mkdirs());
        IChunkLoader loader = new AnvilChunkLoader(directory);
        Chunk existing = loader.loadChunk(world, 63, 63);
        System.out.println("UB disk fixture: read from earlier server run=" + (existing != null));
        if (Boolean.getBoolean("gt.tests.verifyPersisted")) assertNotNull(existing, "Run the fixture writer first");
        if (existing != null) assertStoredOres(existing);

        Chunk fixture = createOreFixture(world);
        loader.saveChunk(world, fixture);
        loader.saveExtraData();
        ThreadedFileIOBase.threadedIOInstance.waitForFinish();
        // Use a new loader: this must read the region file, rather than its pending write queue.
        Chunk loaded = new AnvilChunkLoader(directory).loadChunk(world, 63, 63);
        assertNotNull(loaded);
        assertStoredOres(loaded);
    }

    private static Chunk createOreFixture(World world) {
        Chunk fixture = new Chunk(world, 63, 63);
        int index = 0;
        for (StoneType stone : StoneType.STONE_TYPES) {
            if (!stone.isUndergroundBiomes()) continue;
            for (boolean small : new boolean[] { false, true }) {
                for (boolean natural : new boolean[] { false, true }) {
                    try (OreInfo<Materials> info = OreInfo.getNewInfo()) {
                        info.material = Materials.Iron;
                        info.stoneType = stone;
                        info.isSmall = small;
                        info.isNatural = natural;
                        var ore = GTOreAdapter.INSTANCE.getBlock(info);
                        assertNotNull(ore);
                        fixture.func_150807_a(
                            index % 8,
                            30 + (small ? 2 : 0) + (natural ? 1 : 0),
                            index / 8,
                            ore.getBlock(),
                            ore.getBlockMeta());
                    }
                }
            }
            index++;
        }
        assertEquals(24, index);
        return fixture;
    }

    private static void assertStoredOres(Chunk chunk) {
        int index = 0;
        for (StoneType stone : StoneType.STONE_TYPES) {
            if (!stone.isUndergroundBiomes()) continue;
            for (boolean small : new boolean[] { false, true }) {
                for (boolean natural : new boolean[] { false, true }) {
                    int y = 30 + (small ? 2 : 0) + (natural ? 1 : 0);
                    try (var info = GTOreAdapter.INSTANCE.getOreInfo(
                        chunk.getBlock(index % 8, y, index / 8),
                        chunk.getBlockMetadata(index % 8, y, index / 8))) {
                        assertNotNull(info, stone.name());
                        assertSame(Materials.Iron, info.material);
                        assertSame(stone, info.stoneType);
                        assertEquals(small, info.isSmall);
                        assertEquals(natural, info.isNatural);
                    }
                }
            }
            index++;
        }
    }

    @Test
    void ordinaryStoneNetherAndEndHostsStillPlaceBothOreKindsWithoutUb() {
        World world = MinecraftServer.getServer()
            .worldServerForDimension(0);
        int x = 1008, y = 30, z = 1008;
        Block previous = world.getBlock(x, y, z);
        int previousMeta = world.getBlockMetadata(x, y, z);
        try {
            for (StoneType stone : new StoneType[] { StoneType.Stone, StoneType.Netherrack, StoneType.Endstone }) {
                for (boolean small : new boolean[] { false, true }) {
                    world.setBlock(
                        x,
                        y,
                        z,
                        stone.getStone()
                            .getBlock(),
                        stone.getStone()
                            .getBlockMeta(),
                        2);
                    assertTrue(OreManager.setOreForWorldGen(world, x, y, z, null, Materials.Iron, small));
                    try (var info = OreManager.getOreInfo(world, x, y, z)) {
                        assertNotNull(info);
                        assertSame(stone, info.stoneType);
                        assertEquals(small, info.isSmall);
                    }
                }
            }
            if (!cpw.mods.fml.common.Loader.isModLoaded("UndergroundBiomes")) {
                assertTrue(
                    StoneType.STONE_TYPES.stream()
                        .filter(StoneType::isUndergroundBiomes)
                        .noneMatch(StoneType::isEnabled));
                assertEquals(null, GameRegistry.findBlock("gregtech", "gt.blockores8"));
            }
        } finally {
            world.setBlock(x, y, z, previous, previousMeta, 2);
        }
    }

    @Test
    void veinAndSmallOreCoordinatesAndMaterialsDoNotDependOnUbHost() {
        org.junit.jupiter.api.Assumptions.assumeTrue(cpw.mods.fml.common.Loader.isModLoaded("UndergroundBiomes"));
        World world = MinecraftServer.getServer()
            .worldServerForDimension(0);
        final int minX = 1010, minZ = 1010, height = 128, width = 32;
        Block[] blocks = new Block[width * width * height];
        int[] metadata = new int[blocks.length];
        int index = 0;
        for (int x = 0; x < width; x++) for (int z = 0; z < width; z++) for (int y = 1; y <= height; y++) {
            blocks[index] = world.getBlock(minX + x, y, minZ + z);
            metadata[index++] = world.getBlockMetadata(minX + x, y, minZ + z);
        }
        try {
            Map<String, String> reference = generateOnHosts(world, false, minX, minZ, width, height);
            Map<String, String> ub = generateOnHosts(world, true, minX, minZ, width, height);
            assertFalse(reference.isEmpty(), "The control must contain actual ores");
            assertTrue(
                reference.values()
                    .stream()
                    .anyMatch(s -> s.endsWith(":true")),
                "Must cover small ores");
            assertTrue(
                reference.values()
                    .stream()
                    .anyMatch(s -> s.endsWith(":false")),
                "Must cover veins");
            assertEquals(reference, ub, "Only the host stone may change");
            System.out.println(
                "UB distribution control: seed=" + world.getSeed()
                    + ", region="
                    + minX
                    + ","
                    + minZ
                    + " size="
                    + width
                    + "x"
                    + width
                    + "x"
                    + height
                    + ", ore blocks="
                    + ub.size());
        } finally {
            index = 0;
            for (int x = 0; x < width; x++) for (int z = 0; z < width; z++) for (int y = 1; y <= height; y++) {
                world.setBlock(minX + x, y, minZ + z, blocks[index], metadata[index++], 2);
            }
        }
    }

    private static Map<String, String> generateOnHosts(World world, boolean ub, int minX, int minZ, int width,
        int height) {
        List<StoneType> stones = StoneType.STONE_TYPES.stream()
            .filter(StoneType::isUndergroundBiomes)
            .toList();
        for (int x = 0; x < width; x++) for (int z = 0; z < width; z++) for (int y = 1; y <= height; y++) {
            StoneType stone = ub ? stones.get((x + z + y) % stones.size()) : StoneType.Stone;
            world.setBlock(
                minX + x,
                y,
                minZ + z,
                stone.getStone()
                    .getBlock(),
                stone.getStone()
                    .getBlockMeta(),
                2);
        }
        for (int cx = 63; cx <= 64; cx++) for (int cz = 63; cz <= 64; cz++) {
            var container = new GTWorldgenerator.WorldGenContainer(
                new Random(42),
                cx,
                cz,
                world,
                world.getChunkProvider(),
                world.getChunkProvider(),
                "Plains");
            for (int sx = cx - 3; sx <= cx + 3; sx++) for (int sz = cz - 3; sz <= cz + 3; sz++) {
                if (GTWorldgenerator.isOreChunk(sx, sz)) container.generateVein(sx, sz);
            }
            Random random = new Random(42);
            for (WorldgenGTOreSmallPieces generator : WorldgenGTOreSmallPieces.sList) {
                generator.executeWorldgen(
                    world,
                    random,
                    "Plains",
                    cx * 16,
                    cz * 16,
                    world.getChunkProvider(),
                    world.getChunkProvider());
            }
        }
        Map<String, String> snapshot = new LinkedHashMap<>();
        for (int x = 0; x < width; x++) for (int z = 0; z < width; z++) for (int y = 1; y <= height; y++) {
            try (var info = OreManager.getOreInfo(world, minX + x, y, minZ + z)) {
                if (info != null) {
                    snapshot.put(x + ":" + y + ":" + z, info.material.getInternalName() + ":" + info.isSmall);
                    if (ub && info.material instanceof Materials)
                        assertTrue(((StoneType) info.stoneType).isUndergroundBiomes());
                }
            }
        }
        return snapshot;
    }

    @Test
    void decorationAndOreRetexturingDoNotEraseGregtechOres() {
        org.junit.jupiter.api.Assumptions.assumeTrue(cpw.mods.fml.common.Loader.isModLoaded("UndergroundBiomes"));
        World world = MinecraftServer.getServer()
            .worldServerForDimension(0);
        Block[] previous = new Block[8];
        int[] previousMeta = new int[8];
        for (int i = 0; i < 8; i++) {
            previous[i] = world.getBlock(1008 + i, 30, 1008);
            previousMeta[i] = world.getBlockMetadata(1008 + i, 30, 1008);
        }
        try {
            for (int i = 0; i < 8; i++) world.setBlock(1008 + i, 30, 1008, Blocks.stone, 0, 2);
            MinecraftForge.TERRAIN_GEN_BUS.post(new DecorateBiomeEvent.Pre(world, new Random(42), 1008, 1008));
            MinecraftForge.TERRAIN_GEN_BUS.post(new DecorateBiomeEvent.Post(world, new Random(42), 1008, 1008));
            MinecraftForge.TERRAIN_GEN_BUS
                .post(new PopulateChunkEvent.Post(world.getChunkProvider(), world, new Random(42), 63, 63, false));
            Block[] ores = new Block[8];
            int[] metadata = new int[8];
            for (int i = 0; i < 8; i++) {
                StoneType stone = StoneType.findStoneType(world, 1008 + i, 30, 1008);
                assertNotNull(stone);
                assertTrue(stone.isUndergroundBiomes(), "Use the modpack UB config with InChunkGeneration=false");
                assertTrue(OreManager.setOreForWorldGen(world, 1008 + i, 30, 1008, null, Materials.Iron, (i & 1) != 0));
                ores[i] = world.getBlock(1008 + i, 30, 1008);
                metadata[i] = world.getBlockMetadata(1008 + i, 30, 1008);
            }
            MinecraftForge.TERRAIN_GEN_BUS.post(new DecorateBiomeEvent.Post(world, new Random(42), 1008, 1008));
            var ub = (cpw.mods.fml.common.IWorldGenerator) cpw.mods.fml.common.Loader.instance()
                .getIndexedModList()
                .get("UndergroundBiomes")
                .getMod();
            ub.generate(new Random(42), 63, 63, world, world.getChunkProvider(), world.getChunkProvider());
            for (int i = 0; i < 8; i++) {
                assertSame(ores[i], world.getBlock(1008 + i, 30, 1008));
                assertEquals(metadata[i], world.getBlockMetadata(1008 + i, 30, 1008));
            }
        } finally {
            for (int i = 0; i < 8; i++) world.setBlock(1008 + i, 30, 1008, previous[i], previousMeta[i], 2);
        }
    }

    @Test
    void clientReceivesAllStoneAndOreFlagsAndHasValidTextures() {
        org.junit.jupiter.api.Assumptions.assumeTrue(
            cpw.mods.fml.common.FMLCommonHandler.instance()
                .getSide()
                .isClient());
        org.junit.jupiter.api.Assumptions.assumeTrue(cpw.mods.fml.common.Loader.isModLoaded("UndergroundBiomes"));
        World world = MinecraftServer.getServer()
            .worldServerForDimension(0);
        Chunk fixture = createOreFixture(world);
        var encoded = S21PacketChunkData.func_149269_a(fixture, true, 0xFFFF);
        Chunk received = new Chunk(world, 63, 63);
        received.fillChunk(encoded.field_150282_a, encoded.field_150280_b, encoded.field_150281_c, true);
        assertStoredOres(received);
        for (int x = 0; x < 8; x++) for (int z = 0; z < 3; z++) for (int y = 30; y <= 33; y++) {
            GTBlockOre ore = (GTBlockOre) received.getBlock(x, y, z);
            int metadata = received.getBlockMetadata(x, y, z);
            StoneType stone = ore.getStoneType(metadata);
            assertSame(
                stone.getStone()
                    .getBlock()
                    .getIcon(
                        0,
                        stone.getStone()
                            .getBlockMeta()),
                ore.getIcon(0, metadata));
            for (var texture : ore.getTextures(metadata)[0]) assertTrue(texture.isValidTexture());
        }
        if (Boolean.getBoolean("gt.tests.gallery")) {
            for (int x = 1006; x <= 1025; x++) for (int z = 1006; z <= 1024; z++) {
                world.setBlock(x, 199, z, Blocks.glass, 0, 3);
                if (z >= 1022) world.setBlock(x, 207, z, Blocks.glass, 0, 3);
            }
            int index = 0;
            for (StoneType stone : StoneType.STONE_TYPES) {
                if (!stone.isUndergroundBiomes()) continue;
                int x = 1008 + (index % 8) * 2, z = 1008 + (index / 8) * 3;
                world.setBlock(
                    x,
                    200,
                    z,
                    stone.getStone()
                        .getBlock(),
                    stone.getStone()
                        .getBlockMeta(),
                    3);
                try (OreInfo<Materials> info = OreInfo.getNewInfo()) {
                    info.material = Materials.Iron;
                    info.stoneType = stone;
                    for (boolean small : new boolean[] { false, true }) {
                        info.isSmall = small;
                        var ore = GTOreAdapter.INSTANCE.getBlock(info);
                        world.setBlock(x, small ? 202 : 201, z, ore.getBlock(), ore.getBlockMeta(), 3);
                    }
                }
                index++;
            }
        }
    }

    @Test
    void naturallyPopulatedChunksKeepTheirOresAfterProviderReloadAndRestart() throws Exception {
        org.junit.jupiter.api.Assumptions.assumeTrue(cpw.mods.fml.common.Loader.isModLoaded("UndergroundBiomes"));
        World world = MinecraftServer.getServer()
            .worldServerForDimension(0);
        ChunkProviderServer provider = (ChunkProviderServer) world.getChunkProvider();
        for (int x = 70; x <= 74; x++) for (int z = 70; z <= 74; z++) provider.loadChunk(x, z);
        for (int x = 71; x <= 72; x++) for (int z = 71; z <= 72; z++) {
            provider.populate(provider, x, z);
            assertTrue(provider.provideChunk(x, z).isTerrainPopulated);
        }
        Map<String, String> before = naturalOreSnapshot(world);
        assertFalse(before.isEmpty(), "The naturally populated control must contain ores");
        assertTrue(
            before.values()
                .stream()
                .anyMatch(s -> s.contains(":UB")),
            "Must contain naturally generated UB ores");
        var baseline = new File(
            world.getSaveHandler()
                .getWorldDirectory(),
            "ub-natural-chunks.txt").toPath();
        if (Boolean.getBoolean("gt.tests.verifyPersisted"))
            assertTrue(Files.exists(baseline), "Run the natural chunk writer first");
        if (!Files.exists(baseline)) {
            // Hodgepodge protects freshly generated chunks until its scheduler has completed population.
            // Persist the natural control first; a new server process then exercises the normal reload path.
            assertTrue(provider.saveChunks(true, null));
            provider.saveExtraData();
            ThreadedFileIOBase.threadedIOInstance.waitForFinish();
            Files.writeString(baseline, before.toString());
            System.out.println(
                "UB natural chunks: writer phase complete, restart to exercise provider reload; ores=" + before.size());
            return;
        }
        assertEquals(Files.readString(baseline), before.toString(), "Restart changed natural ores");
        for (int x = 71; x <= 72; x++) for (int z = 71; z <= 72; z++) provider.unloadChunksIfNotNearSpawn(x, z);
        for (int i = 0; i < 64; i++) {
            provider.unloadQueuedChunks();
            if (!provider.chunkExists(71, 71) && !provider.chunkExists(71, 72)
                && !provider.chunkExists(72, 71)
                && !provider.chunkExists(72, 72)) break;
        }
        for (int x = 71; x <= 72; x++) for (int z = 71; z <= 72; z++) {
            assertFalse(provider.chunkExists(x, z), "Must actually unload each live chunk");
        }
        for (int x = 71; x <= 72; x++) for (int z = 71; z <= 72; z++) {
            Chunk reloaded = provider.loadChunk(x, z);
            assertTrue(reloaded.isTerrainPopulated, "Reload must retain population bookkeeping");
            provider.populate(provider, x, z);
        }
        assertEquals(before, naturalOreSnapshot(world), "Reload/populate duplicated or changed ores");
        Files.writeString(baseline, before.toString());
        System.out
            .println("UB natural chunks: seed=" + world.getSeed() + ", chunks=71..72,71..72, ores=" + before.size());
    }

    private static Map<String, String> naturalOreSnapshot(World world) {
        Map<String, String> result = new TreeMap<>();
        for (int x = 1136; x < 1168; x++) for (int z = 1136; z < 1168; z++) for (int y = 1; y < 128; y++) {
            try (var info = OreManager.getOreInfo(world, x, y, z)) {
                if (info != null && info.isNatural) result.put(
                    x + ":" + y + ":" + z,
                    info.material.getInternalName() + ":" + info.stoneType + ":" + info.isSmall);
            }
        }
        return result;
    }
}
