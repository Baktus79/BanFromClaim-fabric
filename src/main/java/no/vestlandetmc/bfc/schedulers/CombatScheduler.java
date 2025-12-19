package no.vestlandetmc.bfc.schedulers;

import com.griefdefender.api.GriefDefender;
import com.griefdefender.api.scheduler.Scheduler;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import no.vestlandetmc.bfc.BfcPlugin;
import no.vestlandetmc.bfc.config.BfcConfigData;
import no.vestlandetmc.bfc.handler.MessageHandler;
import no.vestlandetmc.bfc.listener.CombatMode;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class CombatScheduler {

    private static final long PERIOD_TICKS = 20L; // 1 second

    private CombatScheduler() {}

    public static void start(MinecraftServer server) {

        final Scheduler scheduler = GriefDefender.getScheduler();
        final BfcConfigData config = BfcPlugin.getGlobalConfig().get();

        scheduler.runTaskTimer(
            BfcPlugin.MOD_ID,          // plugin reference (any object)
            () -> tick(server, config),
            0L,
            PERIOD_TICKS
        );
    }

    private static void tick(MinecraftServer server, BfcConfigData config) {

        if (CombatMode.isEmpty()) {
            return;
        }

        final long now = System.currentTimeMillis() / 1000;

        final Iterator<Map.Entry<UUID, Long>> it =
                CombatMode.getAllTime().entrySet().iterator();

        while (it.hasNext()) {

            final Map.Entry<UUID, Long> combat = it.next();
            final UUID victimId = combat.getKey();
            final UUID attackerId = CombatMode.getAttacker(victimId);

            if (attackerId == null) {
                CombatMode.removeTime(victimId);
                CombatMode.removeAttacker(victimId);
                continue;
            }

            final ServerPlayer victim =
                    server.getPlayerList().getPlayer(victimId);
            final ServerPlayer attacker =
                    server.getPlayerList().getPlayer(attackerId);

            // Either player offline → cleanup
            if (victim == null || attacker == null) {
                CombatMode.removeTime(victimId);
                CombatMode.removeAttacker(victimId);
                continue;
            }

            final long combatTime = now - combat.getValue();
            final long combatLeft = config.combatTime - combatTime;

            // Combat expired → cleanup
            if (combatTime >= config.combatTime) {
                CombatMode.removeTime(victimId);
                CombatMode.removeAttacker(victimId);
                continue;
            }

            // Action bar timer
            if (config.timerEnabled) {
                MessageHandler.sendAction(
                    victim,
                    "&4&lVICTIM == " + combatLeft + " SEC =="
                );
                MessageHandler.sendAction(
                    attacker,
                    "&4&lATTACKER == " + combatLeft + " SEC =="
                );
            }
        }
    }
}
