package no.vestlandetmc.bfc.handler;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.luckperms.api.query.QueryOptions;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

public final class LuckPermsHandler implements PermissionHandler {

    private final LuckPerms luckPerms;

    public LuckPermsHandler() {
        this.luckPerms = LuckPermsProvider.get();
    }

    @Override
    public boolean hasPermission(ServerPlayer player, String permission, int opLevelFallback) {
        // Absolute OP override
        if (player.hasPermissions(4)) {
            return true;
        }

        final User user = this.luckPerms
                .getUserManager()
                .getUser(player.getUUID());

        if (user == null) {
            // LP user not loaded → vanilla fallback
            return player.hasPermissions(opLevelFallback);
        }

        final QueryOptions queryOptions =
                this.luckPerms.getContextManager()
                        .getQueryOptions(user)
                        .orElse(QueryOptions.defaultContextualOptions());

        // LuckPerms permission check
        if (user.getCachedData()
                .getPermissionData(queryOptions)
                .checkPermission(permission)
                .asBoolean()) {
            return true;
        }

        // Final vanilla fallback
        return player.hasPermissions(opLevelFallback);
    }

    @Override
    public boolean hasPermission(CommandSourceStack source, String permission, int opLevelFallback) {
        // Console or non-player sources allowed
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            return true;
        }

        return hasPermission(player, permission, opLevelFallback);
    }
}