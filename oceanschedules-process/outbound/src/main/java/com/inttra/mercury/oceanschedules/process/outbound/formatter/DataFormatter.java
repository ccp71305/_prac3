package com.inttra.mercury.oceanschedules.process.outbound.formatter;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.List;
import java.util.Map;

/**
 *
 *
 */
public class DataFormatter {

    private static final String EXPORT_PREFERENCE_DATE_FORMAT = "yyyy-MM-dd";
    private static final DateTimeFormatter EXPORT_PREFERENCE_DATE_TIME_FORMATTER = new DateTimeFormatterBuilder()
            .append(DateTimeFormatter.ofPattern(EXPORT_PREFERENCE_DATE_FORMAT))
            .parseDefaulting(ChronoField.NANO_OF_DAY, 0L)
            .toFormatter();

    public static DateTimeFormatter getExportPreferenceDateTimeFormatter() {
        return EXPORT_PREFERENCE_DATE_TIME_FORMATTER;
    }

    public static LocalDateTime parsePortPairDateString(String portPairDate) {
        return LocalDateTime.parse(portPairDate, EXPORT_PREFERENCE_DATE_TIME_FORMATTER);
    }

    public static List<String> extractCommaSeparatedValueFromMap(Map<String, String> map, String key) {
        List<String> values = null;
        if (map.containsKey(key)) {
            String commaSeparatedValues = map.get(key);
            if (!Strings.isNullOrEmpty(commaSeparatedValues)) {
                values = Lists.newArrayList(commaSeparatedValues.split(","));
            }
        }
        return values;
    }
}
