package no.vestlandetmc.bfc;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.fabricmc.loader.api.metadata.Person;
import net.minecraft.server.MinecraftServer;
import no.vestlandetmc.bfc.commands.BfcAllCommand;
import no.vestlandetmc.bfc.commands.BfcCommand;
import no.vestlandetmc.bfc.commands.BfcListCommand;
import no.vestlandetmc.bfc.commands.KfcCommand;
import no.vestlandetmc.bfc.commands.SafeSpotCommand;
import no.vestlandetmc.bfc.commands.UnbfcCommand;
import no.vestlandetmc.bfc.config.BfcConfig;
import no.vestlandetmc.bfc.config.ClaimConfig;
import no.vestlandetmc.bfc.config.Messages;
import no.vestlandetmc.bfc.config.MessagesConfig;
import no.vestlandetmc.bfc.handler.LuckPermsHandler;
import no.vestlandetmc.bfc.handler.PermissionHandler;
import no.vestlandetmc.bfc.handler.VanillaPermsHandler;
import no.vestlandetmc.bfc.hooks.HookManager;
import no.vestlandetmc.bfc.listener.CombatMode;
import no.vestlandetmc.bfc.listener.RegionListener;

import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.configurate.objectmapping.ObjectMapper;
import org.spongepowered.configurate.objectmapping.meta.NodeResolver;
import org.spongepowered.configurate.util.NamingSchemes;

public final class BfcPlugin implements ModInitializer {

    public static final String MOD_ID = "banfromclaim";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final Path CONFIG_PATH =
            FabricLoader.getInstance().getConfigDir().resolve("banfromclaim");

    public static final ObjectMapper.Factory OBJECTMAPPER_FACTORY =
            ObjectMapper.factoryBuilder()
                    .defaultNamingScheme(NamingSchemes.PASSTHROUGH)
                    .addNodeResolver(NodeResolver.onlyWithSetting())
                    .build();

    private static HookManager hookManager;

    private static BfcConfig globalConfig;
    private static MessagesConfig messagesConfig;
    private static ClaimConfig claimConfig;

    private static MinecraftServer minecraftServer;
    private static PermissionHandler permissionHandler;

    @Override
    public void onInitialize() {
        logStartupBanner();

        // Register commands (native Brigadier)
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> {
                    BfcAllCommand.register(dispatcher);
                    BfcCommand.register(dispatcher);
                    UnbfcCommand.register(dispatcher);
                    BfcListCommand.register(dispatcher);
                    KfcCommand.register(dispatcher);
                    SafeSpotCommand.register(dispatcher);
                }
            );

        ServerLifecycleEvents.SERVER_STARTING.register((server) -> {
            minecraftServer = server;
        });
        // Defer config + hooks until server is ready
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {

            // Initialize permission handler
            if (FabricLoader.getInstance().isModLoaded("luckperms")) {
                LOGGER.info("[BanFromClaim] LuckPerms detected, enabling LP handler");
                permissionHandler = new LuckPermsHandler();
            } else {
                LOGGER.info("[BanFromClaim] LuckPerms not detected, using vanilla permissions");
                permissionHandler = new VanillaPermsHandler();
            }

            hookManager = new HookManager();
            new RegionListener();
            new CombatMode();

            // -------- global.yml --------
            try {
                if (globalConfig == null) {
                    globalConfig = new BfcConfig(CONFIG_PATH.resolve("global.yml"));
                } else {
                    globalConfig.reload();
                }
            } catch (Exception e) {
                throw new RuntimeException("Failed to load global.yml", e);
            }

            // -------- messages.yml --------
            try {
                if (messagesConfig == null) {
                    messagesConfig = new MessagesConfig(CONFIG_PATH.resolve("messages.yml"));
                } else {
                    messagesConfig.reload();
                }
                // IMPORTANT: initialize using DATA, not wrapper
                Messages.initialize(messagesConfig.get());
            } catch (Exception e) {
                throw new RuntimeException("Failed to load messages.yml", e);
            }

            // -------- data.yml --------
            try {
                if (claimConfig == null) {
                    claimConfig = new ClaimConfig(CONFIG_PATH.resolve("data.yml"));
                } else {
                    claimConfig.reload();
                }
            } catch (Exception e) {
                throw new RuntimeException("Failed to load data.yml", e);
            }
        });
    }

    public static void logStartupBanner() {

        final ModMetadata meta =
                FabricLoader.getInstance()
                        .getModContainer(BfcPlugin.MOD_ID)
                        .map(container -> container.getMetadata())
                        .orElse(null);

        final String name =
                meta != null ? meta.getName() : "BanFromClaim";

        final String version =
                meta != null ? meta.getVersion().getFriendlyString() : "unknown";

        final String authors =
                meta != null && !meta.getAuthors().isEmpty()
                        ? meta.getAuthors()
                              .stream()
                              .map(Person::getName)
                              .reduce((a, b) -> a + ", " + b)
                              .orElse("unknown")
                        : "unknown";

        LOGGER.info("§2 ___ ___ ___");
        LOGGER.info("§2| _ ) __/ __|        §8{} v{}", name, version);
        LOGGER.info("§2| _ \\ _| (__         §8Author: {}", authors);
        LOGGER.info("§2|___/_| \\___|");
        LOGGER.info("");
    }

    public static HookManager getHookManager() {
        return hookManager;
    }

    public static ClaimConfig getClaimConfig() {
        return claimConfig;
    }

    public static BfcConfig getGlobalConfig() {
        return globalConfig;
    }

    public static PermissionHandler getPermissionHandler() {
        return permissionHandler;
    }

    public static MinecraftServer getServer() {
        return minecraftServer;
    }

    public static ModContainer getModContainer() {
        return FabricLoader.getInstance()
            .getModContainer(MOD_ID)
            .orElseThrow(() ->
                new IllegalStateException("BanFromClaim ModContainer not found")
            );
    }
}
