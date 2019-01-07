package com.inttra.mercury.oceanschedules.process.outbound.formatter;

import com.google.common.base.Strings;
import com.google.common.collect.Sets;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.outbound.preference.PortCombination;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.CustomAdapters;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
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
            String[] ports = combination.split(PIPE_DELIMITER);
            if (ports.length > 2) {
                return new PortCombination(ports[0], ports[1], ports[2]);
            }
        }
        return null;
    }

    public static Integer extractWeeksOut(Map<String, String> preferencesMap, String key, InformationLogger informationLogger) {
        if (preferencesMap.containsKey(key)) {
            String weeksOut = preferencesMap.get(key);
            if (weeksOut != null) {
                int weeksOutCount = Integer.parseInt(preferencesMap.get(key));
                if (weeksOutCount % 2 != 0) {
                    informationLogger.addWarnLog("Weeks Out cannot be odd, setting it to closest even number");
                    weeksOutCount = weeksOutCount + 1;
                }
                if (weeksOutCount < MIN_WEEKS_OUT) {
                    informationLogger.addWarnLog("Weeks Out is less than min limit, setting it to min limit");
                    weeksOutCount = MIN_WEEKS_OUT;
                }
                if (weeksOutCount > MAX_WEEKS_OUT) {
                    informationLogger.addWarnLog("Weeks Out is greater than max limit, setting it to max limit");
                    weeksOutCount = MAX_WEEKS_OUT;
                }
                return weeksOutCount;
            }
        }
        return MAX_WEEKS_OUT;
    }

    public static Integer extractTransactionsPerFile(Map<String, String> preferencesMap, String key, InformationLogger informationLogger) {
        if (preferencesMap.containsKey(key)) {
            String transactionsPerFile = preferencesMap.get(key);
            if (transactionsPerFile != null) {
                int transactionCount = Integer.parseInt(transactionsPerFile);
                if (transactionCount < MIN_LIMIT) {
                    informationLogger.addWarnLog("Transactions Per File less than min limit, setting it to min limit");
                    transactionCount = MIN_LIMIT;
                }
                if (transactionCount > MAX_LIMIT) {
                    informationLogger.addWarnLog("Transactions Per File greater than max limit, setting it to max limit");
                    transactionCount = MAX_LIMIT;
                }
                return transactionCount;
            }
        }
        return null;
    }

    public static CustomAdapters extractCustomAdapter(Map<String, String> preferencesMap, String key) {
        String customAdapter = preferencesMap.get(key);
        if (customAdapter != null) {
            return EnumUtils.getEnum(CustomAdapters.class, customAdapter.toLowerCase());
        }
        return null;
    }
}
