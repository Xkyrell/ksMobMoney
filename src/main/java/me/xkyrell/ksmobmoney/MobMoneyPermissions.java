package me.xkyrell.ksmobmoney;

import lombok.experimental.UtilityClass;
import java.util.function.DoubleFunction;

@UtilityClass
public final class MobMoneyPermissions {

    public static final DoubleFunction<String> LAZY_BOOSTER = multiplier -> {
        return "ksmobmoney.booster.x" + multiplier;
    };

    public static final String ADMIN = "ksmobmoney.admin";

}
