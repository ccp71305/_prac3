package com.inttra.mercury.oceanschedules.process.outbound.formatter;

import com.google.common.base.Strings;
import com.google.common.collect.Sets;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.outbound.preference.PortCombination;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 *
 *
 */
@Slf4j
public class DataFormatter {

    private static final String PIPE_DELIMITER = "\\|";
    private static final String EXPORT_PREFERENCE_DATE_FORMAT = "yyyy-MM-dd";
    private static final String PORT_PAIR_DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    private static final DateTimeFormatter EXPORT_PREFERENCE_DATE_TIME_FORMATTER = new DateTimeFormatterBuilder()
            .append(DateTimeFormatter.ofPattern(EXPORT_PREFERENCE_DATE_FORMAT))
            .parseDefaulting(ChronoField.NANO_OF_DAY, 0L)
            .toFormatter();
    private static final DateTimeFormatter PORT_PAIR_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(PORT_PAIR_DATE_TIME_FORMAT);
    private static final int MIN_LIMIT = 10;
    private static final int MAX_LIMIT = 100;
    private static final int MIN_WEEKS_OUT = 2;
    private static final int MAX_WEEKS_OUT = 8;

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

    public static Set<String> stringToSet(Map<String, String> map, String key) {
        final Set<String> values = extractCommaSeparatedValueFromMap(map, key);
        return (values == null) ? new HashSet<>() : values;
    }

    public static Set<PortCombination> extractCommaSeparatedPortCombinations(List<String> combinations) {
        if (combinations != null) {
            return combinations.stream()
                    .map(DataFormatter::generatePortCombination)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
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
            String[] ports = combination.split(PIPE_DELIMITER);
            if (ports.length > 2) {
                return new PortCombination(ports[0], ports[1], ports[2]);
            }
        }
        return null;
    }

    public static Integer extractWeeksOut(Map<String, String> preferencesMap, String key, InformationLogger informationLogger, Integer inttraCompanyId) {
        if (preferencesMap.containsKey(key)) {
            String weeksOut = preferencesMap.get(key);

            if (weeksOut != null) {
                if (weeksOut.equalsIgnoreCase("NONE")) {
                    return 0;
                } else {
                    int weeksOutCount = Integer.parseInt(preferencesMap.get(key));
                    if (weeksOutCount % 2 != 0) {
                        informationLogger.addWarnLog(String.format("%s - Weeks Out (%s) cannot be odd, setting it to %s", inttraCompanyId, weeksOutCount, (weeksOutCount+1)));
                        weeksOutCount = weeksOutCount + 1;
                    }
                    if (weeksOutCount < MIN_WEEKS_OUT) {
                        informationLogger.addWarnLog(String.format("%s - Weeks Out (%s) is less than min limit, setting it to %s", inttraCompanyId, weeksOutCount, MIN_WEEKS_OUT));
                        weeksOutCount = MIN_WEEKS_OUT;
                    }
                    if (weeksOutCount > MAX_WEEKS_OUT) {
                        informationLogger.addWarnLog(String.format("%s - Weeks Out (%s) is greater than max limit, setting it to %s", inttraCompanyId, weeksOutCount, MAX_WEEKS_OUT));
                        weeksOutCount = MAX_WEEKS_OUT;
                    }
                    return weeksOutCount;
                }
            }
        }
        return MAX_WEEKS_OUT;
    }

    public static Integer extractTransactionsPerFile(Map<String, String> preferencesMap, String key, InformationLogger informationLogger, Integer inttraCompanyId) {
        if (preferencesMap.containsKey(key)) {
            String transactionsPerFile = preferencesMap.get(key);
            if (transactionsPerFile != null) {
                int transactionCount = Integer.parseInt(transactionsPerFile);
                if (transactionCount < MIN_LIMIT) {
                    informationLogger.addWarnLog(String.format("%s - Transactions Per File (%s) less than min limit, setting it to %s", inttraCompanyId, transactionCount, MIN_LIMIT));
                    transactionCount = MIN_LIMIT;
                }
                if (transactionCount > MAX_LIMIT) {
                    informationLogger.addWarnLog(String.format("%s - Transactions Per File (%s) greater than max limit, setting it to %s", inttraCompanyId, transactionCount, MAX_LIMIT));
                    transactionCount = MAX_LIMIT;
                }
                return transactionCount;
            }
        }
        informationLogger.addWarnLog(String.format("%s - Transactions Per File NOT SET, setting it to %s", inttraCompanyId, MAX_LIMIT));
        return MAX_LIMIT;
    }

}
