package com.inttra.mercury.oceanschedules.util.function;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.inttra.mercury.oceanschedules.util.TimeAttribute;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;

/**
 * contains helper utility functions used throughout this application
 *
 */
public class FunctionUtils {

    private static final BiPredicate<Map, String> mapContainsKey = (map, key) -> null != map && null != map.get(key);

    public static boolean mapContainsKey(Map map, String key) {
        return mapContainsKey.test(map, key);
    }

    public static Function<String, ZonedDateTime> convertElasticScheduleDateFormat() {
        return (String dateString) -> {
            if (null != dateString) {
                return ZonedDateTime.parse(dateString, DateTimeFormatter.ofPattern(TimeAttribute.ELASTIC_DATE_PATTERN.getAttribute())
                        .withZone(ZoneId.of(TimeAttribute.ZONE_ID_UTC.getAttribute())));
            } else {
                return null;
            }
        };
    }

    public static BiFunction<ZonedDateTime, ZonedDateTime, Integer> calculateScheduleTransitDuration() {
        return (ZonedDateTime fromDate, ZonedDateTime toDate) -> {
            if ((null != fromDate) && (null != toDate) && (toDate.compareTo(fromDate) >= 0)) {
                fromDate = fromDate.truncatedTo(ChronoUnit.DAYS);
                toDate = toDate.truncatedTo(ChronoUnit.DAYS);
                long duration = ChronoUnit.DAYS.between(fromDate, toDate) + 1;
                return Long.valueOf(duration).intValue();
            } else {
                return null;
            }
        };
    }

    public static BiFunction<Set<String>, Set<String>, Multimap<String, String>> calculatePermutations() {
        return (Set<String> origins, Set<String> destinations) -> {
            Multimap<String, String> permutations = HashMultimap.create();
            if (origins != null && destinations != null) {
                origins.stream().forEach((String origin) -> {
                    destinations.stream().forEach((String destination) -> {
                        permutations.put(origin, destination);
                    });
                });
            }
            return permutations;
        };
    }
}
