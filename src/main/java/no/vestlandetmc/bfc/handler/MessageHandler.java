package no.vestlandetmc.bfc.handler;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundClearTitlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import no.vestlandetmc.bfc.BfcPlugin;

import java.util.ArrayList;
import java.util.List;

public final class MessageHandler {

    public static final List<String> spamMessageClaim = new ArrayList<>();

    /* -----------------------------------------------------
     * Player messages
     * --------------------------------------------------- */

    public static void sendMessage(ServerPlayer player, String... messages) {
        for (String message : messages) {
            player.sendSystemMessage(colorize(message));
        }
    }

    public static void sendAction(ServerPlayer player, String message) {
        player.connection.send(
            new ClientboundSetActionBarTextPacket(colorize(message))
        );
    }

    public static void sendTitle(ServerPlayer player, String title, String subtitle) {
        sendTitle(player, title, subtitle, 3);
    }

    public static void sendTitle(ServerPlayer player, String title, String subtitle, int staySeconds) {

        player.connection.send(new ClientboundClearTitlesPacket(true));
        player.connection.send(new ClientboundSetTitlesAnimationPacket(
            20,                 // fade in
            staySeconds * 20,    // stay
            10                  // fade out
        ));

        player.connection.send(
            new ClientboundSetTitleTextPacket(colorize(title))
        );

        player.connection.send(
            new ClientboundSetSubtitleTextPacket(colorize(subtitle))
        );
    }

    /* -----------------------------------------------------
     * Broadcast / console
     * --------------------------------------------------- */

    public static void sendAnnounce(MinecraftServer server, String... messages) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            sendMessage(player, messages);
        }
    }

    public static void sendConsole(String... messages) {
        for (String message : messages) {
            BfcPlugin.LOGGER.info(stripColors(message));
        }
    }

    /* -----------------------------------------------------
     * Utilities
     * --------------------------------------------------- */

    public static Component colorize(String message) {
        // Simple &-code support
        return Component.literal(translateColorCodes(message));
    }

    private static String translateColorCodes(String message) {
        return message
                .replace("&0", ChatFormatting.BLACK.toString())
                .replace("&1", ChatFormatting.DARK_BLUE.toString())
                .replace("&2", ChatFormatting.DARK_GREEN.toString())
                .replace("&3", ChatFormatting.DARK_AQUA.toString())
                .replace("&4", ChatFormatting.DARK_RED.toString())
                .replace("&5", ChatFormatting.DARK_PURPLE.toString())
                .replace("&6", ChatFormatting.GOLD.toString())
                .replace("&7", ChatFormatting.GRAY.toString())
                .replace("&8", ChatFormatting.DARK_GRAY.toString())
                .replace("&9", ChatFormatting.BLUE.toString())
                .replace("&a", ChatFormatting.GREEN.toString())
                .replace("&b", ChatFormatting.AQUA.toString())
                .replace("&c", ChatFormatting.RED.toString())
                .replace("&d", ChatFormatting.LIGHT_PURPLE.toString())
                .replace("&e", ChatFormatting.YELLOW.toString())
                .replace("&f", ChatFormatting.WHITE.toString())
                .replace("&l", ChatFormatting.BOLD.toString())
                .replace("&o", ChatFormatting.ITALIC.toString())
                .replace("&n", ChatFormatting.UNDERLINE.toString())
                .replace("&m", ChatFormatting.STRIKETHROUGH.toString())
                .replace("&r", ChatFormatting.RESET.toString());
    }

    private static String stripColors(String message) {
        return message.replaceAll("&[0-9a-fk-or]", "");
    }

    /* -----------------------------------------------------
     * Placeholder helper (ported verbatim)
     * --------------------------------------------------- */

    public static String placeholders(String message, String time, String tpName, String tp1, String tp2) {
        return message
                .replace("%time%", time)
                .replace("%tpname%", tpName)
                .replace("%teleport1%", tp1)
                .replace("%teleport2%", tp2);
    }
}
