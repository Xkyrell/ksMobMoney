package me.xkyrell.ksmobmoney.profile;

import com.google.common.base.Preconditions;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import me.xkyrell.ksmobmoney.profile.event.MobRewardDropEvent;
import me.xkyrell.ksmobmoney.profile.action.EntityRewardPickupAction;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import java.util.Set;

@ConfigSerializable
public record EntityProfile(
        @Setting("calculator") EntityProfileStrategy strategy,
        String rewardItemIdentifier,
        Set<EntityRewardPickupAction> pickupActions,
        EntityProfileStrategy.Postprocessor postprocessor
) {

    public EntityProfile(
            EntityProfileStrategy strategy,
            String rewardItemIdentifier,
            Set<EntityRewardPickupAction> rewards
    ) {
        this(strategy, rewardItemIdentifier, rewards, null);
    }

    public Result award(
            @NotNull Player player,
            @NotNull LivingEntity entity
    ) {
        Preconditions.checkNotNull(player, "player cannot be null");
        Preconditions.checkNotNull(entity, "entity cannot be null");

        double amount = strategy.calculate(entity);
        if (amount <= 0) {
            return Result.failure();
        }

        var event = new MobRewardDropEvent(player, entity,
                this, Result.success(amount)
        );
        player.getServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return Result.failure();
        }

        double finalAmount = event.getResult().getAmount();
        if (postprocessor != null) {
            postprocessor.accept(entity, finalAmount);
        }

        return event.getResult();
    }

    @Getter
    @EqualsAndHashCode
    @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Result {

        private final double amount;
        private final boolean success;

        private static Result success(double amount) {
            if (amount < 0) {
                throw new IllegalArgumentException("amount must be positive");
            }
            return new Result(amount, true);
        }

        private static Result failure() {
            return new Result(0.0, false);
        }
    }
}
