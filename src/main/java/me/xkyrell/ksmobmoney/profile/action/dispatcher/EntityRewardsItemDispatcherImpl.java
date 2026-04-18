package me.xkyrell.ksmobmoney.profile.action.dispatcher;

import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.ints.IntObjectMutablePair;
import me.xkyrell.ksmobmoney.config.ConfigLoader;
import me.xkyrell.ksmobmoney.config.GeneralConfig;
import me.xkyrell.ksmobmoney.profile.EntityProfile;
import me.xkyrell.ksmobmoney.profile.action.EntityRewardsItem;
import me.xkyrell.ksmobmoney.profile.action.responsible.PickupResponsible;
import me.xkyrell.ksmobmoney.util.Observable;
import me.xkyrell.temporal.TemporalUnit;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class EntityRewardsItemDispatcherImpl
        implements EntityRewardsItemDispatcher, PickupResponsible, Observable {

    private final Map<UUID, IntObjectMutablePair<EntityType>> rewardItems = new HashMap<>();
    private final NamespacedKey itemKey;
    private final ConfigLoader loader;
    private final Plugin plugin;

    public EntityRewardsItemDispatcherImpl(ConfigLoader loader, Plugin plugin) {
        this.itemKey = new NamespacedKey(plugin, "rewards_item");
        this.loader = loader;
        this.plugin = plugin;
    }

    @Override
    public void register(
            @NotNull EntityType type, @NotNull Location location, double amount
    ) {
        Preconditions.checkArgument(amount > 0, "amount must be positive");

        GeneralConfig general = loader.getGeneralConfig();
        EntityProfile profile = general.getProfiles().get(type);
        String identifier = profile.rewardItemIdentifier();
        EntityRewardsItem rewardsItem = general.getRewardsItems().get(identifier);
        Location finalLocation = location.clone().add(0, 0.25, 0);
        ItemStack itemStack = rewardsItem.compose();
        Item rewardEntity = location.getWorld().dropItem(finalLocation, itemStack, item -> {
            item.getPersistentDataContainer().set(itemKey, PersistentDataType.DOUBLE, amount);
            item.customName(getCustomName(rewardsItem.displayName(), amount));
            item.setCustomNameVisible(true);
            item.setUnlimitedLifetime(true);
            item.setCanPlayerPickup(true);
            item.setCanMobPickup(false);
            item.setPickupDelay(5);
        });

        int seconds = (int) rewardsItem.lifeTime().get(TemporalUnit.SECONDS);
        IntObjectMutablePair<EntityType> pair = IntObjectMutablePair.of(seconds, type);
        rewardItems.put(rewardEntity.getUniqueId(), pair);
    }

    private Component getCustomName(Component displayName, double amount) {
        return displayName.replaceText(TextReplacementConfig.builder()
                .matchLiteral("{amount}")
                .replacement(String.format("%.2f", amount))
                .build()
        );
    }

    @Override
    public void unregister(@NotNull UUID id) {
        EntityType type = getRewardItemEntity(id);
        if (type != null) removeRewardItemEntity(id);
    }

    private void removeRewardItemEntity(UUID id) {
        if (!(plugin.getServer().getEntity(id) instanceof Item item)) {
            return;
        }

        if (item.getPersistentDataContainer().has(itemKey)) {
            item.remove();
        }
    }

    @Override
    public void unregisterAll() {
        rewardItems.keySet().forEach(this::removeRewardItemEntity);
        rewardItems.clear();
    }

    @Override
    public @Nullable EntityType getRewardItemEntity(@NotNull UUID id) {
        IntObjectMutablePair<EntityType> pair = rewardItems.get(id);
        return (pair != null) ? pair.right() : null;
    }

    @Override
    public boolean onObserve() {
        var iterator = rewardItems.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            IntObjectMutablePair<EntityType> pair = entry.getValue();
            if (pair.leftInt() > 0) {
                pair.left(pair.leftInt() - 1);
            }
            else {
                removeRewardItemEntity(entry.getKey());
                iterator.remove();
            }
        }
        return true;
    }

    @Override
    public Response evaluatePickup(Item item) {
        EntityType type = getRewardItemEntity(item.getUniqueId());
        if (type == null) {
            return Response.empty();
        }

        Double amount = item.getPersistentDataContainer().get(itemKey, PersistentDataType.DOUBLE);
        if (amount == null) {
            return Response.empty();
        }

        return new Response(type, amount, true);
    }
}
