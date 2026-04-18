package me.xkyrell.ksmobmoney.command.list;

import lombok.Getter;
import me.xkyrell.ksmobmoney.command.AbstractCommand;
import me.xkyrell.ksmobmoney.command.AbstractSubCommand;
import me.xkyrell.ksmobmoney.config.ConfigLoader;
import me.xkyrell.ksmobmoney.config.LanguageConfig;
import me.xkyrell.ksmobmoney.profile.action.dispatcher.EntityRewardsItemDispatcher;
import net.kyori.adventure.text.Component;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class MainCommand extends AbstractCommand {

    @Getter
    private final Set<AbstractSubCommand> subCommands = new HashSet<>();
    private final EntityRewardsItemDispatcher dispatcher;
    private final ConfigLoader configLoader;

    public MainCommand(EntityRewardsItemDispatcher dispatcher, ConfigLoader configLoader) {
        super("ksmobmoney", List.of("mobmoney", "mobearn"));

        this.dispatcher = dispatcher;
        this.configLoader = configLoader;

        LanguageConfig language = configLoader.getLanguageConfig();
        setUnknownSubCommand(sender -> {
            Component unknownSubCommand = getPrefixed(language.getSubcommandNotExist());
            sender.sendMessage(unknownSubCommand.replaceText(builder -> {
                builder.matchLiteral("{label}").replacement(getUsage());
            }));
        });

        setUnknownArgExecuting(sender -> {
            Component notEnoughArgs = getPrefixed(language.getNotEnoughArgs());
            sender.sendMessage(notEnoughArgs);
        });
        setupSubCommands();
    }

    private Component getPrefixed(Component component) {
        return component.replaceText(builder -> builder
                .matchLiteral("{prefix}")
                .replacement(configLoader.getLanguageConfig().getPrefix())
        );
    }

    private void setupSubCommands() {
        subCommands.add(new SpawnSubCommand(dispatcher, configLoader));
        subCommands.add(new ReloadSubCommand(configLoader));
    }
}
