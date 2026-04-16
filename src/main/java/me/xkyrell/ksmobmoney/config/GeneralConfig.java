package me.xkyrell.ksmobmoney.config;

import com.google.common.base.Preconditions;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import me.xkyrell.ksmobmoney.config.section.SoundSection;
import me.xkyrell.ksmobmoney.profile.EntityProfile;
import me.xkyrell.ksmobmoney.profile.PercentageEntityProfileStrategy;
import me.xkyrell.ksmobmoney.profile.RangedEntityProfileStrategy;
import me.xkyrell.ksmobmoney.profile.TransferPostprocessor;
import me.xkyrell.ksmobmoney.profile.action.*;
import me.xkyrell.ksmobmoney.profile.economy.EconomyBridge;
import me.xkyrell.ksmobmoney.profile.economy.EconomyBridgeRegistry;
import me.xkyrell.temporal.Temporal;
import me.xkyrell.temporal.TemporalUnit;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import java.util.Map;
import java.util.Set;

import static me.xkyrell.ksmobmoney.MobMoneyPermissions.LAZY_BOOSTER;

@Getter
@Setter
@ConfigSerializable
@NoArgsConstructor
public class GeneralConfig {

    private SoundSection receiveReward;
    private BoosterSection boosters;
    private Map<String, EntityRewardsItem> rewardsItems;
    private Map<EntityType, EntityProfile> profiles;

    public GeneralConfig(EconomyBridgeRegistry registry) {
        receiveReward = new SoundSection(Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 0.60f);
        boosters = new BoosterSection(1.0, Map.of(
                LAZY_BOOSTER.apply(1.5), 1.5,
                LAZY_BOOSTER.apply(2.0), 2.0
        ));


        rewardsItems = Map.of(
                "coins", new EntityRewardsItem(
                        Component.text("+{amount} монет", NamedTextColor.GOLD),
                        Material.SUNFLOWER, null, Temporal.of(1, TemporalUnit.MINUTES)
                ),
                "donatecoins", new EntityRewardsItem(
                        Component.text("+{amount} донат-монеты", NamedTextColor.AQUA),
                        Material.PLAYER_HEAD, "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6L" +
                        "y90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTA1ZjgzNGQ4NDk0NDA5Zjg5OTA0YzA5" +
                        "OGY3YjJkM2QwM2NhZGM0MmJkMjlmNjIxMDhlZDU4NjQzNmVjZTNhMCJ9fX0=",
                        Temporal.of(5, TemporalUnit.MINUTES)
                ),
                "global", new EntityRewardsItem(
                        MiniMessage.miniMessage().deserialize("<rainbow>Что-то интересное..</rainbow>"),
                        Material.PLAYER_HEAD, "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly9" +
                        "0ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMWZjMWM4ZThmYWRlMTg1MzdlZDkxYmZkMWJk" +
                        "OTIyYTU1ZTE3Y2RjM2U1MTUwNzgxYTc3NzY5NGY1ZjA5NzM2MyJ9fX0=",
                        Temporal.of(30, TemporalUnit.SECONDS)
                )
        );

        profiles = Map.of(
                EntityType.PLAYER, defaultPlayerProfile(registry),
                EntityType.ENDER_DRAGON, defaultDragonProfile(registry),
                EntityType.ZOMBIE, defaultZombieProfile(registry),
                EntityType.SKELETON, defaultSkeletonProfile(registry),
                EntityType.CREEPER, defaultCreeperProfile(registry)
        );
    }

    private EntityProfile defaultPlayerProfile(EconomyBridgeRegistry registry) {
        EconomyBridge vaultBridge = registry.getBridge("vault");
        var percentageStrategy = new PercentageEntityProfileStrategy(vaultBridge, 0.25);
        Set<EntityRewardPickupAction> pickupActions = Set.of(
                new EconomyRewardPickupAction(vaultBridge),
                new ActionBarRewardPickupAction(Component.text("+{amount} монет (x{multiplier})",
                        NamedTextColor.GOLD
                ))
        );
        var postprocessor = new TransferPostprocessor(vaultBridge);
        return new EntityProfile(percentageStrategy, "coins", pickupActions, postprocessor);
    }

    private EntityProfile defaultDragonProfile(EconomyBridgeRegistry registry) {
        EconomyBridge playerPointsBridge = registry.getBridge("playerpoints");
        var rangedStrategy = new RangedEntityProfileStrategy(50, 500);
        Set<EntityRewardPickupAction> pickupActions = Set.of(
                new EconomyRewardPickupAction(playerPointsBridge),
                new CommandRewardPickupAction("console", "fly {player}"),
                new ActionBarRewardPickupAction(Component.text("+{amount} донат-монет (x{multiplier}) + /fly",
                        NamedTextColor.LIGHT_PURPLE
                ))
        );
        return new EntityProfile(rangedStrategy, "global", pickupActions);
    }

    private EntityProfile defaultZombieProfile(EconomyBridgeRegistry registry) {
        EconomyBridge vaultBridge = registry.getBridge("vault");
        var rangedStrategy = new RangedEntityProfileStrategy(5, 25);
        Set<EntityRewardPickupAction> pickupActions = Set.of(
                new EconomyRewardPickupAction(vaultBridge),
                new ActionBarRewardPickupAction(Component.text("+{amount} монет (x{multiplier})",
                        NamedTextColor.GOLD
                ))
        );
        return new EntityProfile(rangedStrategy, "coins", pickupActions);
    }

    private EntityProfile defaultSkeletonProfile(EconomyBridgeRegistry registry) {
        EconomyBridge vaultBridge = registry.getBridge("vault");
        var rangedStrategy = new RangedEntityProfileStrategy(8, 32);
        Set<EntityRewardPickupAction> pickupActions = Set.of(
                new EconomyRewardPickupAction(vaultBridge),
                new ActionBarRewardPickupAction(Component.text("+{amount} монет (x{multiplier})",
                        NamedTextColor.GOLD
                ))
        );
        return new EntityProfile(rangedStrategy, "coins", pickupActions);
    }

    private EntityProfile defaultCreeperProfile(EconomyBridgeRegistry registry) {
        EconomyBridge vaultBridge = registry.getBridge("playerpoints");
        var rangedStrategy = new RangedEntityProfileStrategy(1, 10);
        Set<EntityRewardPickupAction> pickupActions = Set.of(
                new EconomyRewardPickupAction(vaultBridge),
                new ActionBarRewardPickupAction(Component.text("+{amount} донат-монет (x{multiplier})",
                        NamedTextColor.AQUA
                ))
        );
        return new EntityProfile(rangedStrategy, "donatecoins", pickupActions);
    }

    @ConfigSerializable
    public record BoosterSection(double defaultMultiplier, Map<String, Double> permissionMultipliers) {

        public double getPlayerMultiplayer(@NotNull Player player) {
            Preconditions.checkNotNull(player, "player cannot be null");
            return permissionMultipliers.entrySet().stream()
                    .filter(entry -> player.hasPermission(entry.getKey()))
                    .mapToDouble(Map.Entry::getValue)
                    .max()
                    .orElse(defaultMultiplier);
        }
    }
}
