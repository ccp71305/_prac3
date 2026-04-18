package com.inttra.mercury.booking.dynamodb.converter;

import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Utility for converting between DynamoDB SDK v2 AttributeValue Map/List types
 * and plain Java objects that Jackson can process.
 * <p>
 * Supports bidirectional conversion:
 * <ul>
 *   <li>{@code toSimpleMap/toSimpleValue}: DynamoDB Map(M) → Java Map (for reading)</li>
 *   <li>{@code toAttributeValue/toAttributeValueMap}: Java Map → DynamoDB Map(M) (for writing)</li>
 * </ul>
 * This preserves the native DynamoDB Map format used by AWS SDK v1's {@code @DynamoDBDocument}.
 * </p>
 */
final class LegacyMapConverter {

    private LegacyMapConverter() {
        // utility class
    }

    /**
     * Converts a DynamoDB Map (M-type AttributeValue) to a plain Java Map.
     *
     * @param dynamoMap the DynamoDB map to convert
     * @return a plain Java map suitable for Jackson deserialization
     */
    static Map<String, Object> toSimpleMap(Map<String, AttributeValue> dynamoMap) {
        Map<String, Object> result = new HashMap<>();
        for (Map.Entry<String, AttributeValue> entry : dynamoMap.entrySet()) {
            result.put(entry.getKey(), toSimpleValue(entry.getValue()));
        }
        return result;
    }

    /**
     * Converts a DynamoDB List (L-type AttributeValue) to a plain Java List.
     *
     * @param dynamoList the DynamoDB list to convert
     * @return a plain Java list suitable for Jackson deserialization
     */
    static List<Object> toSimpleList(List<AttributeValue> dynamoList) {
        return dynamoList.stream()
            .map(LegacyMapConverter::toSimpleValue)
            .collect(Collectors.toList());
    }

    /**
     * Converts any DynamoDB AttributeValue to its plain Java equivalent.
     *
     * @param av the AttributeValue to convert
     * @return the converted value, or null
     */
    static Object toSimpleValue(AttributeValue av) {
        if (av == null || Boolean.TRUE.equals(av.nul())) {
            return null;
        }
        if (av.s() != null) {
            return av.s();
        }
        if (av.n() != null) {
            String numStr = av.n();
            try {
                if (numStr.contains(".")) {
                    return Double.parseDouble(numStr);
                }
                long val = Long.parseLong(numStr);
                if (val >= Integer.MIN_VALUE && val <= Integer.MAX_VALUE) {
                    return (int) val;
                }
                return val;
            } catch (NumberFormatException e) {
                return numStr;
            }
        }
        if (av.bool() != null) {
            return av.bool();
        }
        if (av.hasM()) {
            return toSimpleMap(av.m());
        }
        if (av.hasL()) {
            return toSimpleList(av.l());
        }
        if (av.hasSs()) {
            return av.ss();
        }
        if (av.hasNs()) {
            return av.ns();
        }
        return null;
    }

    // ===== WRITE direction: Java objects → DynamoDB AttributeValue =====

    /**
     * Converts a plain Java Map to a DynamoDB Map (M-type AttributeValue).
     *
     * @param javaMap the plain Java map (from Jackson convertValue)
     * @return a DynamoDB map of AttributeValues
     */
    @SuppressWarnings("unchecked")
    static Map<String, AttributeValue> toAttributeValueMap(Map<String, Object> javaMap) {
        Map<String, AttributeValue> result = new HashMap<>();
        for (Map.Entry<String, Object> entry : javaMap.entrySet()) {
            AttributeValue av = toAttributeValue(entry.getValue());
            if (av != null) {
                result.put(entry.getKey(), av);
            }
        }
        return result;
    }

    /**
     * Converts any Java object to its DynamoDB AttributeValue equivalent.
     * Handles String, Number, Boolean, null, Map, and Collection types recursively.
     *
     * @param value the Java value to convert
     * @return the DynamoDB AttributeValue, or null-typed AttributeValue for null input
     */
    @SuppressWarnings("unchecked")
    static AttributeValue toAttributeValue(Object value) {
        if (value == null) {
            return AttributeValue.fromNul(true);
        }
        if (value instanceof String) {
            String s = (String) value;
            if (s.isEmpty()) {
                return AttributeValue.fromNul(true);
            }
            return AttributeValue.fromS(s);
        }
        if (value instanceof Number) {
            return AttributeValue.fromN(value.toString());
        }
        if (value instanceof Boolean) {
            return AttributeValue.fromBool((Boolean) value);
        }
        if (value instanceof Map) {
            Map<String, Object> map = (Map<String, Object>) value;
            return AttributeValue.fromM(toAttributeValueMap(map));
        }
        if (value instanceof Collection) {
            List<AttributeValue> list = ((Collection<?>) value).stream()
                .map(LegacyMapConverter::toAttributeValue)
                .collect(Collectors.toList());
            return AttributeValue.fromL(list);
        }
        // Fallback: convert to string representation
        return AttributeValue.fromS(value.toString());
    }
}
