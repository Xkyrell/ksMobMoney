package me.xkyrell.ksmobmoney.profile.action;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import me.xkyrell.temporal.Temporal;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import java.util.UUID;

@ConfigSerializable
public record EntityRewardsItem(
        Component displayName,
        Material material,
        @Nullable String texture,
        Temporal lifeTime
) {

    public ItemStack compose() {
        ItemStack itemStack = ItemStack.of(material);
        itemStack.editMeta(meta -> {
            if (displayName != null) {
                meta.displayName(displayName);
            }

            if (texture != null && (meta instanceof SkullMeta skullMeta)) {
                PlayerProfile profile = Bukkit.createProfile(UUID.randomUUID());
                profile.setProperty(new ProfileProperty("textures", texture));
                skullMeta.setPlayerProfile(profile);
            }
        });
        return itemStack;
    }
}
