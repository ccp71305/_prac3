package com.inttra.mercury.oceanschedules.process.common;

import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Slf4j
public class SharedUtil {
    public static final String PRE_FETCH_INDEX_PREFIX = "pre-fetch";
    public static final int LLOYDS_CHARACTER_LIMIT = 7;
    public static final int LLOYDS_CHARACTER_LIMIT_INDEX = LLOYDS_CHARACTER_LIMIT-1;
    public static final String DEFAULT_LLOYDS_NUMBER = "9999999";
    public static final String OS_PRO_CREATED_DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static final String EDI = "EDI";
    public static final String API = "API";
    public static final String LINER = "Liner";
    public static final String BARGE = "Barge";
    public static final String RAILROAD = "Railroad";
    public static final String FEEDER = "Feeder";
    public static final String TRUCK = "Truck";
    public static final String TERMINAL = "TERMINAL";
    public static final String UNSPECIFIED = "unspecified";
    public static final String DIRECT = "direct";
    public static final String TRANSSHIPMENT = "transshipment";

    public static final String SCHEDULE_REQUEST_DATE_PATTERN = "yyyy-MM-dd";
    public static final DateTimeFormatter SCHEDULE_REQUEST_DATE_FORMATTER = DateTimeFormatter.ofPattern(SCHEDULE_REQUEST_DATE_PATTERN);
    public static final String SLASH = "/";
    public static final String PAST_RANGE = "pastRange";
    public static final String FUTURE_RANGE = "futureRange";
    public static final String MAINLINE = "Mainline";

    public static String joinWithSlash(String source, String appendedValue) {
        if (!source.endsWith(SLASH)) {
            source = source + SLASH;
        }
        return source + appendedValue;
    }

    public static <T> T getValueFromMap(String key, Map<String, Object> map) {
        return (T) map.get(key);
    }

    /**
     * Convert String date to LocalDateTime
     * @param dateType Type of date to be parsed
     * @param dateValue Date value to be parsed
     * @param formatter DateTimeFormatter used to format string into LocalDateTime
     * @return LocalDateTime
     */
    public static LocalDateTime parseDate(String dateType, String dateValue, DateTimeFormatter formatter) {
        if (Strings.isNullOrEmpty(dateValue)) {
            return null;
        }
        try {
            return LocalDateTime.parse(dateValue, formatter);
        } catch (Exception e) {
            log.warn("Could not parse date type \"{}\" due to {}", dateType, e.getMessage());
            return null;
        }
    }

    /**
     * Calculates duration as END_DATE - START_DATE + 1, in days
     * @param startDate - LocalDateTime representing a start date
     * @param endDate - LocalDateTime representing a end date
     * @return int - number of days traveled from start date to end date
     */
    public static int durationInDays(LocalDateTime startDate, LocalDateTime endDate ) {
        if (startDate == null || endDate == null) {
            return 0;
        }
        return (int) Duration.between(startDate.toLocalDate().atStartOfDay(), endDate.toLocalDate().atStartOfDay()).plusDays(1).toDays();
    }

    /**
     * Convert String to an Integer
     * @param intValue Type of date to be parsed
     * @return Integer or null
     */
    public static Integer stringToInteger(String intValue) {
        if (Strings.isNullOrEmpty(intValue)) {
            return null;
        }
        try {
            return Integer.valueOf(intValue);
        } catch (Exception e) {
            return null;
        }
    }

    public static Boolean isLloydsCodeValid(String lloydsCode) {
        if (lloydsCode != null &&
                lloydsCode.length() == LLOYDS_CHARACTER_LIMIT &&
                !DEFAULT_LLOYDS_NUMBER.equals(lloydsCode)) {
            int sum = 0;
            for (int j = 0; j < LLOYDS_CHARACTER_LIMIT_INDEX; j++) {
                char c = lloydsCode.charAt(j);
                if ('0' <= c && c <= '9') {
                    sum += (c - 48) * (LLOYDS_CHARACTER_LIMIT-j);
                } else {
                    sum = 0;
                    break;
                }
            }
            return ((sum != 0) && ((sum % 10) == (lloydsCode.charAt(LLOYDS_CHARACTER_LIMIT_INDEX) - 48)));
        }
        return false;
    }

}
