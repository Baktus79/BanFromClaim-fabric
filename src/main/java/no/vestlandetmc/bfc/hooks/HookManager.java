package no.vestlandetmc.bfc.hooks;

import net.fabricmc.loader.api.FabricLoader;
import no.vestlandetmc.bfc.BfcPlugin;

public class HookManager {

    private final RegionHook activeRegionHook;

    public HookManager() {

        if (FabricLoader.getInstance().isModLoaded("griefdefender")) {
            this.activeRegionHook = new GriefDefenderHook();
            BfcPlugin.LOGGER.info("[BanFromClaim] GriefDefender detected and hooked.");
        } else {
            this.activeRegionHook = null;
            BfcPlugin.LOGGER.warn("[BanFromClaim] GriefDefender not found. BanFromClaim features will be disabled.");
        }
    }

    public RegionHook getActiveRegionHook() {
        return this.activeRegionHook;
    }

    public boolean hasRegionHook() {
        return this.activeRegionHook != null;
    }
}
