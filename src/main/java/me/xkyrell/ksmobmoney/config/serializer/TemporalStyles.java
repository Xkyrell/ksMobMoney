package me.xkyrell.ksmobmoney.config.serializer;

import lombok.experimental.UtilityClass;
import me.xkyrell.temporal.TemporalUnit;
import me.xkyrell.temporal.format.impl.TextualTemporalFormatter;
import me.xkyrell.temporal.format.impl.TextualTemporalParser;
import me.xkyrell.temporal.format.registry.TemporalEntry;
import me.xkyrell.temporal.format.registry.TemporalRegistry;
import me.xkyrell.temporal.format.style.TextualTemporalStyle;
import java.util.Map;

import static me.xkyrell.temporal.TemporalUnit.*;

@UtilityClass
final class TemporalStyles {

    public static final TextualTemporalStyle DEFAULT_STYLE = TextualTemporalStyle.builder()
            .formatter(TextualTemporalFormatter::new)
            .parser(TextualTemporalParser::new)
            .unit(new InternalTemporalRegistry())
            .pluralize(__ -> 0)
            .includeSmallestUnit()
            .build();

    private static final class InternalTemporalRegistry implements TemporalRegistry<String, TemporalEntry> {

        @Override
        public Map<String, TemporalEntry> loadStyles() {
            return Map.of(
                    "d", entry(DAYS, "d"),
                    "h", entry(HOURS, "h"),
                    "m", entry(MINUTES, "m"),
                    "s", entry(SECONDS, "s")
            );
        }

        private TemporalEntry entry(TemporalUnit unit, String name) {
            return new TemporalEntry(unit, new String[] { name });
        }
    }
}
