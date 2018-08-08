package com.inttra.mercury.oceanschedules.process.outbound.formatter;

import com.google.common.base.Strings;
import com.google.common.collect.Sets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.Map;
import java.util.Set;

/**
 *
 *
 */
public class DataFormatter {

    private static final String EXPORT_PREFERENCE_DATE_FORMAT = "yyyy-MM-dd";
    private static final String PORT_PAIR_DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    private static final DateTimeFormatter EXPORT_PREFERENCE_DATE_TIME_FORMATTER = new DateTimeFormatterBuilder()
            .append(DateTimeFormatter.ofPattern(EXPORT_PREFERENCE_DATE_FORMAT))
            .parseDefaulting(ChronoField.NANO_OF_DAY, 0L)
            .toFormatter();
    private static final DateTimeFormatter PORT_PAIR_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(PORT_PAIR_DATE_TIME_FORMAT);

    public static DateTimeFormatter getExportPreferenceDateTimeFormatter() {
        return EXPORT_PREFERENCE_DATE_TIME_FORMATTER;
    }

    public static DateTimeFormatter getPortPairDateTimeFormatter() {
        return PORT_PAIR_DATE_TIME_FORMATTER;
    }

    public static LocalDateTime parsePortPairDateString(String portPairDate) {
        return LocalDateTime.parse(portPairDate, PORT_PAIR_DATE_TIME_FORMATTER);
    }

    public static Set<String> extractCommaSeparatedValueFromMap(Map<String, String> map, String key) {
        Set<String> values = null;
        if (map.containsKey(key)) {
            String commaSeparatedValues = map.get(key);
            if (!Strings.isNullOrEmpty(commaSeparatedValues)) {
                values = Sets.newHashSet(commaSeparatedValues.split(","));
            }
        }
        return values;
    }

    public static Boolean extractBooleanValue(Map<String, String> preferencesMap, String key) {
        if (preferencesMap.containsKey(key)) {
            return Boolean.parseBoolean(preferencesMap.get(key));
        }
        return null;
    }
}
