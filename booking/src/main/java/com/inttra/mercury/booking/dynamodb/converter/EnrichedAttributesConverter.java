package com.inttra.mercury.booking.dynamodb.converter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.Map;

/**
 * AWS SDK 2.x AttributeConverter for {@link EnrichedAttributes} objects.
 * Serializes EnrichedAttributes objects to JSON strings for DynamoDB storage.
 */
public final class EnrichedAttributesConverter implements AttributeConverter<EnrichedAttributes> {

    private static final ObjectMapper OBJECT_MAPPER = createObjectMapper();

    private static ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.registerModule(new Jdk8Module());
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        return mapper;
    }

    @Override
    @SuppressWarnings("unchecked")
    public AttributeValue transformFrom(EnrichedAttributes input) {
        if (input == null) {
            return AttributeValue.builder().nul(true).build();
        }
        Map<String, Object> javaMap = OBJECT_MAPPER.convertValue(input, Map.class);
        return AttributeValue.fromM(LegacyMapConverter.toAttributeValueMap(javaMap));
    }

    @Override
    public EnrichedAttributes transformTo(AttributeValue attributeValue) {
        if (attributeValue == null || Boolean.TRUE.equals(attributeValue.nul())) {
            return null;
        }
        // Primary format: DynamoDB Map (M type) — matches production storage format
        if (attributeValue.hasM()) {
            Map<String, Object> simpleMap = LegacyMapConverter.toSimpleMap(attributeValue.m());
            return OBJECT_MAPPER.convertValue(simpleMap, EnrichedAttributes.class);
        }
        // Fallback: JSON string (S type) — for any records written during interim period
        String json = attributeValue.s();
        if (json != null && !json.isEmpty()) {
            try {
                return OBJECT_MAPPER.readValue(json, EnrichedAttributes.class);
            } catch (JsonProcessingException e) {
                throw new IllegalArgumentException("Failed to deserialize EnrichedAttributes from JSON: " + json, e);
            }
        }
        return null;
    }

    @Override
    public EnhancedType<EnrichedAttributes> type() {
        return EnhancedType.of(EnrichedAttributes.class);
    }

    @Override
    public AttributeValueType attributeValueType() {
        return AttributeValueType.M;
    }
}
