package no.vestlandetmc.bfc.handler;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

public final class VanillaPermsHandler implements PermissionHandler {

    @Override
    public boolean hasPermission(ServerPlayer player, String permission, int opLevelFallback) {
        // Absolute admin override
        if (player.hasPermissions(4)) {
            return true;
        }

        // Vanilla OP fallback
        return player.hasPermissions(opLevelFallback);
    }

    @Override
    public boolean hasPermission(CommandSourceStack source, String permission, int opLevelFallback) {
        // Console / non-player sources allowed
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            return true;
        }

        return hasPermission(player, permission, opLevelFallback);
    }
}
