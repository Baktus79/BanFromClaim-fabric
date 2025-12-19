package no.vestlandetmc.bfc.config;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Setting;

@ConfigSerializable
public class BfcConfigData {

    @Setting("combat-time")
    public long combatTime = 30;

    @Setting("combat-enabled")
    public boolean combatEnabled = true;

    @Setting("timer-enabled")
    public boolean timerEnabled = true;

    @Setting("kick-mode")
    public boolean kickMode = false;

    @Setting("safe-location")
    public SafeLocation safeLocation;

    @ConfigSerializable
    public static class SafeLocation {

        @Setting("world")
        public String world;

        @Setting("x")
        public double x;

        @Setting("y")
        public double y;

        @Setting("z")
        public double z;

        @Setting("yaw")
        public float yaw;
    }

    /* -------------------------------------------------
     * Helpers
     * ------------------------------------------------- */

    public boolean hasSafeLocation() {
        return safeLocation != null && safeLocation.world != null;
    }
}
