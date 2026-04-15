package me.xkyrell.ksmobmoney.profile.economy;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class VaultEconomyBridge implements EconomyBridge {

    private static final Logger logger = LoggerFactory.getLogger(VaultEconomyBridge.class);

    private final Plugin plugin;
    private Economy economy;

    public VaultEconomyBridge(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void setup() {
        Server server = plugin.getServer();
        if (!server.getPluginManager().isPluginEnabled("Vault")) {
            logger.warn("Vault not found or not enabled. Economy bridge unavailable.");
            return;
        }

        var provider = plugin.getServer().getServicesManager().getRegistration(Economy.class);
        if (provider == null) {
            logger.warn("Economy provider is null. Vault economy bridge unavailable.");
            return;
        }

        economy = provider.getProvider();
        logger.info("Economy bridge loaded: {} (Vault)", economy.getName());
    }

    @Override
    public void deposit(@NotNull Player player, double amount) {
        if (economy == null) return;

        economy.depositPlayer(player, amount);
    }

    @Override
    public void withdraw(@NotNull Player player, double amount) {
        if (economy == null) return;

        economy.withdrawPlayer(player, amount);
    }

    @Override
    public double getBalance(@NotNull Player player) {
        return (economy != null) ? economy.getBalance(player) : 0.0;
    }
}
