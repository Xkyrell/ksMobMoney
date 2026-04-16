package me.xkyrell.ksmobmoney.config.serializer;

import me.xkyrell.ksmobmoney.util.Colors;
import net.kyori.adventure.text.Component;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import java.lang.reflect.Type;

public enum ComponentSerializer implements TypeSerializer<Component> {

    INSTANCE;

    @Override
    public Component deserialize(
            @NotNull Type type, @NotNull ConfigurationNode node
    ) throws SerializationException {
        String value = node.getString();
        if (value == null || value.isEmpty()) {
            return Component.empty();
        }
        return Colors.fromLegacy(value);
    }

    @Override
    public void serialize(
            @NotNull Type type, @Nullable Component component,
            @NotNull ConfigurationNode node
    ) throws SerializationException {
        if (component != null) {
            node.set(Colors.toLegacy(component));
        }
        else {
            node.raw(null);
        }
    }
}
