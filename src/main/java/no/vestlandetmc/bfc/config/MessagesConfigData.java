package no.vestlandetmc.bfc.config;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Setting;

@ConfigSerializable
public class MessagesConfigData {

    @Setting("no-arguments")
    public String noArguments = "&cYou have to type in a player name.";

    @Setting("unvalid-playername")
    public String unvalidPlayername = "&c%target% is not a valid player name.";

    @Setting("outside-claim")
    public String outsideClaim = "&cPlease make sure you are standing inside your claim.";

    @Setting("ban-self")
    public String banSelf = "&cYou can not banish yourself.";

    @Setting("ban-owner")
    public String banOwner = "&cYou can not banish the owner of this claim.";

    @Setting("protected")
    public String protectedPlayer = "&4%target% &cis protected from BanFromClaim.";

    @Setting("no-access")
    public String noAccess = "&cThis is not your claim or you do not have PermissionTrust.";

    @Setting("banned")
    public String banned = "&6%target% &ehas been banish from your claim!";

    @Setting("banned-target")
    public String bannedTarget = "&cYou have been banned from &4%claimowner%''s &cclaim by &4%source%&c.";

    @Setting("already-banned")
    public String alreadyBanned = "&cThis player is already banned from your claim.";

    @Setting("unbanned")
    public String unbanned = "&6%target% &ehas been unbanned from your claim!";

    @Setting("unbanned-target")
    public String unbannedTarget = "&eYou have been unbanned from &6%claimowner%''s &eclaim by &6%source%&e.";

    @Setting("not-banned")
    public String notBanned = "&4%target% &cis not a valid player name or not banned at your claim.";

    @Setting("unvalid-number")
    public String unvalidNumber = "&cType a valid number.";

    @Setting("list-header")
    public String listHeader = "&e-- === [ &6%claimowner%''s Claim - Banned Players &e] === --";

    @Setting("list-empty")
    public String listEmpty = "&cThere are no banned players in this claim.";

    @Setting("title-message")
    public String titleMessage = "&4BANNED";

    @Setting("subtitle-message")
    public String subtitleMessage = "&cYou are banned from this claim";

    @Setting("ban-all")
    public String banAll = "&eYou are now banning all players.";

    @Setting("unban-all")
    public String unbanAll = "&eYou no longer ban all players, normal banlist apply.";

    @Setting("list-ban-all")
    public String listBanAll = "&a--->All players are banned<---";

    @Setting("kick-self")
    public String kickSelf = "&cYou can not kick yourself.";

    @Setting("kick-owner")
    public String kickOwner = "&cYou can not kick the owner of this claim.";

    @Setting("kicked")
    public String kicked = "&6%target% &ehas been kicked from your claim!";

    @Setting("kicked-target")
    public String kickedTarget = "&cYou have been kicked from &4%claimowner%''s &cclaim by &4%source%&c.";

    /* ---------------- Helper ---------------- */

    public String applyPlaceholders(String message, String target, String source, String claimOwner) {
        return message
                .replace("%target%", target)
                .replace("%source%", source)
                .replace("%claimowner%", claimOwner);
    }
}
