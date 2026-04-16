package me.xkyrell.ksmobmoney.config.serializer;

import me.xkyrell.ksmobmoney.profile.economy.EconomyBridge;
import me.xkyrell.ksmobmoney.profile.economy.EconomyBridgeRegistry;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import java.lang.reflect.Type;

public final class BridgeSerializer implements TypeSerializer<EconomyBridge> {

    private final EconomyBridgeRegistry registry;

    public BridgeSerializer(EconomyBridgeRegistry registry) {
        this.registry = registry;
    }

    @Override
    public EconomyBridge deserialize(
            @NotNull Type type, @NotNull ConfigurationNode node
    ) throws SerializationException {
        String value = node.getString();
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException("bridge is null or empty");
        }

        EconomyBridge bridge = registry.getBridge(value);
        if (bridge == null) {
            throw new IllegalArgumentException("Unknown bridge name: " + value);
        }
        return bridge;
    }

    @Override
    public void serialize(
            @NotNull Type type, @Nullable EconomyBridge bridge, @NotNull ConfigurationNode node
    ) throws SerializationException {
        if (bridge != null) {
            node.set(registry.getBridgeName(bridge));
        }
        else {
            node.raw(null);
        }
    }
}
