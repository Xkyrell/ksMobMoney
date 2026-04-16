package me.xkyrell.ksmobmoney.config.serializer;

import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import java.lang.reflect.Type;

public enum SoundSerializer implements TypeSerializer<Sound> {

    INSTANCE;

    @Override
    public Sound deserialize(
            @NotNull Type type, @NotNull ConfigurationNode node
    ) throws SerializationException {
        String soundKey = node.getString();
        if (soundKey == null || soundKey.isEmpty()) {
            throw new IllegalArgumentException("Sound is null or empty");
        }

        NamespacedKey key = NamespacedKey.fromString(soundKey);
        if (key == null) {
            throw new IllegalArgumentException("Invalid sound format: " + soundKey);
        }

        Sound sound = Registry.SOUNDS.get(key);
        if (sound == null) {
            throw new IllegalArgumentException("Unknown sound name: " + soundKey);
        }

        return sound;
    }

    @Override
    public void serialize(
            @NotNull Type type, @Nullable Sound sound,
            @NotNull ConfigurationNode node
    ) throws SerializationException {
        if (sound == null) {
            node.set(null);
            return;
        }

        node.set(((Keyed) sound).key().asMinimalString());
    }
}
