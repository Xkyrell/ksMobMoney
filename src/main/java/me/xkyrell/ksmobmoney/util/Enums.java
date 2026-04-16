package me.xkyrell.ksmobmoney.util;

import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.Nullable;
import java.util.Optional;

@UtilityClass
public class Enums {

    public <T extends Enum<T>> T parseOrThrow(Class<T> enumClass, String name) {
        return parseSafe(enumClass, name, true).orElseThrow(
                () -> new IllegalArgumentException("Unknown constant: " + name)
        );
    }

    public <T extends Enum<T>> T parseOrThrow(Class<T> enumClass, String name, boolean toUpperCase) {
        return Optional.ofNullable(parse(enumClass, name, toUpperCase)).orElseThrow(
                () -> new IllegalArgumentException("Unknown constant: " + name)
        );
    }

    public <T extends Enum<T>> Optional<T> parseSafe(Class<T> enumClass, String name) {
        return parseSafe(enumClass, name, true);
    }

    public <T extends Enum<T>> Optional<T> parseSafe(Class<T> enumClass, String name, boolean toUpperCase) {
        return Optional.ofNullable(parse(enumClass, name, toUpperCase));
    }

    @Nullable
    public <T extends Enum<T>> T parse(Class<T> enumClass, String name) {
        return parse(enumClass, name, true);
    }

    @Nullable
    public <T extends Enum<T>> T parse(Class<T> enumClass, String name, boolean toUpperCase) {
        if (name == null || name.isEmpty()) {
            return null;
        }

        if (toUpperCase) {
            name = name.toUpperCase();
        }

        try {
            return Enum.valueOf(enumClass, name);
        }
        catch (IllegalArgumentException e) {
            return null;
        }
    }
}
