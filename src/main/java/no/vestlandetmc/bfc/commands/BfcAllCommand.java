package no.vestlandetmc.bfc.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import no.vestlandetmc.bfc.BfcPlugin;
import no.vestlandetmc.bfc.config.ClaimConfigData;
import no.vestlandetmc.bfc.config.Messages;
import no.vestlandetmc.bfc.handler.MessageHandler;
import no.vestlandetmc.bfc.handler.Permissions;
import no.vestlandetmc.bfc.hooks.RegionHook;

public final class BfcAllCommand {

    private BfcAllCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("banfromclaimall")
                // only ensure this is a player, not console
                .requires(source -> {
                    if (!(source.getEntity() instanceof ServerPlayer player)) {
                        return true; // console allowed
                    }
                    return Permissions.canUse(player) && Permissions.canBanAll(player);
                })
                .executes(ctx -> execute(ctx.getSource()))
        );
    }

    private static int execute(CommandSourceStack source) {

        if (!(source.getEntity() instanceof ServerPlayer player)) {
            MessageHandler.sendConsole("&cThis command can only be used in-game.");
            return 0;
        }

        final RegionHook region = BfcPlugin.getHookManager().getActiveRegionHook();
        if (region == null) {
            MessageHandler.sendMessage(player, Messages.NO_ACCESS);
            return 1;
        }

        final String regionId = region.getRegionID(player);
        if (regionId == null) {
            MessageHandler.sendMessage(player, Messages.OUTSIDE_CLAIM);
            return 1;
        }

        final boolean allowBan =
                Permissions.isAdmin(player)
                || region.isOwner(player, regionId)
                || region.isManager(player.getUUID(), regionId);

        if (!allowBan) {
            MessageHandler.sendMessage(player, Messages.NO_ACCESS);
            return 1;
        }

        final ClaimConfigData claimData = BfcPlugin.getClaimConfig().get();

        claimData.toggleBanAll(regionId);

        BfcPlugin.getClaimConfig().save();

        if (claimData.isAllBanned(regionId)) {
            MessageHandler.sendMessage(player, Messages.BAN_ALL);
        } else {
            MessageHandler.sendMessage(player, Messages.UNBAN_ALL);
        }

        return 1;
    }
}
