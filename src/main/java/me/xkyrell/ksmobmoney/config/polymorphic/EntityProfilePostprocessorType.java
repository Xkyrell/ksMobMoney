package me.xkyrell.ksmobmoney.config.polymorphic;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import me.xkyrell.ksmobmoney.config.serializer.PolymorphicType;
import me.xkyrell.ksmobmoney.profile.EntityProfileStrategy;
import me.xkyrell.ksmobmoney.profile.TransferPostprocessor;

@Getter
@RequiredArgsConstructor
public enum EntityProfilePostprocessorType implements PolymorphicType<EntityProfileStrategy.Postprocessor> {

    TRANSFER("transfer", TransferPostprocessor.class);

    private final String discriminator;
    private final Class<? extends EntityProfileStrategy.Postprocessor> type;

}
