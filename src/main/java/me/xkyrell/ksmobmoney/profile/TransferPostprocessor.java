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
public final class TransferPostprocessor implements EntityProfileStrategy.Postprocessor {

    private EconomyBridge bridge;

    @Override
    public void accept(@NotNull LivingEntity entity, double amount) {
        if (!(entity instanceof Player victim)) {
            throw new IllegalArgumentException("entity must be a Player");
        }

        bridge.withdraw(victim, amount);
    }
}
