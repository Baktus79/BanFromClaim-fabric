package no.vestlandetmc.bfc.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;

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

public final class BfcListCommand {

    private static final int PAGE_SIZE = 5;

    private BfcListCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("banfromclaimlist")
                .requires(source -> {
                    if (!(source.getEntity() instanceof ServerPlayer player)) {
                        return true; // console allowed
                    }
                    return Permissions.canUse(player) && Permissions.canList(player);
                })
                .executes(ctx -> execute(ctx.getSource(), 1))
                .then(
                    Commands.argument("page", IntegerArgumentType.integer(1))
                        .executes(ctx -> execute(
                            ctx.getSource(),
                            IntegerArgumentType.getInteger(ctx, "page")
                        ))
                )
        );
    }

    private static int execute(CommandSourceStack source, int page) {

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

        final ClaimConfigData claimData = BfcPlugin.getClaimConfig().get();

        MessageHandler.sendMessage(
            player,
            Messages.placeholders(
                Messages.LIST_HEADER,
                null,
                player.getName().getString(),
                region.getClaimOwnerName(regionId)
            )
        );

        if (claimData.isAllBanned(regionId)) {
            MessageHandler.sendMessage(player, Messages.LIST_BAN_ALL);
            return 1;
        }

        final List<String> banned = claimData.bannedPlayers(regionId);

        if (banned == null || banned.isEmpty()) {
            MessageHandler.sendMessage(
                player,
                Messages.placeholders(
                    Messages.LIST_EMPTY,
                    null,
                    player.getName().getString(),
                    region.getClaimOwnerName(regionId)
                )
            );
            return 1;
        }

        final int totalPages = Math.max(1, (int) Math.ceil(banned.size() / (double) PAGE_SIZE));
        final int currentPage = Math.min(page, totalPages);

        final int from = (currentPage - 1) * PAGE_SIZE;
        final int to = Math.min(from + PAGE_SIZE, banned.size());

        for (int i = from; i < to; i++) {
            final String uuidStr = banned.get(i);
            final String name = resolveName(player, uuidStr);
            MessageHandler.sendMessage(player, "&6" + name);
        }

        MessageHandler.sendMessage(player, "");
        MessageHandler.sendMessage(
            player,
            "&e<--- [&6" + currentPage + "\\" + totalPages + "&e] --->"
        );

        return 1;
    }

    private static String resolveName(ServerPlayer viewer, String uuidStr) {
        try {
            final UUID uuid = UUID.fromString(uuidStr);

            final ServerPlayer online =
                viewer.server.getPlayerList().getPlayer(uuid);

            if (online != null) {
                return online.getName().getString();
            }

            return viewer.server.getProfileCache()
                .get(uuid)
                .map(profile -> profile.getName())
                .orElse(uuidStr);

        } catch (IllegalArgumentException e) {
            return uuidStr;
        }
    }
}
