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

        this.data = this.mapper.load(
                CommentedConfigurationNode.root(OPTIONS).node()
        );

        reload();
        save();
    }

    public ClaimConfigData get() {
        return this.data;
    }

    public void reload() throws Exception {
        this.root = loader.load();

        if (!this.root.virtual()) {
            this.data = mapper.load(this.root);
        }
    }

    public void save() {
        try {
            mapper.save(this.data, this.root);
            loader.save(this.root);
        } catch (Throwable t) {
            BfcPlugin.LOGGER.error(
                    "[BanFromClaim] Failed to save BanFromClaim data.yml",
                    t
            );
        }
    }
}
