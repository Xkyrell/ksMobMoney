package me.xkyrell.ksmobmoney.config.polymorphic;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import me.xkyrell.ksmobmoney.config.serializer.PolymorphicType;
import me.xkyrell.ksmobmoney.profile.action.*;

@Getter
@RequiredArgsConstructor
public enum EntityRewardPickupActionType implements PolymorphicType<EntityRewardPickupAction> {

    ACTIONBAR("actionbar", ActionBarRewardPickupAction.class),
    COMMAND("command", CommandRewardPickupAction.class),
    ECONOMY("economy", EconomyRewardPickupAction.class),
    MESSAGE("message", MessageRewardPickupAction.class);

    private final String discriminator;
    private final Class<? extends EntityRewardPickupAction> type;

}
