package no.vestlandetmc.bfc.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import no.vestlandetmc.bfc.BfcPlugin;
import no.vestlandetmc.bfc.config.BfcConfigData;
import no.vestlandetmc.bfc.config.Messages;
import no.vestlandetmc.bfc.handler.MessageHandler;
import no.vestlandetmc.bfc.handler.Permissions;
import no.vestlandetmc.bfc.hooks.RegionHook;
import no.vestlandetmc.bfc.utils.LocationFinder;
import no.vestlandetmc.bfc.utils.TeleportUtil;

import com.griefdefender.api.GriefDefender;

public final class KfcCommand {

    private KfcCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("kickfromclaim")
                .requires(source -> {
                    if (!(source.getEntity() instanceof ServerPlayer player)) {
                        return true; // console allowed
                    }
                    return Permissions.canUse(player) && Permissions.canKick(player);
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

        final ServerPlayer target =
            player.server.getPlayerList().getPlayerByName(targetName);

        if (target == null) {
            MessageHandler.sendMessage(
                player,
                Messages.placeholders(
                    Messages.UNVALID_PLAYERNAME,
                    targetName,
                    player.getName().getString(),
                    null
                )
            );
            return 1;
        }

        if (target.getUUID().equals(player.getUUID())) {
            MessageHandler.sendMessage(player, Messages.KICK_SELF);
            return 1;
        }

        if (region.isOwner(target, regionId)) {
            MessageHandler.sendMessage(player, Messages.KICK_OWNER);
            return 1;
        }

        if (target.hasPermissions(2)) {
            MessageHandler.sendMessage(
                player,
                Messages.placeholders(
                    Messages.PROTECTED,
                    target.getName().getString(),
                    null,
                    null
                )
            );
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

        final String claimOwner = region.getClaimOwnerName(regionId);

        if (region.isInsideRegion(target, regionId)) {

            final var greater = region.getGreaterBoundaryCorner(regionId);
            final var lesser = region.getLesserBoundaryCorner(regionId);
            final int radius = region.sizeRadius(regionId);

            final LocationFinder finder =
                new LocationFinder(
                    greater,
                    lesser,
                    target.serverLevel(),
                    radius
                );

            final BfcConfigData config = BfcPlugin.getGlobalConfig().get();

            GriefDefender.getScheduler().runTaskAsynchronously(
                BfcPlugin.getModContainer(),
                () -> finder.iterateCircumferences((level, pos) -> {

                    if (pos == null) {
                        if (config.safeLocation == null) {
                            final var spawn = level.getSharedSpawnPos();
                            target.teleportTo(
                                level,
                                spawn.getX() + 0.5,
                                spawn.getY(),
                                spawn.getZ() + 0.5,
                                target.getYRot(),
                                target.getXRot()
                            );
                        } else {
                            if (!TeleportUtil.teleportToSafeLocation(target, config.safeLocation)) {
                                final var spawn = level.getSharedSpawnPos();
                                target.teleportTo(
                                    level,
                                    spawn.getX() + 0.5,
                                    spawn.getY(),
                                    spawn.getZ() + 0.5,
                                    target.getYRot(),
                                    target.getXRot()
                                );
                            }
                        }
                    } else {
                        target.teleportTo(
                            level,
                            pos.getX() + 0.5,
                            pos.getY(),
                            pos.getZ() + 0.5,
                            target.getYRot(),
                            target.getXRot()
                        );
                    }

                    MessageHandler.sendMessage(
                        target,
                        Messages.placeholders(
                            Messages.KICKED_TARGET,
                            target.getName().getString(),
                            player.getName().getString(),
                            claimOwner
                        )
                    );
                })
            );
        }

        MessageHandler.sendMessage(
            player,
            Messages.placeholders(
                Messages.KICKED,
                target.getName().getString(),
                null,
                null
            )
        );

        return 1;
    }
}
