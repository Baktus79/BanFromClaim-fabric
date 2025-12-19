package no.vestlandetmc.bfc.config;

import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.ConfigurationOptions;
import org.spongepowered.configurate.objectmapping.ObjectMapper;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import no.vestlandetmc.bfc.BfcPlugin;

import java.nio.file.Files;
import java.nio.file.Path;

public class ClaimConfig {

    private static final ConfigurationOptions OPTIONS =
            ConfigurationOptions.defaults();

    private final YamlConfigurationLoader loader;
    private final ObjectMapper<ClaimConfigData> mapper;

    private CommentedConfigurationNode root;
    private ClaimConfigData data;

    public ClaimConfig(Path path) throws Exception {

        Files.createDirectories(path.getParent());
        if (Files.notExists(path)) {
            Files.createFile(path);
        }

        this.loader = YamlConfigurationLoader.builder()
                .path(path)
                .commentsEnabled(true)
                .nodeStyle(NodeStyle.BLOCK)
                .build();

        this.mapper = BfcPlugin.OBJECTMAPPER_FACTORY
                .get(ClaimConfigData.class);

        /* -------------------------------------------------
         * IMPORTANT:
         * Load defaults FIRST so object is non-empty
         * ------------------------------------------------- */
        this.data = this.mapper.load(
                CommentedConfigurationNode.root(OPTIONS).node()
        );

        reload();
        save();
    }

    /* -------------------------------------------------
     * Accessors
     * ------------------------------------------------- */

    public ClaimConfigData get() {
        return this.data;
    }

    /* -------------------------------------------------
     * Reload
     * ------------------------------------------------- */

    public void reload() throws Exception {
        this.root = loader.load();

        if (!this.root.virtual()) {
            this.data = mapper.load(this.root);
        }
    }

    /* -------------------------------------------------
     * Save (NO removeChild, NO clearing maps)
     * ------------------------------------------------- */

    public void save() {
        try {
            mapper.save(this.data, this.root);
            loader.save(this.root);
        } catch (Throwable t) {
            BfcPlugin.LOGGER.error(
                    "Failed to save BanFromClaim data.yml",
                    t
            );
        }
    }
}
