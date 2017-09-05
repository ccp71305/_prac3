package com.inttra.mercury.oceanschedules.util.function;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.inttra.mercury.oceanschedules.util.TimeAttribute;
import java.lang.reflect.Type;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import lombok.extern.slf4j.Slf4j;

/**
 * contains helper utility functions used throughout this application
 *
 */
@Slf4j
public class FunctionUtils {

    private static final Gson GSON = new Gson();
    private static final JsonParser JSON_PARSER = new JsonParser();
    private static final Type STRING_SET_TYPE = new TypeToken<Set<String>>() {
    }.getType();

    private static final BiPredicate<Map, String> mapContainsKey = (map, key) -> null != map &&
            null != map.get(key);

    public static boolean mapContainsKey(Map map, String key) {
        return mapContainsKey.test(map, key);
    }

    /**
     * This Function is used to convert dates to the canonical format required by the Schedule
     * objects
     *
     * @return
     */
    public static BiFunction<String, TimeAttribute, ZonedDateTime> convertToZonedDateTimeByPattern() {
        return (String dateString, TimeAttribute timeAttribute) -> {
            if (dateString != null) {
                return ZonedDateTime.parse(dateString, DateTimeFormatter.ofPattern(timeAttribute.
                        getAttribute())
                        .withZone(ZoneId.of(TimeAttribute.ZONE_ID_UTC.getAttribute())));
            } else {
                return null;
            }
        };
    }

    /**
     * This Function calculates the Inttra defined duration of schedule transit, which is actual
     * transit time +1 day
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
     * This method takes in 2 Set collections and returns a map containing all permutations from
     * SetA to SetB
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
     * This method extracts a single map attribute returned as a String from any Map<String, Object>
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
     * This method extracts an object as a List from a Map object. May contain duplicates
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
                Object attributeObject = attributeMap.get(attribute);
                JsonElement jsonElement = JSON_PARSER.parse(attributeObject.toString());
                if (jsonElement.isJsonPrimitive()) {
                    String jsonElementAsString = jsonElement.getAsString();
                    log.warn(
                            "extractSetOfSingleAttributes() expected set of single attributes of type string but found primitive" +
                            jsonElementAsString);
                    return Sets.newHashSet(jsonElementAsString);
                } else {
                    return GSON.fromJson(jsonElement, STRING_SET_TYPE);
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
                List<Map<String, Object>> attributeList = (List<Map<String, Object>>) attributeMap.
                        get(attribute);
                if (attributeList != null) {
                    return attributeList;
                }
            }
            return Collections.emptyList();
        };
    }
}
