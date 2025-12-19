package no.vestlandetmc.bfc.utils;

import com.griefdefender.api.GriefDefender;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import no.vestlandetmc.bfc.BfcPlugin;
import no.vestlandetmc.bfc.handler.CallbackReturnLocation;
import no.vestlandetmc.bfc.hooks.RegionHook;

import java.util.Random;

public final class LocationFinder {

    private final BlockPos center;
    private final ServerLevel level;
    private int radius;

    private static final Random RANDOM = new Random();

    public LocationFinder(
            BlockPos corner1,
            BlockPos corner2,
            ServerLevel level,
            int startRadius
    ) {
        this.center = findCenter(corner1, corner2);
        this.level = level;
        this.radius = startRadius;
    }

    /**
     * Runs asynchronously.
     * Callback is executed synchronously on the server thread.
     */
    public void iterateCircumferences(CallbackReturnLocation callback) {

        GriefDefender.getScheduler().runTaskAsynchronously(
            BfcPlugin.getModContainer(),
            () -> {

                BlockPos result = null;

                final int maxCircleIterations = 10;
                final int checkLocationsPerCircle = 4;
                final int maxSafeFailures = 5;

                int safeChecks = 0;

                outer:
                for (int i = 0; i < maxCircleIterations; i++) {

                    radius *= 2;

                    for (int j = 0; j < checkLocationsPerCircle; j++) {

                        final BlockPos candidate =
                                randomCircumferencePos(center, radius);

                        if (!hasClaim(candidate)) {

                            safeChecks++;

                            final BlockPos top =
                                    level.getHeightmapPos(
                                        Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                        candidate
                                    );

                            if (SafeLocationCheck.isSafe(level, top)) {
                                result = top.above();
                                break outer;
                            }

                            if (safeChecks < maxSafeFailures) {
                                j = -1; // retry this ring
                            }
                        }
                    }

                    if (i == maxCircleIterations - 1) {
                        result = null;
                    }
                }

                final BlockPos finalResult = result;

                GriefDefender.getScheduler().runTask(
                    BfcPlugin.getModContainer(),
                    () -> callback.onDone(level, finalResult)
                );
            }
        );
    }

    /* ------------------------------------------------------------
     * Helpers
     * ------------------------------------------------------------ */

    private BlockPos randomCircumferencePos(BlockPos center, int radius) {
        final double angle = RANDOM.nextDouble() * Math.PI * 2;
        final int x = center.getX() + (int) Math.round(Math.cos(angle) * radius);
        final int z = center.getZ() + (int) Math.round(Math.sin(angle) * radius);
        return new BlockPos(x, center.getY(), z);
    }

    private static BlockPos findCenter(BlockPos a, BlockPos b) {
        final int minX = Math.min(a.getX(), b.getX());
        final int maxX = Math.max(a.getX(), b.getX());
        final int minZ = Math.min(a.getZ(), b.getZ());
        final int maxZ = Math.max(a.getZ(), b.getZ());

        return new BlockPos(
            minX + (maxX - minX) / 2,
            64,
            minZ + (maxZ - minZ) / 2
        );
    }

    private boolean hasClaim(BlockPos pos) {
        final RegionHook hook = BfcPlugin.getHookManager().getActiveRegionHook();
        return hook.getRegionID(level, pos) != null;
    }
}
