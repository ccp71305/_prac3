package com.inttra.mercury.registration.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.registration.model.Audit;
import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.Map;
import java.util.stream.Collectors;
import static com.inttra.mercury.util.JsonSupport.OBJECT_MAPPER;

public class AuditConverter implements AttributeConverter<Audit> {
    
    @Override
    public AttributeValue transformFrom(Audit input) {
        if (input == null) {
            return AttributeValue.fromM(Map.of());
        }
        
        try {
            // Convert POJO to Map<String, Object>
            Map<String, Object> flatMap = OBJECT_MAPPER.convertValue(input, Map.class);
            
            // Convert to Map<String, AttributeValue>
            Map<String, AttributeValue> attributeMap = flatMap.entrySet().stream()
                .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    e -> {
                        Object val = e.getValue();
                        if (val instanceof String) return AttributeValue.fromS((String) val);
                        if (val instanceof Number) return AttributeValue.fromN(val.toString());
                        if (val instanceof Boolean) return AttributeValue.fromBool((Boolean) val);
                        return AttributeValue.fromS(val != null ? val.toString() : null); // fallback
                    }
                ));
            
            return AttributeValue.fromM(attributeMap);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize Audit", e);
        }
        
    }
    
    @Override
    public Audit transformTo(AttributeValue input) {
        if (input == null || input.m() == null || input.m().isEmpty()) {
            return null;
        }
        try {
            Map<String, AttributeValue> rawMap = input.m();
            // Convert AttributeValue map to a flat Map<String, Object>
            Map<String, Object> flatMap = rawMap.entrySet().stream()
                .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    e -> {
                        AttributeValue val = e.getValue();
                        if (val.s() != null) return val.s();
                        if (val.n() != null) return val.n();
                        if (val.bool() != null) return val.bool();
                        return null; // extend for L, M, etc. if needed
                    }
                ));
            
            return OBJECT_MAPPER.convertValue(flatMap, Audit.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert Audit map", e);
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
