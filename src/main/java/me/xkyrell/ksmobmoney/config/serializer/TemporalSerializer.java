package me.xkyrell.ksmobmoney.config.serializer;

import me.xkyrell.temporal.Temporal;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import java.lang.reflect.Type;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum TemporalSerializer implements TypeSerializer<Temporal> {

    INSTANCE;

    @Override
    public Temporal deserialize(
            @NotNull Type type, @NotNull ConfigurationNode node
    ) throws SerializationException {
        String value = node.getString();
        if (value == null || value.isEmpty()) {
            return Temporal.ZERO;
        }
        return Temporal.parse(value, TemporalStyles.DEFAULT_STYLE);
    }

    @Override
    public void serialize(
            @NotNull Type type, @Nullable Temporal temporal,
            @NotNull ConfigurationNode node
    ) throws SerializationException {
        if (temporal != null) {
            String format = temporal.formatAs(TemporalStyles.DEFAULT_STYLE);
            node.set(dumbNormalize(format));
        }
        else {
            node.raw(null);
        }
    }

    private String dumbNormalize(String value) {
        Matcher matcher = Pattern.compile("(\\d+)\\s*([A-Za-z]+)").matcher(value);
        StringBuilder builder = new StringBuilder();
        while (matcher.find()) {
            if (!builder.isEmpty()) builder.append(' ');
            builder.append(matcher.group(1)).append(matcher.group(2));
        }

        return builder.toString();
    }
}
