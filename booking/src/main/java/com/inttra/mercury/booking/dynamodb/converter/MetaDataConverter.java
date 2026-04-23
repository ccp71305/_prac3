package com.inttra.mercury.booking.dynamodb.converter;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.inttra.mercury.booking.dynamodb.FlexibleLocalDateTimeDeserializer;
import com.inttra.mercury.booking.util.MetaData;
import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * AWS SDK 2.x AttributeConverter for {@link MetaData} objects.
 * Serializes MetaData objects to JSON strings for DynamoDB storage.
 */
public final class MetaDataConverter implements AttributeConverter<MetaData> {

    private static final ObjectMapper OBJECT_MAPPER = createObjectMapper();

    private static ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        javaTimeModule.addDeserializer(java.time.LocalDateTime.class, new FlexibleLocalDateTimeDeserializer());
        mapper.registerModule(javaTimeModule);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        // MixIn overrides @JsonFormat on MetaData.timestamp to use ISO T-separator format
        // for DynamoDB storage, ensuring backward compatibility with visibility SDK v1
        // which reads timestamps using DateTimeFormatter.ISO_DATE_TIME.
        // The class-level @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss.SS") is used for SQS
        // serialization (via Json.toJsonString) to maintain compat with transformer/distributor.
        mapper.addMixIn(MetaData.class, MetaDataDynamoDbMixIn.class);
        return mapper;
    }

    /**
     * Jackson MixIn that overrides MetaData.timestamp serialization format for DynamoDB storage.
     * Uses {@code shape = STRING} which delegates to JavaTimeModule's default ISO serializer,
     * producing ISO T-separator format (e.g. "2020-04-14T10:21:53.78").
     * This is needed because the class-level annotation uses space-separator format for SQS compat.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    abstract static class MetaDataDynamoDbMixIn {
        @JsonFormat(shape = JsonFormat.Shape.STRING)
        @JsonDeserialize(using = FlexibleLocalDateTimeDeserializer.class)
        abstract LocalDateTime getTimestamp();
    }

    @Override
    @SuppressWarnings("unchecked")
    public AttributeValue transformFrom(MetaData input) {
        if (input == null) {
            return AttributeValue.builder().nul(true).build();
        }
        Map<String, Object> javaMap = OBJECT_MAPPER.convertValue(input, Map.class);
        return AttributeValue.fromM(LegacyMapConverter.toAttributeValueMap(javaMap));
    }

    @Override
    public MetaData transformTo(AttributeValue attributeValue) {
        if (attributeValue == null || Boolean.TRUE.equals(attributeValue.nul())) {
            return null;
        }
        // Primary format: DynamoDB Map (M type) — matches production storage format
        if (attributeValue.hasM()) {
            Map<String, Object> simpleMap = LegacyMapConverter.toSimpleMap(attributeValue.m());
            return OBJECT_MAPPER.convertValue(simpleMap, MetaData.class);
        }
        // Fallback: JSON string (S type) — for any records written during interim period
        String json = attributeValue.s();
        if (json != null && !json.isEmpty()) {
            try {
                return OBJECT_MAPPER.readValue(json, MetaData.class);
            } catch (JsonProcessingException e) {
                throw new IllegalArgumentException("Failed to deserialize MetaData from JSON: " + json, e);
            }
        }
        return null;
    }

    @Override
    public EnhancedType<MetaData> type() {
        return EnhancedType.of(MetaData.class);
    }

    @Override
    public AttributeValueType attributeValueType() {
        return AttributeValueType.M;
    }
}
