package me.xkyrell.ksmobmoney.config;

import lombok.SneakyThrows;
import me.xkyrell.ksmobmoney.config.polymorphic.EntityProfilePostprocessorType;
import me.xkyrell.ksmobmoney.config.polymorphic.EntityProfileStrategyType;
import me.xkyrell.ksmobmoney.config.polymorphic.EntityRewardPickupActionType;
import me.xkyrell.ksmobmoney.config.serializer.*;
import me.xkyrell.ksmobmoney.profile.EntityProfileStrategy;
import me.xkyrell.ksmobmoney.profile.action.EntityRewardPickupAction;
import me.xkyrell.ksmobmoney.profile.economy.EconomyBridge;
import me.xkyrell.ksmobmoney.profile.economy.EconomyBridgeRegistry;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.plugin.Plugin;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigLoader extends AbstractConfigLoader {

    private final EconomyBridgeRegistry registry;
    private final Plugin plugin;
    private GeneralConfig general;
    private LanguageConfig language;
    private YamlConfigurationLoader generalLoader;
    private YamlConfigurationLoader languageLoader;

    public ConfigLoader(EconomyBridgeRegistry registry, Plugin plugin) {
        this.registry = registry;
        this.plugin = plugin;
    }

    @SneakyThrows
    @Override
    public void load() {
        Path root = plugin.getDataFolder().toPath();
        Path dir = Files.createDirectories(root);

        generalLoader = createYamlLoader(dir.resolve("config.yml"));
        languageLoader = createYamlLoader(dir.resolve("language.yml"));
        reload();
    }

    @Override
    protected TypeSerializerCollection getSerializers() {
        return TypeSerializerCollection.builder()
                .register(EntityProfileStrategy.Postprocessor.class,
                        new PolymorphicSerializer<>(EntityProfilePostprocessorType.class)
                )
                .register(EntityProfileStrategy.class,
                        new PolymorphicSerializer<>(EntityProfileStrategyType.class)
                )
                .register(EntityRewardPickupAction.class,
                        new PolymorphicSerializer<>(EntityRewardPickupActionType.class)
                )
                .register(EconomyBridge.class, new BridgeSerializer(registry))
                .register(Material.class, MaterialSerializer.INSTANCE)
                .register(Sound.class, SoundSerializer.INSTANCE)
                .registerAll(super.getSerializers())
                .build();
    }

    @Override
    public void reload() {
        general = loadOrCreate(generalLoader, GeneralConfig.class, () -> new GeneralConfig(registry));
        language = loadOrCreate(languageLoader, LanguageConfig.class, LanguageConfig::new);
        save();
    }

    @Override
    public void save() {
        save(generalLoader, GeneralConfig.class, general);
        save(languageLoader, LanguageConfig.class, language);
    }

    public GeneralConfig getGeneralConfig() {
        return general;
    }

    public LanguageConfig getLanguageConfig() {
        return language;
    }
}
