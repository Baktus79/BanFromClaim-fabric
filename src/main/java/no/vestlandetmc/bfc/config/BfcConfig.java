package no.vestlandetmc.bfc.config;

import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.objectmapping.ObjectMapper;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import no.vestlandetmc.bfc.BfcPlugin;

import java.nio.file.Files;
import java.nio.file.Path;

public class BfcConfig {

    private final YamlConfigurationLoader loader;
    private final ObjectMapper<BfcConfigData> mapper;

    private CommentedConfigurationNode root;
    private BfcConfigData data;

    public BfcConfig(Path path) throws Exception {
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
                .get(BfcConfigData.class);

        reload();
        save(); // ensure defaults exist on disk
    }

    public BfcConfigData get() {
        return data;
    }

    /* -------------------------------------------------------
     * Load
     * ----------------------------------------------------- */
    public void reload() throws Exception {
        this.root = loader.load();

        // Only overwrite defaults if file has content
        if (!root.virtual()) {
            this.data = mapper.load(root);
        }
    }

    /* -------------------------------------------------------
     * Save
     * ----------------------------------------------------- */
    public void save() {
        try {
            mapper.save(this.data, this.root);
            loader.save(this.root);
        } catch (Throwable t) {
            BfcPlugin.LOGGER.error("Failed to save BanFromClaim global.yml", t);
        }
    }
}
