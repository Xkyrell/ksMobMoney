package me.xkyrell.ksmobmoney.util;

import lombok.experimental.UtilityClass;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

@UtilityClass
public class RandomUtil {

    public Random getOrCreate() {
        return Holder.RANDOM;
    }

    private static final class Holder {

        private static final Random RANDOM = ThreadLocalRandom.current();

    }
}
