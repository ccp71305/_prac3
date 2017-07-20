package com.inttra.mercury.oceanschedules.util.function;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.inttra.mercury.oceanschedules.util.HamburgSudScheduleDataResponse;
import com.inttra.mercury.oceanschedules.util.TimeAttribute;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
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

    /**
     * This Function is used to convert dates to the canonical format required
     * by the Schedule objects
     *
     * @return
     */
    public static Function<String, ZonedDateTime> convertToCanonicalScheduleDateFormat() {
        return (String dateString) -> {
            if (null != dateString) {
                return ZonedDateTime.parse(dateString, DateTimeFormatter.ofPattern(TimeAttribute.SCHEDULE_DATE_PATTERN.getAttribute())
                        .withZone(ZoneId.of(TimeAttribute.ZONE_ID_UTC.getAttribute())));
            } else {
                return null;
            }
        };
    }

    /**
     * This Function calculates the Inttra defined duration of schedule transit,
     * which is actual transit time +1 day
     *
     * @return
     */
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

    /**
     * This method takes in 2 Set collections and returns a map containing all
     * permutations from SetA to SetB
     *
     * @return
     */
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

    /**
     * This method extracts a single map attribute returned as a String from any
     * Map<String, Object>
     *
     * @return
     */
    public static BiFunction<Map<String, Object>, String, String> extractSingleMapAttribute() {
        return (Map<String, Object> attributeMap, String attribute) -> {
            if (mapContainsKey(attributeMap, attribute)) {
                Object extractedAttribute = attributeMap.get(attribute);
                if (extractedAttribute != null) {
                    return extractedAttribute.toString();
                }
            }
            return null;
        };
    }

    /**
     * This method extract an object as a Map<String, Object> from another Map
     *
     * @return
     */
    public static BiFunction<Map<String, Object>, String, Map<String, Object>> extractMapAttributes() {
        return (Map<String, Object> attributeMap, String attribute) -> {
            if (mapContainsKey(attributeMap, attribute)) {
                Map<String, Object> extractedMap = (Map<String, Object>) attributeMap.get(attribute);
                if (extractedMap != null) {
                    return extractedMap;
                }
            }
            return Collections.emptyMap();
        };
    }

    /**
     * This method extracts an object as a List from a Map object. May contain
     * duplicates
     *
     * @return
     */
    public static BiFunction<Map<String, Object>, String, List<String>> extractListOfSingleAttributes() {
        return (Map<String, Object> attributeMap, String attribute) -> {
            if (mapContainsKey(attributeMap, attribute)) {
                List<String> attributeList = (List<String>) attributeMap.get(attribute);
                if (attributeList != null) {
                    return attributeList;
                }
            }
            return Collections.emptyList();
        };
    }

    /**
     * This method extracts an object as a distinct Set from a Map object.
     *
     * @return
     */
    public static BiFunction<Map<String, Object>, String, Set<String>> extractSetOfSingleAttributes() {
        return (Map<String, Object> attributeMap, String attribute) -> {
            if (mapContainsKey(attributeMap, attribute)) {
                Set<String> attributeList = (Set<String>) attributeMap.get(attribute);
                if (attributeList != null) {
                    return attributeList;
                }
            }
            return Collections.emptySet();
        };
    }

    /**
     * This Function extracts a List of of objects as Maps from a Map object
     *
     * @return
     */
    public static BiFunction<Map<String, Object>, String, List<Map<String, Object>>> extractListOfMapAttributes() {
        return (Map<String, Object> attributeMap, String attribute) -> {
            if (mapContainsKey(attributeMap, attribute)) {
                List<Map<String, Object>> attributeList = (List<Map<String, Object>>) attributeMap.get(attribute);
                if (attributeList != null) {
                    return attributeList;
                }
            }
            return Collections.emptyList();
        };
    }
}
