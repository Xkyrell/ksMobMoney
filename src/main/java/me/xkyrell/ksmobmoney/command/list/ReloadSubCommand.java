package me.xkyrell.ksmobmoney.command.list;

import me.xkyrell.ksmobmoney.MobMoneyPermissions;
import me.xkyrell.ksmobmoney.command.AbstractSubCommand;
import me.xkyrell.ksmobmoney.config.ConfigLoader;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

final class ReloadSubCommand extends AbstractSubCommand {

    private final ConfigLoader configLoader;

    ReloadSubCommand(ConfigLoader configLoader) {
        super("reload", 1);

        this.configLoader = configLoader;

        addAvailability(
                sender -> !sender.hasPermission(MobMoneyPermissions.ADMIN),
                getPrefixed(configLoader.getLanguageConfig().getNoPermission())
        );
    }

    private Component getPrefixed(Component component) {
        return component.replaceText(builder -> builder
                .matchLiteral("{prefix}")
                .replacement(configLoader.getLanguageConfig().getPrefix())
        );
    }

    @Override
    public boolean execute(@NotNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        configLoader.reload();

        sender.sendMessage(getPrefixed(configLoader.getLanguageConfig().getReload()));
        return false;
    }
}
