package me.xkyrell.ksmobmoney.config;

import me.xkyrell.ksmobmoney.config.serializer.ComponentSerializer;
import me.xkyrell.ksmobmoney.config.serializer.TemporalSerializer;
import me.xkyrell.temporal.Temporal;
import net.kyori.adventure.text.Component;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.ConfigurationOptions;
import org.spongepowered.configurate.objectmapping.ObjectMapper;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.function.Supplier;

public abstract class AbstractConfigLoader {

    protected <T> T loadOrCreate(
            YamlConfigurationLoader loader,
            Class<T> type, Supplier<T> onFallback
    ) {
        try {
            ConfigurationNode root = loader.load();
            T value = null;
            if (root.empty()) {
                value = onFallback.get();
            }
            else {
                value = root.get(type);
            }

            return value;
        }
        catch (IOException ex) {
            throw new IllegalStateException("Failed to load " + type.getSimpleName(), ex);
        }
    }

    protected <T> void save(
            YamlConfigurationLoader loader,
            Class<T> type, T value
    ) {
        try {
            ConfigurationNode root = loader.createNode();
            root.set(type, value);
            loader.save(root);
        }
        catch (IOException ex) {
            throw new IllegalStateException("Failed to save " + type.getSimpleName(), ex);
        }
    }

    protected YamlConfigurationLoader createYamlLoader(Path path) {
        return YamlConfigurationLoader.builder()
                .defaultOptions(this::defaults)
                .nodeStyle(NodeStyle.BLOCK)
                .path(path)
                .indent(2)
                .build();
    }

    private ConfigurationOptions defaults(ConfigurationOptions options) {
        return options.serializers(TypeSerializerCollection.builder()
                .registerAnnotatedObjects(ObjectMapper.factoryBuilder().build())
                .register(Component.class, ComponentSerializer.INSTANCE)
                .register(Temporal.class, TemporalSerializer.INSTANCE)
                .registerAll(getSerializers())
                .build()
        );
    }

    protected TypeSerializerCollection getSerializers() {
        return TypeSerializerCollection.defaults();
    }

    public abstract void load();

    public abstract void reload();

    public abstract void save();

}
