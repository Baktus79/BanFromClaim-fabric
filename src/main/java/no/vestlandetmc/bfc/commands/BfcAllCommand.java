package no.vestlandetmc.bfc.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import no.vestlandetmc.bfc.BfcPlugin;
import no.vestlandetmc.bfc.config.ClaimConfigData;
import no.vestlandetmc.bfc.config.Messages;
import no.vestlandetmc.bfc.handler.MessageHandler;
import no.vestlandetmc.bfc.hooks.RegionHook;

public final class BfcAllCommand {

    private BfcAllCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("banfromclaimall")
                .requires(source -> source.hasPermission(0))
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
                source.hasPermission(2)
                || region.isOwner(player, regionId)
                || region.isManager(player.getUUID(), regionId);

        if (!allowBan) {
            MessageHandler.sendMessage(player, Messages.NO_ACCESS);
            return 1;
        }

        final ClaimConfigData claimData = BfcPlugin.getClaimConfig().get();

        // ✅ correct method
        claimData.toggleBanAll(regionId);

        // ✅ persist change
        BfcPlugin.getClaimConfig().save();

        if (claimData.isAllBanned(regionId)) {
            MessageHandler.sendMessage(player, Messages.BAN_ALL);
        } else {
            MessageHandler.sendMessage(player, Messages.UNBAN_ALL);
        }

        return 1;
    }
}
