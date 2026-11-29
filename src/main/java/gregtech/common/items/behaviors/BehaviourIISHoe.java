package gregtech.common.items.behaviors;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.UseHoeEvent;

import cpw.mods.fml.common.eventhandler.Event;
import gregtech.api.items.MetaBaseItem;
import gregtech.api.items.MetaGeneratedTool;

public final class BehaviourIISHoe extends BehaviourNone {

    @Override
    public boolean onItemUse(MetaBaseItem item, ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
        int side, float hitX, float hitY, float hitZ) {
        if (!player.canPlayerEdit(x, y, z, side, stack)) return false;
        UseHoeEvent event = new UseHoeEvent(player, stack, world, x, y, z);
        if (MinecraftForge.EVENT_BUS.post(event)) return false;
        if (event.getResult() != Event.Result.ALLOW) {
            Block block = world.getBlock(x, y, z);
            if (side == 0 || !world.isAirBlock(x, y + 1, z) || (block != Blocks.grass && block != Blocks.dirt)) {
                return false;
            }
            world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, Blocks.farmland.stepSound.getStepResourcePath(),
                (Blocks.farmland.stepSound.getVolume() + 1.0F) / 2.0F, Blocks.farmland.stepSound.getPitch() * 0.8F);
            if (!world.isRemote) world.setBlock(x, y, z, Blocks.farmland);
        }
        if (!world.isRemote && !player.capabilities.isCreativeMode) ((MetaGeneratedTool) item).doDamage(stack, 100);
        return true;
    }
}
