package com.inttra.mercury.booking.dynamodb.converter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.dynamodb.OffsetDateTimeTypeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.Map;

/**
 * AWS SDK 2.x AttributeConverter for {@link Audit} objects.
 * Serializes Audit objects to JSON strings for DynamoDB storage.
 */
public final class AuditAttributeConverter implements AttributeConverter<Audit> {

    private static final ObjectMapper OBJECT_MAPPER = createObjectMapper();

    private static ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        javaTimeModule.addDeserializer(java.time.OffsetDateTime.class, new OffsetDateTimeTypeConverter());
        mapper.registerModule(javaTimeModule);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        return mapper;
    }

    @Override
    @SuppressWarnings("unchecked")
    public AttributeValue transformFrom(Audit audit) {
        if (audit == null) {
            return AttributeValue.builder().nul(true).build();
        }
        Map<String, Object> javaMap = OBJECT_MAPPER.convertValue(audit, Map.class);
        return AttributeValue.fromM(LegacyMapConverter.toAttributeValueMap(javaMap));
    }

    @Override
    public Audit transformTo(AttributeValue attributeValue) {
        if (attributeValue == null || Boolean.TRUE.equals(attributeValue.nul())) {
            return null;
        }
        // Primary format: DynamoDB Map (M type) — matches production storage format
        if (attributeValue.hasM()) {
            Map<String, Object> simpleMap = LegacyMapConverter.toSimpleMap(attributeValue.m());
            return OBJECT_MAPPER.convertValue(simpleMap, Audit.class);
        }
        // Fallback: JSON string (S type) — for any records written during interim period
        String json = attributeValue.s();
        if (json != null && !json.isEmpty()) {
            try {
                return OBJECT_MAPPER.readValue(json, Audit.class);
            } catch (JsonProcessingException e) {
                throw new IllegalArgumentException("Failed to deserialize Audit from JSON: " + json, e);
            }
        }
        return null;
    }

    @Override
    public EnhancedType<Audit> type() {
        return EnhancedType.of(Audit.class);
    }

    @Override
    public AttributeValueType attributeValueType() {
        return AttributeValueType.M;
    }
}
