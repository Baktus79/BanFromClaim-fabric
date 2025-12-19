package no.vestlandetmc.bfc.hooks;

import com.griefdefender.api.Core;
import com.griefdefender.api.GriefDefender;
import com.griefdefender.api.claim.Claim;
import com.griefdefender.api.claim.TrustTypes;
import com.griefdefender.api.event.RemoveClaimEvent;

import com.griefdefender.lib.flowpowered.math.vector.Vector3i;
import com.griefdefender.lib.kyori.event.EventSubscriber;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import no.vestlandetmc.bfc.BfcPlugin;
import no.vestlandetmc.bfc.config.ClaimConfigData;

import org.checkerframework.checker.nullness.qual.NonNull;

import java.util.UUID;

public final class GriefDefenderHook implements RegionHook {

    private final Core core;

    public GriefDefenderHook() {
        this.core = GriefDefender.getCore();
        this.registerDeleteClaimEvent();
    }

    /* ---------------------------------------------------------
     * Region presence
     * --------------------------------------------------------- */

    @Override
    public boolean isInsideRegion(ServerPlayer player) {
        return this.getRegionID(player) != null;
    }

    @Override
    public boolean isInsideRegion(ServerPlayer player, String regionId) {
        final Claim claim = this.core.getClaim(UUID.fromString(regionId));
        if (claim == null) {
            return false;
        }
        final BlockPos pos = player.blockPosition();
        return claim.contains(pos.getX(), pos.getY(), pos.getZ());
    }

    @Override
    public boolean isInsideRegion(ServerLevel level, BlockPos pos) {
        return this.getRegionID(level, pos) != null;
    }

    @Override
    public boolean isInsideRegion(ServerLevel level, BlockPos pos, String regionId) {
        final Claim claim = this.core.getClaim(UUID.fromString(regionId));
        return claim != null && claim.contains(pos.getX(), pos.getY(), pos.getZ());
    }

    /* ---------------------------------------------------------
     * Region identity
     * --------------------------------------------------------- */

    @Override
    public String getRegionID(ServerPlayer player) {
        return this.getRegionID(player.serverLevel(), player.blockPosition());
    }

    @Override
    public String getRegionID(ServerLevel level, BlockPos pos) {
        final Claim claim =
                this.core.getClaimManager(GriefDefender.getCore().getWorldUniqueId(level))
                        .getClaimAt(Vector3i.from(pos.getX(), pos.getY(), pos.getZ()));

        return claim != null && !claim.isWilderness()
                ? claim.getUniqueId().toString()
                : null;
    }

    @Override
    public Object getRegion(ServerPlayer player) {
        return this.getRegion(player.serverLevel(), player.blockPosition());
    }

    @Override
    public Object getRegion(ServerLevel level, BlockPos pos) {
        final Claim claim =
                this.core.getClaimManager(GriefDefender.getCore().getWorldUniqueId(level))
                        .getClaimAt(Vector3i.from(pos.getX(), pos.getY(), pos.getZ()));

        return claim != null && !claim.isWilderness() ? claim : null;
    }

    /* ---------------------------------------------------------
     * Ownership / trust
     * --------------------------------------------------------- */

    @Override
    public boolean isOwner(ServerPlayer player, String regionId) {
        return this.isOwner(player.getUUID(), regionId);
    }

    @Override
    public boolean isOwner(UUID playerUuid, String regionId) {
        final Claim claim = this.core.getClaim(UUID.fromString(regionId));
        return claim != null && playerUuid.equals(claim.getOwnerUniqueId());
    }

    @Override
    public boolean isManager(UUID playerUuid, String regionId) {
        final Claim claim = this.core.getClaim(UUID.fromString(regionId));
        return claim != null
                && claim.getUserTrusts(TrustTypes.MANAGER).contains(playerUuid);
    }

    @Override
    public boolean hasTrust(UUID playerUuid, String regionId) {
        final Claim claim = this.core.getClaim(UUID.fromString(regionId));
        return claim != null && claim.isUserTrusted(playerUuid, TrustTypes.ACCESSOR);
    }

    /* ---------------------------------------------------------
     * Region metadata
     * --------------------------------------------------------- */

    @Override
    public UUID getOwnerID(String regionId) {
        final Claim claim = this.core.getClaim(UUID.fromString(regionId));
        return claim != null ? claim.getOwnerUniqueId() : null;
    }

    @Override
    public String getClaimOwnerName(String regionId) {
        final Claim claim = this.core.getClaim(UUID.fromString(regionId));
        return claim != null ? claim.getOwnerName() : "Unknown";
    }

    @Override
    public boolean regionExists(String regionId) {
        final Claim claim = this.core.getClaim(UUID.fromString(regionId));
        return claim != null && !claim.isWilderness();
    }

    /* ---------------------------------------------------------
     * Region bounds
     * --------------------------------------------------------- */

    @Override
    public BlockPos getGreaterBoundaryCorner(String regionId) {
        final Claim claim = this.core.getClaim(UUID.fromString(regionId));
        if (claim == null) {
            return null;
        }
        final Vector3i v = claim.getGreaterBoundaryCorner();
        return new BlockPos(v.getX(), 64, v.getZ());
    }

    @Override
    public BlockPos getLesserBoundaryCorner(String regionId) {
        final Claim claim = this.core.getClaim(UUID.fromString(regionId));
        if (claim == null) {
            return null;
        }
        final Vector3i v = claim.getLesserBoundaryCorner();
        return new BlockPos(v.getX(), 64, v.getZ());
    }

    @Override
    public int sizeRadius(String regionId) {
        final Claim claim = this.core.getClaim(UUID.fromString(regionId));
        return claim != null
                ? Math.max(claim.getLength(), claim.getWidth())
                : 0;
    }

    /* ---------------------------------------------------------
     * Claim removal cleanup
     * --------------------------------------------------------- */

    private void registerDeleteClaimEvent() {

        GriefDefender.getEventManager()
        .getBus()
        .subscribe(RemoveClaimEvent.class, new EventSubscriber<>() {

            @Override
            public void on(@NonNull RemoveClaimEvent event) {

                final ClaimConfigData data = BfcPlugin.getClaimConfig().get();
                final String claimId = event.getClaim().getUniqueId().toString();

                boolean changed = false;

                // remove banned players list
                if (data.claimBans.remove(claimId) != null) {
                    changed = true;
                }

                // remove ban-all flag
                if (data.banAll.remove(claimId) != null) {
                    changed = true;
                }

                // persist if anything changed
                if (changed) {
                    BfcPlugin.getClaimConfig().save();
                }
            }
        });
    }
}
