package me.xkyrell.ksmobmoney.profile.action;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public interface EntityRewardPickupAction {

    void accept(@NotNull Player player, double amount, double multiplier);

}
