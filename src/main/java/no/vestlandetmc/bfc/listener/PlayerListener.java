package no.vestlandetmc.bfc.listener;

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;

public final class PlayerListener {

    private PlayerListener() {}

    public static void register() {

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();

            // OP level 2 == Bukkit isOp()
            if (!player.hasPermissions(2)) {
                return;
            }
        });
    }
}
