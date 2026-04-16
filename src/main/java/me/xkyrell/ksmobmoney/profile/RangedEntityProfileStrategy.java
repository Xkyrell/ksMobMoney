package me.xkyrell.ksmobmoney.profile;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.xkyrell.ksmobmoney.util.RandomUtil;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@ConfigSerializable
public final class RangedEntityProfileStrategy implements EntityProfileStrategy {

    private double min;
    private double max;

    @Override
    public double calculate(@NotNull LivingEntity entity) {
        if (min == max) return min;
        if (min > max) {
            throw new IllegalArgumentException("min cannot be greater than max");
        }

        return min + RandomUtil.getOrCreate().nextDouble() * (max - min);
    }
}
