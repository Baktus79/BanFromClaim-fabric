package no.vestlandetmc.bfc.commands;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import no.vestlandetmc.bfc.BfcPlugin;
import no.vestlandetmc.bfc.config.BfcConfigData;
import no.vestlandetmc.bfc.handler.MessageHandler;
import no.vestlandetmc.bfc.handler.Permissions;

public final class SafeSpotCommand {

    private SafeSpotCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("bfcsafespot")
                .requires(source -> {
                    if (!(source.getEntity() instanceof ServerPlayer player)) {
                        return true; // console allowed (or false if you want to block)
                    }
                    return Permissions.canUse(player) && Permissions.canSetSafespot(player);
                })
                .executes(ctx -> execute(ctx.getSource()))
        );
    }

    private static int execute(CommandSourceStack source) {

        if (!(source.getEntity() instanceof ServerPlayer player)) {
            MessageHandler.sendConsole("&cYou cannot use this command from the console.");
            return 0;
        }

        // Store safespot
        final var config = BfcPlugin.getGlobalConfig().get();
        final var level = player.serverLevel();

        final BfcConfigData.SafeLocation safe = new BfcConfigData.SafeLocation();
        safe.world = level.dimension().location().toString();
        safe.x = player.getX();
        safe.y = player.getY();
        safe.z = player.getZ();
        safe.yaw = player.getYRot();

        config.safeLocation = safe;

        BfcPlugin.getGlobalConfig().save();


        MessageHandler.sendMessage(
            player,
            "&eCurrent location has been stored as a safespot."
        );

        return 1;
    }
}
