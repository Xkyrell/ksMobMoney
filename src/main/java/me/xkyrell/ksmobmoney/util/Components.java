package me.xkyrell.ksmobmoney.util;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@UtilityClass
public class Components {

    public Component replaceComponent(Component original, Map<String, Component> placeholders) {
        Component message = original;
        for (Map.Entry<String, Component> entry : placeholders.entrySet()) {
            message = message.replaceText(builder -> builder
                    .matchLiteral(entry.getKey())
                    .replacement(entry.getValue())
            );
        }
        return message;
    }

    public Component replace(Component original, Map<String, String> placeholders) {
        Component message = original;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            message = message.replaceText(builder -> builder
                    .matchLiteral(entry.getKey())
                    .replacement(entry.getValue())
            );
        }
        return message;
    }

    public static Component getLocalizedName(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return Component.empty();
        }

        Material material = item.getType();
        String key = material.getKey().getKey();
        String prefix = material.isBlock() ? "block.minecraft." : "item.minecraft.";
        return Component.translatable(prefix + key);
    }

    public List<Component> merge(String factor, List<Component> lore, List<Component> secondLore) {
        if (secondLore == null) {
            return lore;
        }

        List<Component> mergedLore = new ArrayList<>();
        for (Component line : lore) {
            String legacyLine = Colors.toLegacy(line);
            if (legacyLine.contains(factor)) {
                mergedLore.addAll(secondLore);
            }
            else {
                mergedLore.add(line);
            }
        }
        return mergedLore;
    }
}
