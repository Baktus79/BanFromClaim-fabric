package no.vestlandetmc.bfc.listener;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class CombatMode {

    private static final ConcurrentHashMap<UUID, Long> TIME = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, UUID> ATTACKER = new ConcurrentHashMap<>();

    public CombatMode() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register(
            (LivingEntity entity, DamageSource source, float amount) -> {

                // Victim must be a player
                if (!(entity instanceof ServerPlayer victim)) {
                    return true;
                }

                // Attacker must be a player
                final Entity src = source.getEntity();
                if (!(src instanceof ServerPlayer attacker)) {
                    return true;
                }

                final UUID victimId = victim.getUUID();
                final UUID attackerId = attacker.getUUID();

                final long time = System.currentTimeMillis() / 1000;

                // Ignore repeat hits from same attacker (Spigot parity)
                if (ATTACKER.containsKey(victimId)
                        && ATTACKER.get(victimId).equals(attackerId)) {
                    return true;
                }

                TIME.put(victimId, time);
                ATTACKER.put(victimId, attackerId);

                // IMPORTANT: never cancel damage
                return true;
            }
        );
    }

    /* -------------------------------------------------------
     * Original static API (UNCHANGED)
     * ----------------------------------------------------- */

    public static UUID getAttacker(UUID uuid) {
        return ATTACKER.get(uuid);
    }

    public static long getTime(UUID uuid) {
        return TIME.getOrDefault(uuid, 0L);
    }

    public static void registerTime(UUID uuid, long time) {
        TIME.put(uuid, time);
    }

    public static void registerAttacker(UUID victim, UUID attacker) {
        ATTACKER.put(victim, attacker);
    }

    public static void removeTime(UUID uuid) {
        TIME.remove(uuid);
    }

    public static void removeAttacker(UUID victim) {
        ATTACKER.remove(victim);
    }

    public static ConcurrentHashMap<UUID, Long> getAllTime() {
        return TIME;
    }

    public static boolean isEmpty() {
        if (TIME.isEmpty() || ATTACKER.isEmpty()) {
            TIME.clear();
            ATTACKER.clear();
            return true;
        }
        return false;
    }

    public static boolean attackerContains(UUID uuid) {
        return ATTACKER.containsKey(uuid);
    }
}
