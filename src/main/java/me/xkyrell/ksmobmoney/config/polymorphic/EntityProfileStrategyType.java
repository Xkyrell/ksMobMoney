package me.xkyrell.ksmobmoney.config.polymorphic;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import me.xkyrell.ksmobmoney.config.serializer.PolymorphicType;
import me.xkyrell.ksmobmoney.profile.EntityProfileStrategy;
import me.xkyrell.ksmobmoney.profile.PercentageEntityProfileStrategy;
import me.xkyrell.ksmobmoney.profile.RangedEntityProfileStrategy;

@Getter
@RequiredArgsConstructor
public enum EntityProfileStrategyType implements PolymorphicType<EntityProfileStrategy> {

    PERCENTAGE("percentage", PercentageEntityProfileStrategy.class),
    RANGED("ranged", RangedEntityProfileStrategy.class);

    private final String discriminator;
    private final Class<? extends EntityProfileStrategy> type;

}
