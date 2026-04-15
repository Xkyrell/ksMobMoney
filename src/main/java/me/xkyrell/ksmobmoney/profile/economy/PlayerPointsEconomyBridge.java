package me.xkyrell.ksmobmoney.profile.economy;

import org.black_ixx.playerpoints.PlayerPoints;
import org.black_ixx.playerpoints.PlayerPointsAPI;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PlayerPointsEconomyBridge implements EconomyBridge {

    private static final Logger logger = LoggerFactory.getLogger(PlayerPointsEconomyBridge.class);

    private final Plugin plugin;
    private PlayerPointsAPI api;

    public PlayerPointsEconomyBridge(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void setup() {
        Server server = plugin.getServer();
        if (!server.getPluginManager().isPluginEnabled("PlayerPoints")) {
            logger.warn("PlayerPoints not found or not enabled. Economy bridge unavailable.");
            return;
        }

        Plugin ppPlugin = server.getPluginManager().getPlugin("PlayerPoints");
        if (!(ppPlugin instanceof PlayerPoints playerPoints)) {
            logger.warn("Economy singleton is null. PlayerPoints economy bridge unavailable.");
            return;
        }

        api = playerPoints.getAPI();
        logger.info("Economy bridge loaded: PlayerPoints");
    }

    @Override
    public void deposit(@NotNull Player player, double amount) {
        if (api == null) return;

        int points = (int) Math.floor(amount);
        api.give(player.getUniqueId(), points);
    }

    @Override
    public void withdraw(@NotNull Player player, double amount) {
        if (api == null) return;

        int points = (int) Math.floor(amount);
        api.take(player.getUniqueId(), points);
    }

    @Override
    public double getBalance(@NotNull Player player) {
        return (api != null) ? api.look(player.getUniqueId()) : 0.0;
    }
}
