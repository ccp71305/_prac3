package com.inttra.mercury.booking.dynamodb.converter;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.dynamodb.OffsetDateTimeTypeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * AWS SDK 2.x AttributeConverter for {@link Audit} objects.
 * <p>
 * Uses two separate ObjectMappers to decouple DynamoDB storage format from REST API format:
 * <ul>
 *   <li>{@code DYNAMO_OBJECT_MAPPER} — for WRITING to DynamoDB. Uses {@link DateTimeFormatter#ISO_DATE_TIME}
 *       which produces literal "Z" for UTC timestamps (e.g., "2026-05-05T15:19:27.210972723Z").
 *       This matches production (pre-upgrade) format and is required for visibility module compatibility.</li>
 *   <li>{@code OBJECT_MAPPER} — for READING from DynamoDB. Uses {@link OffsetDateTimeTypeConverter}
 *       which handles all historical formats: "Z", "+00:00", "+0000", variable precision.</li>
 * </ul>
 * <p>
 * REST API serialization (producing "+0000" for ETL) is controlled by {@code @JsonFormat(pattern="SSSZ")}
 * on {@link Audit} fields and uses Dropwizard's ObjectMapper — completely independent of this converter.
 */
public final class AuditAttributeConverter implements AttributeConverter<Audit> {

    private static final ObjectMapper OBJECT_MAPPER = createObjectMapper();
    private static final ObjectMapper DYNAMO_OBJECT_MAPPER = createDynamoObjectMapper();

    private static ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        javaTimeModule.addDeserializer(OffsetDateTime.class, new OffsetDateTimeTypeConverter());
        mapper.registerModule(javaTimeModule);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        return mapper;
    }

    /**
     * Creates a DynamoDB-specific ObjectMapper that serializes OffsetDateTime using
     * {@link DateTimeFormatter#ISO_DATE_TIME}, producing "Z" suffix for UTC.
     * This custom serializer takes priority over @JsonFormat annotations on Audit fields,
     * effectively decoupling DynamoDB storage format from REST API output format.
     */
    private static ObjectMapper createDynamoObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        javaTimeModule.addDeserializer(OffsetDateTime.class, new OffsetDateTimeTypeConverter());
        javaTimeModule.addSerializer(OffsetDateTime.class, new StdSerializer<OffsetDateTime>(OffsetDateTime.class) {
            @Override
            public void serialize(OffsetDateTime value, JsonGenerator gen, SerializerProvider provider)
                    throws IOException {
                gen.writeString(value.format(DateTimeFormatter.ISO_DATE_TIME));
            }
        });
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
        Map<String, Object> javaMap = DYNAMO_OBJECT_MAPPER.convertValue(audit, Map.class);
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
