package gregtech.common.iis;

import net.minecraft.entity.player.EntityPlayerMP;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.planets.asteroids.schematic.SchematicTier3Rocket;
import micdoodle8.mods.galacticraft.planets.mars.schematic.SchematicTier2Rocket;

/** Mirror learned NASA pages to the two dummy objectives created by BetterQuesting. */
public final class IISSchematicTracker {

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof EntityPlayerMP player)
            || player.ticksExisted % 40 != 0) return;

        GCPlayerStats stats = GCPlayerStats.get(player);
        if (stats == null) return;
        for (var page : stats.unlockedSchematics) {
            if (page instanceof SchematicTier2Rocket) markLearned(player, "iisRocketT2");
            if (page instanceof SchematicTier3Rocket) markLearned(player, "iisRocketT3");
        }
    }

    private static void markLearned(EntityPlayerMP player, String name) {
        var board = player.getWorldScoreboard();
        var objective = board.getObjective(name);
        if (objective == null) return;
        var score = board.func_96529_a(player.getCommandSenderName(), objective);
        if (score.getScorePoints() != 1) score.setScorePoints(1);
    }
}
