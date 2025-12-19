package no.vestlandetmc.bfc.config;

public final class Messages {

    public static String
            NO_ARGUMENTS,
            UNVALID_PLAYERNAME,
            OUTSIDE_CLAIM,
            BAN_SELF,
            BAN_OWNER,
            PROTECTED,
            NO_ACCESS,
            BANNED,
            BANNED_TARGET,
            ALREADY_BANNED,
            UNBANNED,
            UNBANNED_TARGET,
            NOT_BANNED,
            UNVALID_NUMBER,
            LIST_HEADER,
            LIST_EMPTY,
            TITLE_MESSAGE,
            SUBTITLE_MESSAGE,
            BAN_ALL,
            UNBAN_ALL,
            LIST_BAN_ALL,
            KICK_SELF,
            KICK_OWNER,
            KICKED,
            KICKED_TARGET;

    public static void initialize(MessagesConfigData d) {
        NO_ARGUMENTS = d.noArguments;
        UNVALID_PLAYERNAME = d.unvalidPlayername;
        OUTSIDE_CLAIM = d.outsideClaim;
        BAN_SELF = d.banSelf;
        BAN_OWNER = d.banOwner;
        PROTECTED = d.protectedPlayer;
        NO_ACCESS = d.noAccess;
        BANNED = d.banned;
        BANNED_TARGET = d.bannedTarget;
        ALREADY_BANNED = d.alreadyBanned;
        UNBANNED = d.unbanned;
        UNBANNED_TARGET = d.unbannedTarget;
        NOT_BANNED = d.notBanned;
        UNVALID_NUMBER = d.unvalidNumber;
        LIST_HEADER = d.listHeader;
        LIST_EMPTY = d.listEmpty;
        TITLE_MESSAGE = d.titleMessage;
        SUBTITLE_MESSAGE = d.subtitleMessage;
        BAN_ALL = d.banAll;
        UNBAN_ALL = d.unbanAll;
        LIST_BAN_ALL = d.listBanAll;
        KICK_SELF = d.kickSelf;
        KICK_OWNER = d.kickOwner;
        KICKED = d.kicked;
        KICKED_TARGET = d.kickedTarget;
    }

    public static String placeholders(
            String message,
            String target,
            String source,
            String claimOwner
    ) {
        if (message == null) {
            return "";
        }

        return message
            .replace("%target%", target != null ? target : "")
            .replace("%source%", source != null ? source : "")
            .replace("%claimowner%", claimOwner != null ? claimOwner : "");
    }

}
