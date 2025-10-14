package com.inttra.mercury.registration.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.registration.model.Audit;
import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

public class AuditConverter implements AttributeConverter<Audit> {
    private final ObjectMapper mapper = new ObjectMapper();
    
    @Override
    public AttributeValue transformFrom(Audit input) {
        try {
            String json = mapper.writeValueAsString(input);
            return AttributeValue.fromS(json);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize Audit", e);
        }
    }
    
    @Override
    public Audit transformTo(AttributeValue input) {
        try {
            return mapper.readValue(input.s(), Audit.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize Audit", e);
        }
    }
    
    @Override
    public EnhancedType<Audit> type() {
        return EnhancedType.of(Audit.class);
    }
    
    @Override
    public AttributeValueType attributeValueType() {
        return AttributeValueType.S;
    }
}
