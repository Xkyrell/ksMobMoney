package me.xkyrell.ksmobmoney.config.serializer;

import com.google.common.base.Preconditions;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import java.lang.reflect.Type;
import java.util.Arrays;

public class PolymorphicSerializer<T, E extends Enum<E> & PolymorphicType<T>> implements TypeSerializer<T> {

    private final String discriminator;
    private final Class<E> clazz;

    public PolymorphicSerializer(@NotNull String discriminator, Class<E> clazz) {
        this.discriminator = Preconditions.checkNotNull(discriminator, "discriminator cannot be null");
        this.clazz = clazz;
    }

    public PolymorphicSerializer(Class<E> clazz) {
        this("strategy", clazz);
    }

    @Override
    public T deserialize(@NotNull Type type, ConfigurationNode node) throws SerializationException {
        ConfigurationNode typeNode = node.node(discriminator);

        if (typeNode.virtual()) {
            throw new IllegalStateException(("Missing required '%s' discriminator " +
                    "field for %s. Valid types: %s")
                    .formatted(discriminator, clazz.getSimpleName(), getValidTypes())
            );
        }

        String typeValue = typeNode.getString();
        if (typeValue == null || typeValue.isEmpty()) {
            throw new IllegalStateException(("%s '%s' field cannot be null or empty")
                    .formatted(clazz.getSimpleName(), discriminator)
            );
        }

        try {
            E polymorphicType = findByDiscriminator(typeValue);
            return node.get(polymorphicType.getType());
        }
        catch (Exception ex) {
            throw new IllegalStateException(("Failed to deserialize %s of type: %s")
                    .formatted(clazz.getSimpleName(), typeValue), ex
            );
        }
    }

    @Override
    public void serialize(
            @NotNull Type type, @Nullable T obj,
            @NotNull ConfigurationNode node
    ) throws SerializationException {
        if (obj == null) {
            node.raw(null);
            return;
        }

        try {
            E polymorphicType = findByClass(obj.getClass());
            node.set(polymorphicType.getType(), obj);
            node.node(discriminator).set(polymorphicType.getDiscriminator());
        }
        catch (Exception ex) {
            throw new IllegalStateException(("Failed to serialize %s: %s")
                    .formatted(clazz.getSimpleName(), obj.getClass()), ex
            );
        }
    }

    private E findByDiscriminator(String discriminator) {
        return Arrays.stream(clazz.getEnumConstants())
                .filter(e -> e.getDiscriminator().equalsIgnoreCase(discriminator))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(("Unknown %s type: '%s'. Valid types: %s")
                        .formatted(clazz.getSimpleName(), discriminator, getValidTypes())
                ));
    }

    private E findByClass(Class<?> clazz) {
        return Arrays.stream(this.clazz.getEnumConstants())
                .filter(e -> e.getType().equals(clazz))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(("Unregistered %s class: %s. Register " +
                        "it in %s enum first.")
                        .formatted(this.clazz.getSimpleName(), clazz.getName(), this.clazz.getSimpleName())
                ));
    }

    private String getValidTypes() {
        return String.join(", ",
                Arrays.stream(clazz.getEnumConstants())
                        .map(PolymorphicType::getDiscriminator)
                        .toArray(String[]::new)
        );
    }
}
