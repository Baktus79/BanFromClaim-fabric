package no.vestlandetmc.bfc.utils;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import no.vestlandetmc.bfc.config.BfcConfigData;

public final class TeleportUtil {

    private TeleportUtil() {}

    public static boolean teleportToSafeLocation(
            ServerPlayer player,
            BfcConfigData.SafeLocation safe
    ) {
        if (safe == null || safe.world == null) {
            return false;
        }

        final ResourceLocation id = ResourceLocation.tryParse(safe.world);
        if (id == null) {
            return false;
        }

        final ResourceKey<Level> dimension =
            ResourceKey.create(Registries.DIMENSION, id);

        final ServerLevel level = player.server.getLevel(dimension);

        if (level == null) {
            return false;
        }

        player.teleportTo(
            level,
            safe.x + 0.5,
            safe.y,
            safe.z + 0.5,
            safe.yaw,
            player.getXRot()
        );

        return true;
    }
}
