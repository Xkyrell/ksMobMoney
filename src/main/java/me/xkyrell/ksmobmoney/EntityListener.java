package me.xkyrell.ksmobmoney;

import me.xkyrell.ksmobmoney.config.ConfigLoader;
import me.xkyrell.ksmobmoney.config.GeneralConfig;
import me.xkyrell.ksmobmoney.profile.EntityProfile;
import me.xkyrell.ksmobmoney.profile.action.EntityRewardPickupAction;
import me.xkyrell.ksmobmoney.profile.action.dispatcher.EntityRewardsItemDispatcher;
import me.xkyrell.ksmobmoney.profile.action.responsible.PickupResponsible;
import me.xkyrell.ksmobmoney.profile.event.MobRewardPickupEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.event.player.PlayerAttemptPickupItemEvent;
import org.bukkit.plugin.Plugin;

public final class EntityListener implements Listener {

    private final EntityRewardsItemDispatcher dispatcher;
    private final ConfigLoader loader;
    private final Plugin plugin;

    public EntityListener(EntityRewardsItemDispatcher dispatcher, ConfigLoader loader, Plugin plugin) {
        this.dispatcher = dispatcher;
        this.loader = loader;
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDeath(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null) return;

        GeneralConfig general = loader.getGeneralConfig();
        EntityProfile profile = general.getProfiles().get(event.getEntityType());
        if (profile == null) return;

        var result = profile.award(killer, event.getEntity());
        if (result.isSuccess()) {
            dispatcher.register(event.getEntity(), result.getAmount());
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerPickup(PlayerAttemptPickupItemEvent event) {
        if (!(dispatcher instanceof PickupResponsible resp)) {
            return;
        }

        if (!event.getItem().isValid()) return;

        var response = resp.evaluatePickup(event.getItem());
        if (!response.success()) return;

        event.setCancelled(true);
        GeneralConfig general = loader.getGeneralConfig();
        EntityProfile profile = general.getProfiles().get(response.entityType());
        var pickupEvent = new MobRewardPickupEvent(event.getPlayer(), profile);
        plugin.getServer().getPluginManager().callEvent(pickupEvent);
        if (pickupEvent.isCancelled()) {
            return;
        }

        double multiplier = general.getBoosters().getPlayerMultiplayer(event.getPlayer());
        for (EntityRewardPickupAction action : profile.pickupActions()) {
            action.accept(event.getPlayer(), response.amount(), multiplier);
        }

        general.getReceiveReward().play(event.getPlayer());
        dispatcher.unregister(event.getItem().getUniqueId());
    }

    @EventHandler
    public void onInventoryPickup(InventoryPickupItemEvent event) {
        if (!(dispatcher instanceof PickupResponsible resp)) {
            return;
        }

        var response = resp.evaluatePickup(event.getItem());
        if (response.success()) {
            event.setCancelled(true);
        }
    }
}
