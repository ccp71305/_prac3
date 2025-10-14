package com.inttra.mercury.registration.converters;

import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;

public class JacksonListConverter<T> implements AttributeConverter<List<T>> {
    
    private final ObjectMapper mapper = new ObjectMapper();
    private final Class<T> elementType;
    
    public JacksonListConverter(Class<T> elementType) {
        this.elementType = elementType;
    }
    
    @Override
    public AttributeValue transformFrom(List<T> input) {
        try {
            String json = mapper.writeValueAsString(input);
            return AttributeValue.fromS(json);
        } catch (IOException e) {
            throw new RuntimeException("Failed to serialize list of " + elementType.getSimpleName(), e);
        }
    }
    
    @Override
    public List<T> transformTo(AttributeValue input) {
        try {
            return mapper.readValue(input.s(), mapper.getTypeFactory().constructCollectionType(List.class, elementType));
        } catch (IOException e) {
            throw new RuntimeException("Failed to deserialize list of " + elementType.getSimpleName(), e);
        }
    }
    
    @Override
    public EnhancedType<List<T>> type() {
        return EnhancedType.listOf(EnhancedType.of(elementType));
    }
    
    @Override
    public AttributeValueType attributeValueType() {
        return AttributeValueType.S;
    }
}
