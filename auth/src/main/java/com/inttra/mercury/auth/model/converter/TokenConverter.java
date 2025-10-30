package com.inttra.mercury.auth.model.converter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.auth.model.Token;
import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import static com.inttra.mercury.util.JsonSupport.OBJECT_MAPPER;

/**
 * Converter for Token objects to/from DynamoDB AttributeValue.
 * Uses JSON serialization to store Token as a string attribute.
 *
 */
public final class TokenConverter implements AttributeConverter<Token> {

    @Override
    public AttributeValue transformFrom(Token token) {
        if (token == null) {
            return null;
        }
        try {
            final String json = OBJECT_MAPPER.writeValueAsString(token);
            return AttributeValue.builder().s(json).build();
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to serialize Token", e);
        }
    }

    @Override
    public Token transformTo(AttributeValue attributeValue) {
        if (attributeValue == null || attributeValue.s() == null) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(attributeValue.s(), Token.class);
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to deserialize Token", e);
        }
    }

    @Override
    public EnhancedType<Token> type() {
        return EnhancedType.of(Token.class);
    }

    @Override
    public AttributeValueType attributeValueType() {
        return AttributeValueType.S;
    }
}

