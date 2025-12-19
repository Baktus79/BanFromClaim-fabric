package no.vestlandetmc.bfc.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import no.vestlandetmc.bfc.BfcPlugin;
import no.vestlandetmc.bfc.config.ClaimConfigData;
import no.vestlandetmc.bfc.config.Messages;
import no.vestlandetmc.bfc.handler.MessageHandler;
import no.vestlandetmc.bfc.handler.Permissions;
import no.vestlandetmc.bfc.hooks.RegionHook;

import java.util.List;
import java.util.UUID;

public final class UnbfcCommand {

    private UnbfcCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("unbanfromclaim")
                .requires(source -> {
                    if (!(source.getEntity() instanceof ServerPlayer player)) {
                        return true; // console allowed (or false if you want to block)
                    }
                    return Permissions.canUse(player) && Permissions.canUnban(player);
                })
                .then(
                    Commands.argument("player", StringArgumentType.word())
                        .executes(ctx -> execute(
                            ctx.getSource(),
                            StringArgumentType.getString(ctx, "player")
                        ))
                )
        );
    }

    private static int execute(CommandSourceStack source, String targetName) {

        if (!(source.getEntity() instanceof ServerPlayer player)) {
            MessageHandler.sendConsole("&cThis command can only be used in-game.");
            return 0;
        }

        final RegionHook region = BfcPlugin.getHookManager().getActiveRegionHook();
        final String regionId = region.getRegionID(player);

        if (regionId == null) {
            MessageHandler.sendMessage(player, Messages.OUTSIDE_CLAIM);
            return 1;
        }

        final boolean allow =
                Permissions.isAdmin(player)
                || region.isOwner(player, regionId)
                || region.isManager(player.getUUID(), regionId);

        if (!allow) {
            MessageHandler.sendMessage(player, Messages.NO_ACCESS);
            return 1;
        }

        final ClaimConfigData data = BfcPlugin.getClaimConfig().get();
        final List<String> banned = data.bannedPlayers(regionId);

        if (banned == null || banned.isEmpty()) {
            MessageHandler.sendMessage(
                player,
                Messages.placeholders(
                    Messages.NOT_BANNED,
                    targetName,
                    player.getName().getString(),
                    null
                )
            );
            return 1;
        }

        final String claimOwner = region.getClaimOwnerName(regionId);

        for (String uuidString : banned) {
            final UUID uuid = UUID.fromString(uuidString);

            final String name =
                player.server.getProfileCache()
                    .get(uuid)
                    .map(profile -> profile.getName())
                    .orElse(null);

            // clean orphaned UUIDs
            if (name == null) {
                if (data.setClaimData(regionId, uuidString, false)) {
                    BfcPlugin.getClaimConfig().save();
                }
                continue;
            }

            if (name.equalsIgnoreCase(targetName)) {

                if (data.setClaimData(regionId, uuidString, false)) {
                    BfcPlugin.getClaimConfig().save();
                }

                MessageHandler.sendMessage(
                    player,
                    Messages.placeholders(
                        Messages.UNBANNED,
                        name,
                        player.getName().getString(),
                        claimOwner
                    )
                );

                final ServerPlayer online =
                    player.server.getPlayerList().getPlayer(uuid);

                if (online != null) {
                    MessageHandler.sendMessage(
                        online,
                        Messages.placeholders(
                            Messages.UNBANNED_TARGET,
                            name,
                            player.getName().getString(),
                            claimOwner
                        )
                    );
                }

                return 1;
            }
        }

        MessageHandler.sendMessage(
            player,
            Messages.placeholders(
                Messages.NOT_BANNED,
                targetName,
                player.getName().getString(),
                null
            )
        );

        return 1;
    }
}
