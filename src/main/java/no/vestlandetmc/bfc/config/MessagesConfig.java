package no.vestlandetmc.bfc.config;

import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.objectmapping.ObjectMapper;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import no.vestlandetmc.bfc.BfcPlugin;

import java.nio.file.Files;
import java.nio.file.Path;

public class MessagesConfig {

    private final YamlConfigurationLoader loader;
    private final ObjectMapper<MessagesConfigData> mapper;

    private CommentedConfigurationNode root;
    private MessagesConfigData data;

    public MessagesConfig(Path path) throws Exception {
        Files.createDirectories(path.getParent());

        if (Files.notExists(path)) {
            Files.createFile(path);
        }

        this.loader = YamlConfigurationLoader.builder()
                .path(path)
                .commentsEnabled(true)
                .build();

        this.mapper = BfcPlugin.OBJECTMAPPER_FACTORY
                .get(MessagesConfigData.class);

        reload();
        save(); // ensure defaults are written
    }

    public MessagesConfigData get() {
        return data;
    }

    /* -------------------------------------------------------
     * Load
     * ----------------------------------------------------- */
    public void reload() throws Exception {
        this.root = loader.load();

        // Only overwrite defaults if file exists / has content
        if (!root.virtual()) {
            this.data = mapper.load(root);
        }
    }

    public void save() {
        try {
            mapper.save(this.data, this.root);
            loader.save(this.root);
        } catch (Throwable t) {
            BfcPlugin.LOGGER.error("Failed to save BanFromClaim messages.yml", t);
        }
    }

}
