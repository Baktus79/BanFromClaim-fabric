package no.vestlandetmc.bfc.handler;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

@FunctionalInterface
public interface CallbackReturnLocation {

    /**
     * Called on the server thread when a safe location search completes.
     *
     * @param level The world the location belongs to
     * @param pos   The safe position, or null if none was found
     */
    void onDone(ServerLevel level, BlockPos pos);
}
