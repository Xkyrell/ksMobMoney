package me.xkyrell.ksmobmoney.profile.action.dispatcher;

import com.google.common.base.Preconditions;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.UUID;

public interface EntityRewardsItemDispatcher {

   void register(
           @NotNull EntityType type, @NotNull Location location, double amount
   );

   void unregister(@NotNull UUID id);

   void unregisterAll();

   @Nullable
   EntityType getRewardItemEntity(@NotNull UUID id);

   default void register(@NotNull Entity entity, double amount) {
      Preconditions.checkNotNull(entity, "entity cannot be null");
      register(entity.getType(), entity.getLocation(), amount);
   }
}
