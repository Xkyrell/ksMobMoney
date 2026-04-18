package me.xkyrell.ksmobmoney;

import me.xkyrell.ksmobmoney.command.list.MainCommand;
import me.xkyrell.ksmobmoney.config.ConfigLoader;
import me.xkyrell.ksmobmoney.profile.action.dispatcher.EntityRewardsItemDispatcher;
import me.xkyrell.ksmobmoney.profile.action.dispatcher.EntityRewardsItemDispatcherImpl;
import me.xkyrell.ksmobmoney.profile.economy.EconomyBridgeRegistry;
import me.xkyrell.ksmobmoney.profile.economy.PlayerPointsEconomyBridge;
import me.xkyrell.ksmobmoney.profile.economy.VaultEconomyBridge;
import me.xkyrell.ksmobmoney.util.Observable;
import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;

public final class MobMoneyPlugin extends JavaPlugin {

    private EconomyBridgeRegistry bridgeRegistry;
    private ConfigLoader configLoader;
    private EntityRewardsItemDispatcher dispatcher;
    private MainCommand command;

    @Override
    public void onEnable() {
        bridgeRegistry = new EconomyBridgeRegistry();
        bridgeRegistry.register("playerpoints",
                () -> new PlayerPointsEconomyBridge(this)
        );
        bridgeRegistry.register("vault",
                () -> new VaultEconomyBridge(this)
        );

        configLoader = new ConfigLoader(bridgeRegistry, this);
        configLoader.load();

        dispatcher = new EntityRewardsItemDispatcherImpl(configLoader, this);
        getServer().getScheduler().runTaskTimer(this,
                () -> ((Observable) dispatcher).onObserve(),
                20L, 20L
        );

        command = new MainCommand(dispatcher, configLoader);
        getServer().getCommandMap().register(getName(), command);

        var listener = new EntityListener(dispatcher, configLoader, this);
        getServer().getPluginManager().registerEvents(listener, this);
    }

    @Override
    public void onDisable() {
        HandlerList.unregisterAll(this);
        Bukkit.getScheduler().cancelTasks(this);
        if (command != null) {
            command.unregister(this);
        }

        dispatcher.unregisterAll();
    }
}