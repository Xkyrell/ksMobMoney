package me.xkyrell.ksmobmoney.config;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@Getter
@ConfigSerializable
public class LanguageConfig {

    private Component prefix;
    private Component onlyPlayer;
    private Component playerNotFound;
    private Component unknownEntityType;
    private Component spawnMoney;
    private Component noPermission;
    private Component invalidNumber;
    private Component subcommandNotExist;
    private Component notEnoughArgs;
    private Component reload;

    public LanguageConfig() {
        prefix = defaultPrefix();
        onlyPlayer = defaultOnlyPlayer();
        playerNotFound = defaultPlayerNotFound();
        unknownEntityType = defaultUnknownEntityType();
        spawnMoney = defaultSpawnMoney();
        noPermission = defaultNoPermission();
        invalidNumber = defaultInvalidNumber();
        subcommandNotExist = defaultSubcommandNotExist();
        notEnoughArgs = defaultNotEnoughArgs();
        reload = defaultReload();
    }

    private Component defaultPrefix() {
        return Component.text("ksMobMoney >", TextColor.fromHexString("#A7F432"), TextDecoration.BOLD);
    }

    private Component defaultOnlyPlayer() {
        return Component.text("{prefix} ").append(
                Component.text("Эта команда доступна только для игроков.", NamedTextColor.RED)
        );
    }

    private Component defaultPlayerNotFound() {
        return Component.text("{prefix} ").append(
                Component.text("Данный игрок не в сети.", NamedTextColor.RED)
        );
    }

    private Component defaultUnknownEntityType() {
        return Component.text("{prefix} ").append(
                Component.text("Не найдена конфигурация для указаной вами сущности.", NamedTextColor.RED)
        );
    }

    private Component defaultSpawnMoney() {
        return Component.text("{prefix} ")
                .append(Component.text("Вы заспавнили лежащую монету"))
                .appendSpace()
                .append(Component.text("(эквивалент: {amount} [{item-identifier}], профиль: {entity-profile})."))
                .color(NamedTextColor.GREEN);
    }

    private Component defaultNoPermission() {
        return Component.text("{prefix} ").append(
                Component.text("У вас недостаточно прав.", NamedTextColor.RED)
        );
    }

    private Component defaultInvalidNumber() {
        return Component.text("{prefix} ").append(
                Component.text("Введенное вами значение не допустимо.", NamedTextColor.RED)
        );
    }

    private Component defaultSubcommandNotExist() {
        return Component.text("{prefix} ").append(
                Component.text("Неизвестная подкоманда. Используйте {label} для помощи.", NamedTextColor.RED)
        );
    }

    private Component defaultNotEnoughArgs() {
        return Component.text("{prefix} ").append(
                Component.text("Недостаточно аргументов.", NamedTextColor.RED)
        );
    }

    private Component defaultReload() {
        return Component.text("{prefix} ").append(
                Component.text("Плагин перезагружен!", NamedTextColor.YELLOW)
        );
    }
}
