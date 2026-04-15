package me.xkyrell.ksmobmoney.profile.action;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.xkyrell.ksmobmoney.profile.economy.EconomyBridge;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@ConfigSerializable
public final class EconomyRewardPickupAction implements EntityRewardPickupAction {

    private EconomyBridge bridge;

    @Override
    public void accept(@NotNull Player player, double amount, double multiplier) {
        double result = Math.round((amount * multiplier) * 100.0) / 100.0;
        bridge.deposit(player, result);
    }
}
