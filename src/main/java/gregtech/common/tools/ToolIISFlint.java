package gregtech.common.tools;

import java.util.List;
import java.util.Locale;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatBase;
import net.minecraft.world.World;
import net.minecraftforge.event.world.BlockEvent;

import gregtech.api.GregTechAPI;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.Textures;
import gregtech.api.enums.ToolDictNames;
import gregtech.api.interfaces.IIconContainer;
import gregtech.api.items.MetaGeneratedTool;
import gregtech.api.util.GTModHandler;
import gregtech.common.items.IDMetaTool01;
import gregtech.common.items.behaviors.BehaviourIISHoe;

public final class ToolIISFlint extends GTTool {

    public enum Kind {

        SWORD(IDMetaTool01.IIS_FLINT_SWORD, "Sword", ToolDictNames.craftingToolSword, 4.0F, AchievementList.buildSword,
            "F", "F", "S"),
        PICKAXE(IDMetaTool01.IIS_FLINT_PICKAXE, "Pickaxe", ToolDictNames.craftingToolPickaxe, 1.5F,
            AchievementList.buildPickaxe, "FFF", " S ", " S "),
        SHOVEL(IDMetaTool01.IIS_FLINT_SHOVEL, "Shovel", ToolDictNames.craftingToolShovel, 1.5F, null, "F", "S", "S"),
        AXE(IDMetaTool01.IIS_FLINT_AXE, "Axe", ToolDictNames.craftingToolAxe, 3.0F, null, "FF", "FS", " S"),
        HOE(IDMetaTool01.IIS_FLINT_HOE, "Hoe", ToolDictNames.craftingToolHoe, 1.75F, AchievementList.buildHoe, "FF",
            " S", " S");

        private final IDMetaTool01 id;
        private final String name;
        private final String harvestTool;
        private final ToolDictNames oreName;
        private final float damage;
        private final StatBase achievement;
        private final String[] pattern;

        Kind(IDMetaTool01 id, String name, ToolDictNames oreName, float damage, StatBase achievement,
            String... pattern) {
            this.id = id;
            this.name = name;
            this.harvestTool = name.toLowerCase(Locale.ROOT);
            this.oreName = oreName;
            this.damage = damage;
            this.achievement = achievement;
            this.pattern = pattern;
        }

        public void register(MetaGeneratedTool item) {
            if (this == SWORD) {
                item.addTool(id.ID, "Flint " + name, null, new ToolIISFlint(this), oreName,
                    ToolDictNames.craftingToolBlade);
            } else {
                item.addTool(id.ID, "Flint " + name, null, new ToolIISFlint(this), oreName);
            }
        }

        public void addRecipe(MetaGeneratedTool item) {
            long flags = GTModHandler.RecipeBits.NOT_REMOVABLE | GTModHandler.RecipeBits.BUFFERED;
            if (this == AXE || this == HOE) flags |= GTModHandler.RecipeBits.MIRRORED;
            GTModHandler.addCraftingRecipe(createStack(item), flags,
                new Object[] { pattern[0], pattern[1], pattern[2], 'F', new ItemStack(Items.flint), 'S', "stickWood" });
        }

        private ItemStack createStack(MetaGeneratedTool item) {
            return item.getToolWithStats(id.ID, 1, Materials.Flint, Materials.Wood, null);
        }
    }

    private final Kind kind;
    private final IIconContainer head;

    private ToolIISFlint(Kind kind) {
        this.kind = kind;
        head = Textures.ItemIcons.textureSet("gregtech", "FLINT", "/toolHead" + kind.name);
    }

    public ItemStack createStack(MetaGeneratedTool item) {
        return kind.createStack(item);
    }

    @Override
    public float getBaseDamage() {
        return kind.damage;
    }

    @Override
    public int getToolDamagePerBlockBreak() {
        return kind == Kind.SWORD ? 200 : 50;
    }

    @Override
    public int getToolDamagePerEntityAttack() {
        return kind == Kind.SWORD ? 100 : 200;
    }

    @Override
    public int getToolDamagePerContainerCraft() {
        return 100;
    }

    @Override
    public float getMaxDurabilityMultiplier() {
        // The current Flint material has 128 durability. The IIS starter tools had 64.
        return 0.5F;
    }

    @Override
    public float getSpeedMultiplier() {
        return kind == Kind.AXE ? 2.0F : 1.0F;
    }

    @Override
    public boolean canBlock() {
        return kind == Kind.SWORD;
    }

    @Override
    public boolean isWeapon() {
        return kind == Kind.SWORD || kind == Kind.AXE;
    }

    @Override
    public String getToolTypeName() {
        return kind.harvestTool;
    }

    @Override
    public boolean isMinableBlock(Block block, int metadata) {
        String tool = block.getHarvestTool(metadata);
        if (getToolTypeName().equals(tool)) return true;
        Material material = block.getMaterial();
        return switch (kind) {
            case SWORD -> material == Material.leaves || material == Material.gourd || material == Material.vine
                || material == Material.web || material == Material.cloth || material == Material.carpet
                || material == Material.plants || material == Material.cactus || material == Material.cake
                || material == Material.tnt || material == Material.sponge;
            case PICKAXE -> material == Material.rock || material == Material.iron || material == Material.anvil
                || material == Material.glass;
            case SHOVEL -> material == Material.sand || material == Material.grass || material == Material.ground
                || material == Material.snow || material == Material.clay;
            case AXE -> material == Material.wood || (tool == null && material.isToolNotRequired());
            case HOE -> material == Material.gourd;
        };
    }

    @Override
    public int convertBlockDrops(List<ItemStack> drops, ItemStack stack, EntityPlayer player, Block block, int x,
        int y, int z, int metadata, int fortune, boolean silkTouch, BlockEvent.HarvestDropsEvent event) {
        if (kind != Kind.AXE || !GregTechAPI.sTimber || player.isSneaking()
            || !OrePrefixes.log.contains(new ItemStack(block, 1, metadata))) return 0;
        World world = player.worldObj;
        int count = 0;
        for (int above = y + 1; above < world.getHeight() && world.getBlock(x, above, z) == block; above++) {
            if (!world.func_147480_a(x, above, z, true)) break;
            count++;
        }
        return count;
    }

    @Override
    public IIconContainer getIcon(boolean toolHead, ItemStack stack) {
        if (toolHead) return head;
        return kind == Kind.SWORD ? Textures.ItemIcons.HANDLE_SWORD
            : Materials.Wood.mIconSet.mTextures[OrePrefixes.stick.getTextureIndex()];
    }

    @Override
    public short[] getRGBa(boolean toolHead, ItemStack stack) {
        return toolHead ? Materials.Flint.mRGBa : Materials.Wood.mRGBa;
    }

    @Override
    public void onStatsAddedToTool(MetaGeneratedTool item, int id) {
        if (kind == Kind.HOE) item.addItemBehavior(id, new BehaviourIISHoe());
    }

    @Override
    public void onToolCrafted(ItemStack stack, EntityPlayer player) {
        super.onToolCrafted(stack, player);
        if (kind.achievement != null) player.triggerAchievement(kind.achievement);
        if (kind == Kind.PICKAXE) player.triggerAchievement(AchievementList.buildBetterPickaxe);
    }
}
