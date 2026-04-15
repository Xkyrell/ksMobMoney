package me.xkyrell.ksmobmoney.profile.action;

import com.google.common.base.Preconditions;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@ConfigSerializable
public final class CommandRewardPickupAction implements EntityRewardPickupAction {

    private String executor;
    private String command;

    @Override
    public void accept(@NotNull Player player, double amount, double multiplier) {
        Preconditions.checkNotNull(command, "command cannot be null");
        String finalCommand = command
                .replace("{player}", player.getName())
                .replace("{amount}", String.format("%.2f", amount * multiplier));

        switch (executor) {
            case "player" -> player.performCommand(finalCommand);
            case "console" -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), finalCommand);
            default -> {
                throw new RuntimeException("Unknown command executor");
            }
        }
    }
}
