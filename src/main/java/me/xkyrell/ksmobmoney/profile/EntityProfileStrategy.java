package me.xkyrell.ksmobmoney.profile;

import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

public interface EntityProfileStrategy {

    double calculate(@NotNull LivingEntity entity);

    interface Postprocessor {

        void accept(@NotNull LivingEntity entity, double amount);

    }
}
