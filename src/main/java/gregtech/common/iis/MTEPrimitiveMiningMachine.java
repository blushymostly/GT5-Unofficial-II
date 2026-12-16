package gregtech.common.iis;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.ForgeDirection;

import com.gtnewhorizons.modularui.api.screen.ModularWindow;
import com.gtnewhorizons.modularui.api.screen.UIBuildContext;
import com.gtnewhorizons.modularui.common.widget.ButtonWidget;
import com.gtnewhorizons.modularui.common.widget.FakeSyncWidget;
import com.gtnewhorizons.modularui.common.widget.SlotWidget;
import com.gtnewhorizons.modularui.common.widget.TextWidget;

import gregtech.api.enums.Textures;
import gregtech.api.gui.modularui.GTUITextures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.items.MetaGeneratedTool;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.render.TextureFactory;
import gregtech.api.util.GTUtility;
import gregtech.common.blocks.TileEntityOres;
import gregtech.common.items.IDMetaTool01;

/** Manual prospecting and small-ore extraction, with no dependency on the electrical network. */
public class MTEPrimitiveMiningMachine extends MTEIISMachine {

    private final boolean digger;
    private int muscle;
    private int depth = -1;
    private int layerCursor;
    private boolean finished;
    private int pickupY;

    public MTEPrimitiveMiningMachine(int id, String name, String localName, boolean digger) {
        super(id, name, localName, 0, description(digger), 4, 24, null);
        this.digger = digger;
    }

    private MTEPrimitiveMiningMachine(String name, String[] description, ITexture[][][] textures, boolean digger) {
        super(name, 0, description, textures, 4, 24, null);
        this.digger = digger;
    }

    private static String[] description(boolean digger) {
        return new String[] {
            digger ? "Digs a shaft and installs ladders; stops at ore veins or bedrock"
                : "Extracts small ores in a 7 x 7 area and backfills them",
            "Supply a Primitive Drill and cobblestone or dirt",
            digger ? "Supply ladders; torches are optional; remove drill/ladders/torches to backfill the shaft"
                : "Works from the controller down to bedrock",
            "Use the GUI button to supply muscle power; consumes food",
            "Higher stored muscle power increases speed; stops when outputs are full" };
    }

    @Override
    public MetaTileEntity newMetaEntity(IGregTechTileEntity tile) {
        return new MTEPrimitiveMiningMachine(mName, mDescriptionArray, mTextures, digger);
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
        return 0;
    }

    @Override
    public boolean isFacingValid(ForgeDirection facing) {
        return facing.offsetY == 0 && facing != ForgeDirection.UNKNOWN;
    }

    @Override
    public ITexture[] getTexture(IGregTechTileEntity tile, ForgeDirection side, ForgeDirection facing, int color,
        boolean active, boolean redstone) {
        ITexture casing = Textures.BlockIcons.MACHINE_CASINGS[0][color + 1];
        if (side != facing) return new ITexture[] { casing };
        String icon = digger ? "primitive_digger" : "primitive_miner";
        return new ITexture[] { casing, TextureFactory
            .of(IISRenderAssets.miningIcon("gregtech", "iis/" + icon + "/OVERLAY_FRONT" + (active ? "_ACTIVE" : ""))) };
    }

    @Override
    public void addUIWidgets(ModularWindow.Builder builder, UIBuildContext context) {
        for (int i = 0; i < 4; i++) {
            builder.widget(new SlotWidget(inventoryHandler, getInputSlot() + i).setPos(7, 7 + i * 18));
        }
        for (int i = 0; i < 24; i++) {
            builder.widget(
                new SlotWidget(inventoryHandler, getOutputSlot() + i).setAccess(true, false)
                    .setPos(61 + i % 6 * 18, 7 + i / 6 * 18));
        }
        builder.widget(new ButtonWidget().setOnClick((click, widget) -> {
            if (getBaseMetaTileEntity().isClientSide() || muscle > 56) return;
            EntityPlayer player = widget.getContext()
                .getPlayer();
            int foodCost = digger ? 1 : 2;
            if (!player.capabilities.isCreativeMode && player.getFoodStats()
                .getFoodLevel() < foodCost) return;
            muscle += 8;
            if (!player.capabilities.isCreativeMode) {
                player.getFoodStats()
                    .setFoodLevel(
                        player.getFoodStats()
                            .getFoodLevel() - foodCost);
                player.addPotionEffect(new PotionEffect(Potion.hunger.id, digger ? 320 : 480));
            }
            markDirty();
        })
            .setBackground(GTUITextures.BUTTON_STANDARD, GTUITextures.OVERLAY_BUTTON_PLUS_LARGE)
            .addTooltip("Supply muscle power (costs food)")
            .setPos(33, 25)
            .setSize(20, 20));
        builder.widget(new FakeSyncWidget.IntegerSyncer(() -> muscle, value -> muscle = value));
        builder.widget(
            new TextWidget().setStringSupplier(() -> Integer.toString(muscle))
                .setPos(34, 50)
                .setSize(25, 10));
    }

    @Override
    public void onPostTick(IGregTechTileEntity tile, long tick) {
        if (tile.isClientSide()) return;
        tile.setActive(false);
        if (!tile.isAllowedToWork() || muscle <= 0) return;
        int drillSlot = findDrill();
        if (digger && drillSlot < 0
            && findBlock(Blocks.ladder) < 0
            && findBlock(Blocks.torch) < 0
            && findBackfill() >= 0
            && depth > 0) {
            if (++mProgresstime >= 5) {
                mProgresstime = 0;
                if (recoverShaft(tile)) {
                    if (pickupY % 8 == 0) muscle--;
                    tile.setActive(true);
                }
                markDirty();
            }
            return;
        }
        if (finished) return;
        if (drillSlot < 0) return;
        int duration = Math.max(1, (digger ? 20 : 480) * (128 - muscle) / 128);
        if (++mProgresstime < duration) return;
        mProgresstime = 0;
        if (depth < 0) depth = tile.getYCoord() - 1;
        if (depth <= 0) {
            finished = true;
            markDirty();
            return;
        }
        boolean worked = digger ? digShaft(tile) : mineSmallOre(tile);
        if (worked) pickupY = 0;
        if (worked) {
            muscle--;
            ItemStack drill = mInventory[drillSlot];
            ((MetaGeneratedTool) drill.getItem()).doDamage(drill, digger ? 12 : 25);
            if (drill.stackSize <= 0) mInventory[drillSlot] = null;
            tile.setActive(true);
        }
        markDirty();
    }

    private int findDrill() {
        for (int i = getInputSlot(); i < getInputSlot() + 4; i++) {
            ItemStack stack = mInventory[i];
            if (stack != null && stack.stackSize > 0
                && stack.getItem() instanceof MetaGeneratedTool
                && stack.getItemDamage() == IDMetaTool01.IIS_PRIMITIVE_DRILL.ID
                && ((MetaGeneratedTool) stack.getItem()).isItemStackUsable(stack)) return i;
        }
        return -1;
    }

    private boolean recoverShaft(IGregTechTileEntity tile) {
        if (pickupY == 0) pickupY = depth + 1;
        if (pickupY >= tile.getYCoord()) return false;
        World world = tile.getWorld();
        int x = tile.getXCoord();
        int z = tile.getZCoord();
        if (!world.blockExists(x, pickupY, z)) return false;
        Block block = world.getBlock(x, pickupY, z);
        if (block != Blocks.ladder && block != Blocks.torch && block != Blocks.air) return false;
        int fill = findBackfill();
        Block replacement = Block.getBlockFromItem(mInventory[fill].getItem());
        List<ItemStack> drops = block.getDrops(world, x, pickupY, z, world.getBlockMetadata(x, pickupY, z), 0);
        FakePlayer player = GTUtility.getFakePlayer(tile);
        if (!storeDrops(drops, true) || !GTUtility.eraseBlockByFakePlayer(player, x, pickupY, z, true)
            || !GTUtility.setBlockByFakePlayer(player, x, pickupY, z, replacement, 0, true)) return false;
        if (!world.isAirBlock(x, pickupY, z) && !GTUtility.eraseBlockByFakePlayer(player, x, pickupY, z, false))
            return false;
        world.setBlock(x, pickupY, z, replacement, 0, 3);
        consume(fill);
        storeDrops(drops, false);
        pickupY++;
        return true;
    }

    private int findBlock(Block block) {
        for (int i = getInputSlot(); i < getInputSlot() + 4; i++) {
            if (mInventory[i] != null && mInventory[i].stackSize > 0
                && mInventory[i].getItem() == Item.getItemFromBlock(block)) return i;
        }
        return -1;
    }

    private int findBackfill() {
        int slot = findBlock(Blocks.cobblestone);
        return slot >= 0 ? slot : findBlock(Blocks.dirt);
    }

    private boolean mineSmallOre(IGregTechTileEntity tile) {
        int backfill = findBackfill();
        if (backfill < 0) return false;
        World world = tile.getWorld();
        // Inspect at most one layer per cycle, retaining the cursor after each mined ore.
        for (; layerCursor < 49; layerCursor++) {
            int x = tile.getXCoord() + layerCursor % 7 - 3;
            int z = tile.getZCoord() + layerCursor / 7 - 3;
            if (!world.blockExists(x, depth, z)) return false;
            TileEntity ore = world.getTileEntity(x, depth, z);
            if (!(ore instanceof TileEntityOres gtOre) || gtOre.mMetaData < 16000) continue;
            Block block = world.getBlock(x, depth, z);
            List<ItemStack> drops = block.getDrops(world, x, depth, z, world.getBlockMetadata(x, depth, z), 1);
            Block replacement = Block.getBlockFromItem(mInventory[backfill].getItem());
            FakePlayer player = GTUtility.getFakePlayer(tile);
            if (!storeDrops(drops, true) || !GTUtility.eraseBlockByFakePlayer(player, x, depth, z, true)
                || !GTUtility.setBlockByFakePlayer(player, x, depth, z, replacement, 0, true)) return false;
            if (!GTUtility.eraseBlockByFakePlayer(player, x, depth, z, false)) return false;
            world.setBlock(x, depth, z, replacement, 0, 3);
            consume(backfill);
            storeDrops(drops, false);
            layerCursor++;
            return true;
        }
        layerCursor = 0;
        depth--;
        return false;
    }

    private boolean digShaft(IGregTechTileEntity tile) {
        World world = tile.getWorld();
        int x = tile.getXCoord();
        int z = tile.getZCoord();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (!world.blockExists(x + dx, depth, z + dz)) return false;
                TileEntity ore = world.getTileEntity(x + dx, depth, z + dz);
                if (ore instanceof TileEntityOres gtOre && gtOre.mMetaData < 16000) {
                    finished = true;
                    return false;
                }
            }
        }
        int ladder = findBlock(Blocks.ladder);
        int fill = findBackfill();
        if (ladder < 0 || fill < 0) return false;
        Block block = world.getBlock(x, depth, z);
        if (block.getBlockHardness(world, x, depth, z) < 0 || world.getTileEntity(x, depth, z) != null) {
            finished = true;
            return false;
        }
        ForgeDirection back = tile.getFrontFacing()
            .getOpposite();
        int wallX = x + back.offsetX;
        int wallZ = z + back.offsetZ;
        Block wall = world.getBlock(wallX, depth, wallZ);
        boolean buildWall = !wall.isOpaqueCube();
        if (world.getTileEntity(wallX, depth, wallZ) != null
            || (buildWall && wall.getBlockHardness(world, wallX, depth, wallZ) < 0)) return false;
        FakePlayer player = GTUtility.getFakePlayer(tile);
        List<ItemStack> drops = new ArrayList<>(
            block.getDrops(world, x, depth, z, world.getBlockMetadata(x, depth, z), 0));
        if (buildWall)
            drops.addAll(wall.getDrops(world, wallX, depth, wallZ, world.getBlockMetadata(wallX, depth, wallZ), 0));
        int ladderMeta = switch (back) {
            case NORTH -> 3;
            case SOUTH -> 2;
            case WEST -> 5;
            default -> 4;
        };
        if (!storeDrops(drops, true) || !GTUtility.eraseBlockByFakePlayer(player, x, depth, z, true)
            || !GTUtility.setBlockByFakePlayer(player, x, depth, z, Blocks.ladder, ladderMeta, true)) return false;
        if (buildWall && (!GTUtility.eraseBlockByFakePlayer(player, wallX, depth, wallZ, true)
            || !GTUtility.setBlockByFakePlayer(player, wallX, depth, wallZ, Blocks.cobblestone, 0, true))) return false;
        if (!world.isAirBlock(x, depth, z) && !GTUtility.eraseBlockByFakePlayer(player, x, depth, z, false))
            return false;
        if (buildWall) {
            world.setBlock(wallX, depth, wallZ, Blocks.cobblestone, 0, 3);
            consume(fill);
        }
        world.setBlock(x, depth, z, Blocks.ladder, ladderMeta, 3);
        consume(ladder);
        storeDrops(drops, false);
        if (depth % 16 == 0) {
            int torch = findBlock(Blocks.torch);
            int torchX = x + tile.getFrontFacing().offsetX;
            int torchZ = z + tile.getFrontFacing().offsetZ;
            if (torch >= 0 && world.isAirBlock(torchX, depth, torchZ)
                && Blocks.torch.canPlaceBlockAt(world, torchX, depth, torchZ)
                && GTUtility.setBlockByFakePlayer(player, torchX, depth, torchZ, Blocks.torch, 0, false))
                consume(torch);
        }
        depth--;
        return true;
    }

    private void consume(int slot) {
        if (--mInventory[slot].stackSize <= 0) mInventory[slot] = null;
    }

    private boolean storeDrops(List<ItemStack> drops, boolean simulate) {
        ItemStack[] slots = new ItemStack[24];
        for (int i = 0; i < 24; i++) slots[i] = GTUtility.copyOrNull(mInventory[getOutputSlot() + i]);
        for (ItemStack drop : drops) {
            if (drop == null || drop.stackSize <= 0) continue;
            int remaining = drop.stackSize;
            for (int i = 0; i < slots.length && remaining > 0; i++) {
                if (slots[i] != null && !GTUtility.areStacksEqual(slots[i], drop)) continue;
                int existing = slots[i] == null ? 0 : slots[i].stackSize;
                int amount = Math.min(remaining, Math.min(64, drop.getMaxStackSize()) - existing);
                if (amount <= 0) continue;
                slots[i] = GTUtility.copyAmount(existing + amount, drop);
                remaining -= amount;
            }
            if (remaining > 0) return false;
        }
        if (!simulate) for (int i = 0; i < slots.length; i++) mInventory[getOutputSlot() + i] = slots[i];
        return true;
    }

    @Override
    public void saveNBTData(NBTTagCompound nbt) {
        super.saveNBTData(nbt);
        nbt.setInteger("iisMuscle", muscle);
        nbt.setInteger("iisDepth", depth);
        nbt.setInteger("iisLayerCursor", layerCursor);
        nbt.setBoolean("iisFinished", finished);
        nbt.setInteger("iisPickupY", pickupY);
    }

    @Override
    public void loadNBTData(NBTTagCompound nbt) {
        super.loadNBTData(nbt);
        muscle = Math.max(0, Math.min(64, nbt.getInteger("iisMuscle")));
        depth = nbt.hasKey("iisDepth") ? nbt.getInteger("iisDepth") : -1;
        layerCursor = Math.max(0, Math.min(49, nbt.getInteger("iisLayerCursor")));
        finished = nbt.getBoolean("iisFinished");
        pickupY = nbt.getInteger("iisPickupY");
    }
}
