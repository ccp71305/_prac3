package com.inttra.mercury.booking.dynamodb.converter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.booking.rapidreservation.model.Condition;
import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.Collections;
import java.util.List;

/**
 * AWS SDK 2.x AttributeConverter for {@link List} of {@link Condition} objects.
 * Serializes the condition list to JSON strings for DynamoDB storage.
 */
public final class ConditionListAttributeConverter implements AttributeConverter<List<Condition>> {

    private static final ObjectMapper OBJECT_MAPPER = createObjectMapper();
    private static final TypeReference<List<Condition>> LIST_TYPE = new TypeReference<>() {};

    private static ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return mapper;
    }

    @Override
    @SuppressWarnings("unchecked")
    public AttributeValue transformFrom(List<Condition> conditionList) {
        if (conditionList == null || conditionList.isEmpty()) {
            return AttributeValue.builder().nul(true).build();
        }
        List<Object> javaList = OBJECT_MAPPER.convertValue(conditionList, List.class);
        List<AttributeValue> avList = javaList.stream()
            .map(LegacyMapConverter::toAttributeValue)
            .collect(java.util.stream.Collectors.toList());
        return AttributeValue.fromL(avList);
    }

    @Override
    public List<Condition> transformTo(AttributeValue attributeValue) {
        if (attributeValue == null || Boolean.TRUE.equals(attributeValue.nul())) {
            return Collections.emptyList();
        }
        // Primary format: DynamoDB List of Documents (L type) — matches production storage format
        if (attributeValue.hasL()) {
            List<Object> simpleList = LegacyMapConverter.toSimpleList(attributeValue.l());
            return OBJECT_MAPPER.convertValue(simpleList, LIST_TYPE);
        }
        // Fallback: JSON string (S type) — for any records written during interim period
        String json = attributeValue.s();
        if (json != null && !json.isEmpty()) {
            try {
                return OBJECT_MAPPER.readValue(json, LIST_TYPE);
            } catch (JsonProcessingException e) {
                throw new IllegalArgumentException("Failed to deserialize Condition list from JSON: " + json, e);
            }
        }
        return Collections.emptyList();
    }

    @Override
    public EnhancedType<List<Condition>> type() {
        return EnhancedType.listOf(Condition.class);
    }

    @Override
    public AttributeValueType attributeValueType() {
        return AttributeValueType.L;
    }
}
