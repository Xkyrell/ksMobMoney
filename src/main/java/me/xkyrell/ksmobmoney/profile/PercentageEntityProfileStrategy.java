package me.xkyrell.ksmobmoney.profile;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.xkyrell.ksmobmoney.profile.economy.EconomyBridge;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@ConfigSerializable
public final class PercentageEntityProfileStrategy implements EntityProfileStrategy {

    private EconomyBridge bridge;
    private double percent;

    @Override
    public double calculate(@NotNull LivingEntity entity) {
        if (!(entity instanceof Player victim)) {
            throw new IllegalArgumentException("entity must be a player to use percentage strategy");
        }

        double reward = bridge.getBalance(victim) * percent;
        return Math.round(reward * 100.0) / 100.0;
    }
}
