package me.xkyrell.ksmobmoney.util;

import com.google.common.base.Preconditions;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.jetbrains.annotations.NotNull;
import java.util.List;

@UtilityClass
public class Colors {

    private static final LegacyComponentSerializer AMPERSAND_SERIALIZER = LegacyComponentSerializer.legacyAmpersand();

    public Component colorIfEmpty(@NotNull ComponentLike component, @NotNull TextColor color) {
        Preconditions.checkNotNull(component, "component cannot be null");
        Preconditions.checkNotNull(color, "color cannot be null");

        return component.asComponent().colorIfAbsent(color);
    }

    public Component normalizeItemName(@NotNull ComponentLike component) {
        Preconditions.checkNotNull(component, "component cannot be null");

        return colorIfEmpty(component, NamedTextColor.WHITE)
                .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }

    public List<Component> normalizeItemLore(List<? extends ComponentLike> lore) {
        return lore.stream()
                .map(Colors::normalizeItemName)
                .toList();
    }

    public Component fromLegacy(String message) {
        if (message == null)
            return Component.empty();
        return AMPERSAND_SERIALIZER.deserialize(message);
    }

    public Component fromLegacyWithFixer(String message) {
        Component component = fromLegacy(message);
        boolean hasItalic = component.hasDecoration(TextDecoration.ITALIC);
        return component.style(builder -> builder.decoration(TextDecoration.ITALIC, hasItalic));
    }

    public List<Component> fromLegacyWithFixer(List<String> input) {
        return input.stream()
                .map(Colors::fromLegacyWithFixer)
                .toList();
    }

    public List<Component> fromLegacy(List<String> content) {
        return content.stream()
                .map(Colors::fromLegacy)
                .toList();
    }

    public String toLegacy(Component message) {
        if (message == null) return "";
        return AMPERSAND_SERIALIZER.serialize(message);
    }

    public static String toLegacySection(Component message) {
        if (message == null) return "";
        return LegacyComponentSerializer.legacySection().serialize(message);
    }
}
