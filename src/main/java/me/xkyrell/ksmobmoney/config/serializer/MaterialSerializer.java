package me.xkyrell.ksmobmoney.config.serializer;

import org.bukkit.Keyed;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import java.lang.reflect.Type;

public enum MaterialSerializer implements TypeSerializer<Material> {

    INSTANCE;

    @Override
    public Material deserialize(
            @NotNull Type type, @NotNull ConfigurationNode node
    ) throws SerializationException {
        String materialKey = node.getString();
        if (materialKey == null || materialKey.isEmpty()) {
            throw new IllegalArgumentException("Material is null or empty");
        }

        NamespacedKey key = NamespacedKey.fromString(materialKey);
        if (key == null) {
            throw new IllegalArgumentException("Invalid material format: " + materialKey);
        }

        Material material = Registry.MATERIAL.get(key);
        if (material == null) {
            throw new IllegalArgumentException("Unknown material name: " + materialKey);
        }

        return material;
    }

    @Override
    public void serialize(
            @NotNull Type type, @Nullable Material material,
            @NotNull ConfigurationNode node
    ) throws SerializationException {
        if (material == null) {
            node.set(null);
            return;
        }

        node.set(material.key().asMinimalString());
    }
}
