package me.xkyrell.ksmobmoney.config.section;

import com.google.common.base.Preconditions;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@ConfigSerializable
public record SoundSection(Sound sound, float volume, float pitch) {

    public void play(@NotNull Player player) {
        Preconditions.checkNotNull(player, "player cannot be null");
        player.playSound(player.getLocation(), sound, volume, pitch);
    }

    public void playIfPossible(@NotNull CommandSender sender) {
        if (sender instanceof Player player) {
            play(player);
        }
    }
}
