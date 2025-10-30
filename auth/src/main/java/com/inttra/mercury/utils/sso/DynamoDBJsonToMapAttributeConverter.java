package com.inttra.mercury.utils.sso;

import com.inttra.mercury.util.JsonSupport;
import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.Map;

/**
 * Converter for Map<String, String> to/from JSON string in DynamoDB.
 * <p>
 * Uses AWS SDK v2 AttributeConverter interface.
 * </p>
 *
 * @since 1.0
 */
public final class DynamoDBJsonToMapAttributeConverter implements AttributeConverter<Map<String, String>> {

    @Override
    public AttributeValue transformFrom(Map<String, String> object) {
        if (object == null) {
            return null;
        }
        try {
            final String json = JsonSupport.toJson(object);
            return AttributeValue.builder().s(json).build();
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize Map to JSON", e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, String> transformTo(AttributeValue attributeValue) {
        if (attributeValue == null || attributeValue.s() == null) {
            return null;
        }
        try {
            return JsonSupport.fromJson(attributeValue.s(), Map.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize JSON to Map", e);
        }
    }

    @Override
    public EnhancedType<Map<String, String>> type() {
        return EnhancedType.mapOf(String.class, String.class);
    }

    @Override
    public AttributeValueType attributeValueType() {
        return AttributeValueType.S;
    }
}
