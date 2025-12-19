package no.vestlandetmc.bfc.listener;

import com.griefdefender.api.GriefDefender;
import com.griefdefender.api.User;
import com.griefdefender.api.claim.Claim;
import com.griefdefender.api.claim.TrustTypes;
import com.griefdefender.api.event.BorderClaimEvent;
import com.griefdefender.lib.kyori.adventure.text.Component;
import com.griefdefender.lib.kyori.adventure.title.Title;
import com.griefdefender.lib.kyori.event.EventSubscriber;

import net.minecraft.server.level.ServerPlayer;
import no.vestlandetmc.bfc.BfcPlugin;
import no.vestlandetmc.bfc.config.ClaimConfigData;
import no.vestlandetmc.bfc.config.Messages;
import no.vestlandetmc.bfc.handler.Permissions;

import org.checkerframework.checker.nullness.qual.NonNull;

import java.time.Duration;
import java.util.UUID;

public final class RegionListener {

    public RegionListener() {
        GriefDefender.getEventManager()
            .getBus()
            .subscribe(BorderClaimEvent.class, new EventSubscriber<>() {

                @Override
                public void on(@NonNull BorderClaimEvent event) {

                    // Only handle entering a claim
                    final Claim enterClaim = event.getEnterClaim();
                    if (enterClaim == null) {
                        return;
                    }

                    final User user = event.getUser();
                    if (user == null) {
                        return;
                    }

                    final UUID userUUID = user.getUniqueId();
                    final ServerPlayer player = BfcPlugin.getServer().getPlayerList().getPlayer(userUUID);
                    if (player == null) {
                        return;
                    }
                    // Admin / bypass permission
                    if (Permissions.hasBypass(player)) {
                        return;
                    }

                    // Owner or trusted players bypass
                    if (enterClaim.isUserTrusted(userUUID, TrustTypes.ACCESSOR)) {
                        return;
                    }

                    final ClaimConfigData claimData = BfcPlugin.getClaimConfig().get();
                    final String claimId = enterClaim.getUniqueId().toString();

                    final boolean banned =
                            claimData.isAllBanned(claimId)
                            || (claimData.bannedPlayers(claimId) != null
                                && claimData.bannedPlayers(claimId)
                                    .contains(userUUID.toString()));

                    if (!banned) {
                        return;
                    }

                    // Cancel claim entry
                    event.cancelled(true);

                    // Suppress default GD messages
                    event.setEnterChatMessage(null);
                    event.setEnterActionBar(null);

                    // Custom title (per-event only)
                    event.setEnterTitle(
                        Title.title(
                            Component.text(Messages.TITLE_MESSAGE),
                            Component.text(Messages.SUBTITLE_MESSAGE),
                            Title.Times.times(
                                Duration.ofMillis(200),
                                Duration.ofSeconds(3),
                                Duration.ofMillis(200)
                            )
                        )
                    );
                }
            });
    }
}
