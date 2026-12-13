package spout.configuration;

import com.mojang.logging.LogUtils;
import io.papermc.paper.configuration.Configurations;
import io.papermc.paper.configuration.PaperConfigurations;
import java.io.IOException;
import java.nio.file.Path;
import io.papermc.paper.configuration.mapping.LoadMethodProcessor;
import io.papermc.paper.configuration.mapping.SideEffect;
import joptsimple.OptionSet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.Services;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.level.ServerLevel;
import org.geysermc.configurate.yaml.YamlConfigurationLoader;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.ConfigurationOptions;
import org.spongepowered.configurate.objectmapping.ObjectMapper;

/**
 * The configurations for Spout. The instance can be set up before bootstrap,
 * so that the global configuration can be loaded before bootstrap.
 *
 * <p>
 * Analogous to the Paper {@link PaperConfigurations.OriginalPaperConfigurations}.
 * </p>
 */
public final class SpoutConfigurations extends PaperConfigurations<SpoutGlobalConfiguration, SpoutWorldConfiguration> {

    private static SpoutConfigurations INSTANCE;

    /**
     * @param optionSet The {@link OptionSet}, which must be non-null if the {@link #INSTANCE} needs to be created.
     */
    public static SpoutConfigurations get(@Nullable OptionSet optionSet) {
        if (INSTANCE == null) {
            if (optionSet == null) {
                throw new IllegalStateException();
            }
            final Path configDirPath = Services.getConfigDirPath(optionSet);
            try {
                INSTANCE = setupSpout(configDirPath);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return INSTANCE;
    }

    private static final Logger LOGGER = LogUtils.getClassLogger();

    private static final String SPOUT_WORLD_CONFIG_FILE_NAME = "spout-world.yml";

    private static final String SPOUT_GLOBAL_HEADER = String.format("""
        This is the global configuration file for Spout.

        If you need help with the configuration or have any questions related to Spout,
        join us in our Discord, or check the GitHub Wiki pages.

        The world configuration options are inside
        their respective world folder. The files are named %s

        Wiki: https://github.com/ModernSpout/Spout/wiki
        Discord: https://discord.gg/EduvcVmKS7""", SPOUT_WORLD_CONFIG_FILE_NAME);

    @Override
    protected String getWorldDefaultsHeader() {
        return """
            This is the world defaults configuration file for Spout.

            If you need help with the configuration or have any questions related to Spout,
            join us in our Discord, or check the GitHub Wiki pages.

            Configuration options here apply to all worlds, unless you specify overrides inside
            the world-specific config file inside each world folder.

            Wiki: https://github.com/ModernSpout/Spout/wiki
            Discord: https://discord.gg/EduvcVmKS7""";
    }

    @Override
    protected String getWorldHeader(ContextMap map) {
        return String.format("""
                This is a world configuration file for Spout.
                This file may start empty but can be filled with settings to override ones in the %s/%s

                World: %s""",
            PaperConfigurations.CONFIG_DIR,
            this.defaultWorldConfigFileName,
            map.require(WORLD_KEY)
        );
    }

    @Override
    protected SpoutGlobalConfiguration getGlobalConfiguration() {
        return SpoutGlobalConfiguration.get();
    }

    private SpoutConfigurations(final Path globalFolder) {
        super(globalFolder, SpoutGlobalConfiguration.class, SpoutWorldConfiguration.class, "spout");
    }

    @Override
    protected int globalConfigVersion() {
        return SpoutGlobalConfiguration.CURRENT_VERSION;
    }

    @Override
    protected int worldConfigVersion() {
        return SpoutWorldConfiguration.CURRENT_VERSION;
    }

    @Override
    protected YamlConfigurationLoader.Builder createLoaderBuilder() {
        return super.createLoaderBuilder()
            .defaultOptions(SpoutConfigurations::defaultOptions);
    }

    private static ConfigurationOptions defaultOptions(ConfigurationOptions options) {
        return options
            .header(SPOUT_GLOBAL_HEADER);
    }

    @Override
    public SpoutGlobalConfiguration initializeGlobalConfiguration(final @Nullable DedicatedServer server) throws ConfigurateException {
        LOGGER.info("Initializing Spout global configuration...");
        SpoutGlobalConfiguration configuration = super.initializeGlobalConfiguration(server);
        SpoutGlobalConfiguration.set(configuration);
        return configuration;
    }

    @Override
    protected ContextMap.Builder createGlobalContextMap(final @Nullable DedicatedServer server) {
        if (server == null) return ContextMap.builder();
        return super.createGlobalContextMap(server);
    }

    @Override
    protected SpoutWorldConfiguration createWorldConfigInstance(ContextMap contextMap) {
        return WORLD_CONFIG_INSTANCES.computeIfAbsent(contextMap, map -> new SpoutWorldConfiguration(map.require(Configurations.WORLD_KEY)));
    }

    @Override
    protected YamlConfigurationLoader.Builder createGlobalLoaderBuilder(final ContextMap contextMap) {
        return this.createLoaderBuilder()
            .defaultOptions(SpoutConfigurations::defaultOptions);
    }

    @Override
    protected ObjectMapper.Factory.Builder addLoadProcessors(final ObjectMapper.Factory.Builder builder, final ContextMap contextMap) {
        if (contextMap.has(SERVER)) {
            builder.addPostProcessor(new LoadMethodProcessor<>(SideEffect.class, MinecraftServer.class, contextMap.require(SERVER)));
        }
        return builder;
    }

    @Override
    protected SpoutWorldConfiguration getConfigForLevel(final ServerLevel level) {
        return level.spoutConfig();
    }

    @Override
    protected void applyWorldConfigTransformations(final ContextMap contextMap, final ConfigurationNode node, final @Nullable ConfigurationNode defaultsNode) throws ConfigurateException {
        // Not needed now
        // When needed in future due to backwards-incompatible configuration changes,
        // use PaperConfigurations#applyWorldConfigTransformations as template
    }

    @Override
    protected void applyGlobalConfigTransformations(final ContextMap contextMap, final ConfigurationNode node) throws ConfigurateException {
        // Not needed now
        // When needed in future due to backwards-incompatible configuration changes,
        // use PaperConfigurations#applyGlobalConfigTransformations as template
    }

    @Override
    protected void applyDefaultsAwareWorldConfigTransformations(final ContextMap contextMap, final ConfigurationNode worldNode, final ConfigurationNode defaultsNode) throws ConfigurateException {
        // Not needed now
        // When needed in future due to backwards-incompatible configuration changes,
        // use PaperConfigurations#applyDefaultsAwareWorldConfigTransformations as template
    }

    public static SpoutConfigurations setupSpout(final Path configDir) throws Exception {
        try {
            PaperConfigurations.createDirectoriesSymlinkAware(configDir);
            return new SpoutConfigurations(configDir);
        } catch (final IOException ex) {
            throw new RuntimeException("Could not setup " + SpoutConfigurations.class.getSimpleName(), ex);
        }
    }

}
