package me.xkyrell.ksmobmoney.profile.economy;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public interface EconomyBridge {

    void setup();

    void deposit(@NotNull Player player, double amount);

    void withdraw(@NotNull Player player, double amount);

    double getBalance(@NotNull Player player);

}
