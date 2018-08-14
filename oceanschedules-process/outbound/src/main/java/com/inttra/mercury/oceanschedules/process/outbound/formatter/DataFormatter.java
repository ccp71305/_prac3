package com.inttra.mercury.oceanschedules.process.outbound.formatter;

import com.google.common.base.Strings;
import com.google.common.collect.Sets;
import com.inttra.mercury.oceanschedules.process.outbound.preference.PortCombination;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_TRANSACTIONS_PER_FILE;

/**
 *
 *
 */
public class DataFormatter {

    private static final String COMMA = ",";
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

    public static Set<PortCombination> extractCommaSeparatedPortCombinations(List<String> combinations) {
        if (combinations != null) {
            return combinations.stream().map((String combination) -> {
                return generatePortCombination(combination);
            }).filter(Objects::nonNull).collect(Collectors.toSet());
        }
        return null;
    }

    public static Boolean extractBooleanValue(Map<String, String> preferencesMap, String key) {
        if (preferencesMap.containsKey(key)) {
            return Boolean.parseBoolean(preferencesMap.get(key));
        }
        return null;
    }

    private static PortCombination generatePortCombination(String combination) {
        if (combination != null && !combination.isEmpty()) {
            String[] ports = combination.split(COMMA);
            if (ports.length > 1) {
                return new PortCombination(ports[0], ports[1]);
            }
        }
        return null;
    }

    public static Integer extractWeeksOut(Map<String, String> preferencesMap, String key) {
        if (preferencesMap.containsKey(key)) {
            String weeksOut = preferencesMap.get(key);
            if (weeksOut != null) {
                return Integer.parseInt(preferencesMap.get(key));
            }
        }
        return 0;
    }

    public static Integer extractTransactionsPerFile(Map<String, String> preferencesMap, String key) {
        if (preferencesMap.containsKey(key)) {
            String transactionsPerFile = preferencesMap.get(key);
            if (transactionsPerFile != null) {
                return Integer.parseInt(transactionsPerFile);
            }
        }
        return null;
    }
}
