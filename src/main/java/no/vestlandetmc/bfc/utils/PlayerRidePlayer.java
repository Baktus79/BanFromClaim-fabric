package no.vestlandetmc.bfc.utils;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;

public final class PlayerRidePlayer {

    private PlayerRidePlayer() {}

    /**
     * Attempts to find a player riding another player by
     * checking block position overlap and Y-offset.
     *
     * @param player The base player
     * @return The passenger player, or null if none
     */
    public static ServerPlayer getPassenger(ServerPlayer player) {

        final MinecraftServer server = player.server;

        final BlockPos playerPos = player.blockPosition();
        final int xPlayer = playerPos.getX();
        final int yPlayer = playerPos.getY();
        final int zPlayer = playerPos.getZ();

        for (ServerPlayer target : server.getPlayerList().getPlayers()) {

            // Skip self
            if (target.getUUID().equals(player.getUUID())) {
                continue;
            }

            final BlockPos targetPos = target.blockPosition();
            final int xTarget = targetPos.getX();
            final int yTarget = targetPos.getY();
            final int zTarget = targetPos.getZ();

            // Same X/Z block and vertically above (within 4 blocks)
            if (xTarget == xPlayer
                    && zTarget == zPlayer
                    && yTarget > yPlayer
                    && yTarget < yPlayer + 4) {
                return target;
            }
        }

        return null;
    }
}
