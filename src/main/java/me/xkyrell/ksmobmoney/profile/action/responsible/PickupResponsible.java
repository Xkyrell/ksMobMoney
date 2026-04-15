package me.xkyrell.ksmobmoney.profile.action.responsible;

import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.jetbrains.annotations.Nullable;

public interface PickupResponsible {

    Response evaluatePickup(Item item);

    record Response(@Nullable EntityType entityType, double amount, boolean success) {

        public static Response empty() {
            return new Response(null, 0.0, false);
        }
    }
}
