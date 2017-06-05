package com.inttra.mercury.oceanschedules.util.function;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;


/**
 * contains helper utility functions used throughout this application
 *
 */
public class FunctionUtils {

    private static final String ELASTIC_DATE_PATTERN = "yyyy-MM-dd HH:mm:ss";
    private static final String ZONE_ID_UTC = "UTC";
    private static final BiPredicate<Map, String> mapContainsKey = (map, key) -> null != map && null != map.get(key);
    
    public static boolean mapContainsKey(Map map, String key) {
        return mapContainsKey.test(map, key);
    }
    
    public static Function<String, ZonedDateTime> convertElasticScheduleDateFormat() {
        return (String dateString) -> {
            if(null != dateString) {
                return ZonedDateTime.parse(dateString, DateTimeFormatter.ofPattern(ELASTIC_DATE_PATTERN).withZone(ZoneId.of(ZONE_ID_UTC)));
            } else {
                return null;
            }
        };
    }

    public static BiFunction<ZonedDateTime, ZonedDateTime, Integer> calculateDuration() {
        return (ZonedDateTime fromDate, ZonedDateTime toDate) -> {
            if(null != fromDate && null != toDate) {
                return ((Long) ChronoUnit.DAYS.between(fromDate, toDate)).intValue();
            } else {
                return 0;
            }
        };
    }
}
