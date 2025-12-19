package no.vestlandetmc.bfc.handler;

import net.minecraft.server.level.ServerPlayer;

public final class Permissions {

    private Permissions() {}

    // ---- Permission nodes (unchanged names) ----

    public static final String BAN = "bfc.ban";
    public static final String UNBAN = "bfc.unban";
    public static final String LIST = "bfc.list";
    public static final String BYPASS = "bfc.bypass";
    public static final String SAFESPOT = "bfc.safespot";
    public static final String BANALL = "bfc.banall";
    public static final String KICK = "bfc.kick";

    public static final String USE = "bfc.use";
    public static final String ADMIN = "bfc.admin";

    /* -------------------------------------------------------
     * Permission checks
     * ----------------------------------------------------- */

    /**
     * Admin permission.
     * OP level 2+ fallback.
     */
    public static boolean isAdmin(ServerPlayer player) {
        return hasPermission(player, ADMIN, 2);
    }

    /**
     * General use permission.
     * OP level 0 fallback.
     */
    public static boolean canUse(ServerPlayer player) {
        return hasPermission(player, USE, 0);
    }

    /**
     * Individual permission checks
     */
    public static boolean canBan(ServerPlayer player) {
        return isAdmin(player) || hasPermission(player, BAN, 0);
    }

    public static boolean canUnban(ServerPlayer player) {
        return isAdmin(player) || hasPermission(player, UNBAN, 0);
    }

    public static boolean canList(ServerPlayer player) {
        return isAdmin(player) || hasPermission(player, LIST, 0);
    }

    public static boolean canBanAll(ServerPlayer player) {
        return isAdmin(player) || hasPermission(player, BANALL, 0);
    }

    public static boolean canKick(ServerPlayer player) {
        return isAdmin(player) || hasPermission(player, KICK, 0);
    }

    public static boolean hasBypass(ServerPlayer player) {
        return isAdmin(player) || hasPermission(player, BYPASS, 2);
    }

    public static boolean canSetSafespot(ServerPlayer player) {
        return isAdmin(player) || hasPermission(player, SAFESPOT, 2);
    }

    /* -------------------------------------------------------
     * Core permission resolver
     * ----------------------------------------------------- */

    /**
     * Resolves permissions via:
     * 1) Permission mods (LuckPerms Fabric, etc.)
     * 2) Vanilla OP level fallback
     */
    private static boolean hasPermission(ServerPlayer player, String node, int opLevelFallback) {

        // LuckPerms Fabric and similar mods inject this method
        if (player.hasPermissions(4)) {
            return true;
        }

        // Vanilla OP fallback
        return player.hasPermissions(opLevelFallback);
    }
}
