package me.xkyrell.ksmobmoney.profile.economy;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class EconomyBridgeRegistry {

    private final Map<String, Supplier<EconomyBridge>> bridgeFactories = new HashMap<>();
    private final Map<String, EconomyBridge> availableBridges = new HashMap<>();

    public void register(String name, Supplier<EconomyBridge> onBridgeFactory) {
        bridgeFactories.put(name, onBridgeFactory);
    }

    public void unregisterAll() {
        bridgeFactories.clear();
        availableBridges.clear();
    }

    @Nullable
    public EconomyBridge getBridge(@NotNull String name) {
        EconomyBridge existing = availableBridges.get(name);
        if (existing != null) {
            return existing;
        }

        Supplier<EconomyBridge> factory = bridgeFactories.get(name);
        if (factory == null) {
            return null;
        }

        EconomyBridge bridge = factory.get();
        bridge.setup();

        availableBridges.put(name, bridge);
        return bridge;
    }

    @Nullable
    public String getBridgeName(@NotNull EconomyBridge bridge) {
        for (Map.Entry<String, EconomyBridge> entry : availableBridges.entrySet()) {
            if (entry.getValue() == bridge) {
                return entry.getKey();
            }
        }
        return null;
    }
}
