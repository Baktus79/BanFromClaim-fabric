package no.vestlandetmc.bfc.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;

public final class SafeLocationCheck {

    private SafeLocationCheck() {}

    /**
     * Checks if a block position is safe to stand on
     * (solid ground with two breathable blocks above).
     *
     * @param level The world
     * @param pos   The base block position
     * @return true if safe
     */
    public static boolean isSafe(ServerLevel level, BlockPos pos) {

        // Base block must be solid
        if (!isSolid(level, pos)) {
            return false;
        }

        // Feet block must be breathable
        final BlockPos feet = pos.above();
        if (isSolid(level, feet)) {
            return false;
        }

        // Head block must be breathable
        final BlockPos head = feet.above();
        if (isSolid(level, head)) {
            return false;
        }

        // Block below must also be solid (not floating)
        if (!isSolid(level, pos.below())) {
            return false;
        }

        // Final check: inside world border
        final WorldBorder border = level.getWorldBorder();
        return border.isWithinBounds(pos);
    }

    /* ------------------------------------------------------------
     * Helpers
     * ------------------------------------------------------------ */

    private static boolean isSolid(ServerLevel level, BlockPos pos) {
        final BlockState state = level.getBlockState(pos);

        // Liquid blocks are never safe
        if (!state.getFluidState().isEmpty()) {
            return false;
        }

        // Empty / air blocks are not solid
        return !state.isAir();
    }
}
