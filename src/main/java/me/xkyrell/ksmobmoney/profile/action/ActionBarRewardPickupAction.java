package me.xkyrell.ksmobmoney.profile.action;

import com.google.common.base.Preconditions;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.xkyrell.ksmobmoney.util.Components;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import java.util.Map;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@ConfigSerializable
public final class ActionBarRewardPickupAction implements EntityRewardPickupAction {

    private Component content;

    @Override
    public void accept(@NotNull Player player, double amount, double multiplier) {
        Preconditions.checkNotNull(player, "player cannot be null");
        if (content == null) return;

        Map<String, String> placeholders = Map.of(
                "{amount}", String.format("%.2f", amount * multiplier),
                "{multiplier}", String.valueOf(multiplier)
        );
        player.sendActionBar(Components.replace(content, placeholders));
    }
}
