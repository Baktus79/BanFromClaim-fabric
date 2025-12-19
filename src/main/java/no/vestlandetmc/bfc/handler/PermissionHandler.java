package no.vestlandetmc.bfc.handler;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

public interface PermissionHandler {

    /**
     * Checks if a player has a permission.
     * 
     * @param player The player
     * @param permission The permission
     * @param opLevelFallback The fallback OP level
     * @return true if allowed
     */
    boolean hasPermission(ServerPlayer player, String permission, int opLevelFallback);

    /**
     * Checks if a command source has a permission.
     * 
     * @param source The command source
     * @param permission The permission
     * @param opLevelFallback The fallback OP level
     * @return true if allowed
     */
    boolean hasPermission(CommandSourceStack source, String permission, int opLevelFallback);
}