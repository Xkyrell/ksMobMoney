package me.xkyrell.ksmobmoney.command;

import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.command.defaults.BukkitCommand;
import org.jetbrains.annotations.NotNull;
import java.util.*;
import java.util.function.*;

public abstract class AbstractExecutable extends BukkitCommand {

    private static final String DESCRIPTION = "A command provided by ksPlugins.";

    private final Set<AvailabilityNode> nodes = new HashSet<>();

    protected AbstractExecutable(@NotNull String name, @NotNull List<String> aliases) {
        super(name, DESCRIPTION, ("/").concat(name), aliases);
    }

    protected final void addAvailability(Predicate<? super CommandSender> check, Component message) {
        nodes.add(new AvailabilityNode(check, message));
    }

    protected final void addAvailability(Predicate<? super CommandSender> check, Supplier<Component> message) {
        nodes.add(new AvailabilityNode(check, message.get()));
    }

    public final boolean checkAvailabilities(CommandSender sender, AvailabilityType type) {
        return nodes.stream().allMatch(node -> node.check(sender, type));
    }

    public final boolean checkAvailabilities(CommandSender sender) {
        return checkAvailabilities(sender, AvailabilityType.EMPTY);
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    protected static class TabCompleter {

        private final Int2ObjectMap<List<String>> suggestions = new Int2ObjectOpenHashMap<>();
        private int startIndex = 0;

        public static TabCompleter create() {
            return new TabCompleter();
        }

        public TabCompleter from(int startIndex) {
            this.startIndex = startIndex;
            return this;
        }

        public TabCompleter supply(@NotNull List<String> completions) {
            Preconditions.checkArgument(startIndex >= 0, "Index must be at least 0.");
            suggestions.put(++startIndex, completions);
            return this;
        }

        public TabCompleter supply(@NotNull String completion) {
            return supply(Collections.singletonList(completion));
        }

        public TabCompleter supply(@NotNull Supplier<List<String>> onCompletions) {
            List<String> completions = onCompletions.get();
            if (completions == null || completions.isEmpty()) {
                return this;
            }
            return supply(completions);
        }

        public List<String> toSuggestions(String[] args) {
            List<String> foundSuggestions = suggestions.get(args.length);
            return Objects.requireNonNullElse(foundSuggestions, Collections.emptyList());
        }
    }

    private record AvailabilityNode(Predicate<? super CommandSender> condition, Component message) {

        private boolean check(CommandSender sender, AvailabilityType type) {
            if (condition.test(sender)) {
                type.action.accept(sender, message);
                return false;
            }
            return true;
        }
    }

    @RequiredArgsConstructor
    public enum AvailabilityType {
        EMPTY((__, ___) -> { }),
        HANDLER(Audience::sendMessage);

        private final BiConsumer<CommandSender, Component> action;

    }
}
