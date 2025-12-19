package no.vestlandetmc.bfc.hooks;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;

import java.util.UUID;

public interface RegionHook {

    /* ---------------------------------------------------------
     * Region presence
     * --------------------------------------------------------- */

    boolean isInsideRegion(ServerPlayer player);

    boolean isInsideRegion(ServerPlayer player, String regionId);

    boolean isInsideRegion(ServerLevel level, BlockPos pos);

    boolean isInsideRegion(ServerLevel level, BlockPos pos, String regionId);

    /* ---------------------------------------------------------
     * Region identity
     * --------------------------------------------------------- */

    String getRegionID(ServerPlayer player);

    String getRegionID(ServerLevel level, BlockPos pos);

    Object getRegion(ServerPlayer player);

    Object getRegion(ServerLevel level, BlockPos pos);

    /* ---------------------------------------------------------
     * Ownership / trust
     * --------------------------------------------------------- */

    boolean isOwner(UUID playerUuid, String regionId);

    boolean isOwner(ServerPlayer player, String regionId);

    boolean isManager(UUID playerUuid, String regionId);

    boolean hasTrust(UUID playerUuid, String regionId);

    /* ---------------------------------------------------------
     * Region metadata
     * --------------------------------------------------------- */

    UUID getOwnerID(String regionId);

    String getClaimOwnerName(String regionId);

    boolean regionExists(String regionId);

    /* ---------------------------------------------------------
     * Region bounds
     * --------------------------------------------------------- */

    BlockPos getGreaterBoundaryCorner(String regionId);

    BlockPos getLesserBoundaryCorner(String regionId);

    int sizeRadius(String regionId);
}
