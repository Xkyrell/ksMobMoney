package me.xkyrell.ksmobmoney.command.list;

import me.xkyrell.ksmobmoney.MobMoneyPermissions;
import me.xkyrell.ksmobmoney.command.AbstractSubCommand;
import me.xkyrell.ksmobmoney.config.ConfigLoader;
import me.xkyrell.ksmobmoney.profile.EntityProfile;
import me.xkyrell.ksmobmoney.profile.action.dispatcher.EntityRewardsItemDispatcher;
import me.xkyrell.ksmobmoney.util.Components;
import me.xkyrell.ksmobmoney.util.Enums;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import java.util.List;
import java.util.Map;

final class SpawnSubCommand extends AbstractSubCommand {

    private final EntityRewardsItemDispatcher dispatcher;
    private final ConfigLoader configLoader;

    SpawnSubCommand(EntityRewardsItemDispatcher dispatcher, ConfigLoader configLoader) {
        super("spawn", 3);

        this.dispatcher = dispatcher;
        this.configLoader = configLoader;

        addAvailability(
                sender -> !(sender instanceof Player),
                getPrefixed(configLoader.getLanguageConfig().getOnlyPlayer())
        );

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
        Player player = (Player) sender;
        var entityType = Enums.parseSafe(EntityType.class, args[1]);
        if (entityType.isEmpty()) {
            player.sendMessage(getPrefixed(configLoader.getLanguageConfig().getUnknownEntityType()));
            return true;
        }

        double amount = parseAmount(args[2]);
        if (amount < 0) {
            player.sendMessage(getPrefixed(configLoader.getLanguageConfig().getInvalidNumber()));
            return true;
        }

        EntityType unwrappedEntityType = entityType.get();
        EntityProfile profile = configLoader.getGeneralConfig().getProfiles().get(unwrappedEntityType);
        if (profile == null) {
            player.sendMessage(getPrefixed(configLoader.getLanguageConfig().getUnknownEntityType()));
            return true;
        }

        Location playerLocation = player.getLocation();
        Vector direction = playerLocation.getDirection().clone().setY(0).normalize().multiply(2.5);
        Location location = playerLocation.clone().add(direction).add(0, 0.2, 0);
        dispatcher.register(unwrappedEntityType, location, amount);

        Map<String, String> placeholders = Map.of(
                "{entity-profile}", unwrappedEntityType.name().toLowerCase(),
                "{item-identifier}", profile.rewardItemIdentifier(),
                "{amount}", String.valueOf(amount)
        );
        Component prefixedSpawn = getPrefixed(configLoader.getLanguageConfig().getSpawnMoney());
        player.sendMessage(Components.replace(prefixedSpawn, placeholders));
        return false;
    }

    private double parseAmount(String input) {
        try {
            return Double.parseDouble(input);
        }
        catch (NumberFormatException ex) {
            return Double.MIN_VALUE;
        }
    }

    @Override
    public @NotNull List<String> tabComplete(
            @NotNull CommandSender sender, @NotNull String alias, @NotNull String[] args
    ) throws IllegalArgumentException {
        return TabCompleter.create()
                .from(1)
                .supply(getAvailableEntityTypes())
                .supply(List.of("2.78", "5.2", "15", "50", "100.5"))
                .toSuggestions(args);
    }

    private List<String> getAvailableEntityTypes() {
        return configLoader.getGeneralConfig().getProfiles().keySet().stream()
                .map(Enum::name)
                .toList();
    }

    @Override
    public @NotNull String getUsage() {
        return "spawn <entity-type> [<amount>]";
    }
}
