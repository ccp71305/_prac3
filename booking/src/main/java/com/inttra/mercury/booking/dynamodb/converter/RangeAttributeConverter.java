package com.inttra.mercury.booking.dynamodb.converter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.booking.rapidreservation.model.Range;
import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.Map;

/**
 * AWS SDK 2.x AttributeConverter for {@link Range} objects.
 * Serializes Range objects to JSON strings for DynamoDB storage.
 */
public final class RangeAttributeConverter implements AttributeConverter<Range> {

    private static final ObjectMapper OBJECT_MAPPER = createObjectMapper();

    private static ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return mapper;
    }

    @Override
    @SuppressWarnings("unchecked")
    public AttributeValue transformFrom(Range range) {
        if (range == null) {
            return AttributeValue.builder().nul(true).build();
        }
        Map<String, Object> javaMap = OBJECT_MAPPER.convertValue(range, Map.class);
        return AttributeValue.fromM(LegacyMapConverter.toAttributeValueMap(javaMap));
    }

    @Override
    public Range transformTo(AttributeValue attributeValue) {
        if (attributeValue == null || Boolean.TRUE.equals(attributeValue.nul())) {
            return null;
        }
        // Primary format: DynamoDB Map (M type) — matches production storage format
        if (attributeValue.hasM()) {
            Map<String, Object> simpleMap = LegacyMapConverter.toSimpleMap(attributeValue.m());
            return OBJECT_MAPPER.convertValue(simpleMap, Range.class);
        }
        // Fallback: JSON string (S type) — for any records written during interim period
        String json = attributeValue.s();
        if (json != null && !json.isEmpty()) {
            try {
                return OBJECT_MAPPER.readValue(json, Range.class);
            } catch (JsonProcessingException e) {
                throw new IllegalArgumentException("Failed to deserialize Range from JSON: " + json, e);
            }
        }
        return null;
    }

    @Override
    public EnhancedType<Range> type() {
        return EnhancedType.of(Range.class);
    }

    @Override
    public AttributeValueType attributeValueType() {
        return AttributeValueType.M;
    }
}
