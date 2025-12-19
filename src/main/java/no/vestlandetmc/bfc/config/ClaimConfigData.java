package no.vestlandetmc.bfc.config;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import java.util.*;

@ConfigSerializable
public class ClaimConfigData {

    // claimId -> banned UUIDs
    @Setting("claim-bans")
    public Map<String, Set<String>> claimBans = new HashMap<>();

    // claimId -> ban-all flag
    @Setting("ban-all")
    public Map<String, Boolean> banAll = new HashMap<>();

    /* ---------------------------------------------------------------------
     * Public API (parity with Spigot ClaimData)
     * ------------------------------------------------------------------- */

    /**
     * Add or remove a ban for a claim.
     *
     * @return true if data changed
     */
    public boolean setClaimData(String claimID, String bannedUUID, boolean add) {
        if (add) {
            return addBan(claimID, bannedUUID);
        } else {
            return removeBan(claimID, bannedUUID);
        }
    }

    /**
     * Remove all data for a claim.
     *
     * @return true if data changed
     */
    public boolean removeClaimData(String claimID) {
        return claimBans.remove(claimID) != null;
    }

    /**
     * Remove ban-all flag for a claim.
     *
     * @return true if data changed
     */
    public boolean removeBanAll(String claimID) {
        return banAll.remove(claimID) != null;
    }

    /**
     * Change a claim ID (used when GD regenerates IDs).
     */
    public void changeRegionID(String oldID, String newID) {
        if (!claimBans.containsKey(oldID) && !banAll.containsKey(oldID)) {
            return;
        }

        if (claimBans.containsKey(oldID)) {
            claimBans.put(newID, claimBans.remove(oldID));
        }

        if (banAll.containsKey(oldID)) {
            banAll.put(newID, banAll.remove(oldID));
        }
    }

    /**
     * Toggle ban-all for a claim.
     */
    public void toggleBanAll(String claimID) {
        banAll.put(claimID, !isAllBanned(claimID));
    }

    public boolean isAllBanned(String claimID) {
        return banAll.getOrDefault(claimID, false);
    }

    public boolean checkClaim(String claimID) {
        return claimBans.containsKey(claimID) || banAll.containsKey(claimID);
    }

    /**
     * Returns a copy of banned UUIDs, or null if none exist (Spigot parity).
     */
    public List<String> bannedPlayers(String claimID) {
        final Set<String> set = claimBans.get(claimID);
        return (set == null || set.isEmpty()) ? null : new ArrayList<>(set);
    }

    /* ---------------------------------------------------------------------
     * Internal helpers
     * ------------------------------------------------------------------- */

    private boolean addBan(String claimID, String bannedUUID) {
        final Set<String> set =
            claimBans.computeIfAbsent(claimID, k -> new HashSet<>());

        if (set.contains(bannedUUID)) {
            return false;
        }

        set.add(bannedUUID);
        return true;
    }

    private boolean removeBan(String claimID, String bannedUUID) {
        final Set<String> set = claimBans.get(claimID);
        if (set == null) {
            return false;
        }

        final boolean removed = set.remove(bannedUUID);

        if (set.isEmpty()) {
            claimBans.remove(claimID);
        }

        return removed;
    }

    private boolean exists(String claimID, String bannedUUID) {
        final Set<String> set = claimBans.get(claimID);
        return set != null && set.contains(bannedUUID);
    }
}
