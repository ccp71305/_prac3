package com.inttra.mercury.registration.converters;

import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import static com.inttra.mercury.util.JsonSupport.OBJECT_MAPPER;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class JacksonListConverter<T> implements AttributeConverter<List<T>> {
    
    private final Class<T> elementType;
    
    public JacksonListConverter(Class<T> elementType) {
        this.elementType = elementType;
    }
    
    @Override
    public AttributeValue transformFrom(List<T> input) {
        if (input == null || input.isEmpty()) {
            return AttributeValue.fromL(Collections.emptyList());
        }
        
        try {
            List<AttributeValue> attributeList = input.stream()
                .map(item -> {
                    // Convert POJO to Map<String, Object>
                    Map<String, Object> flatMap = OBJECT_MAPPER.convertValue(item, Map.class);
                    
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
                })
                .collect(Collectors.toList());
            
            return AttributeValue.fromL(attributeList);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize list of " + elementType.getSimpleName(), e);
        }
        
    }
    
    /**
     * Transforms the given {@link AttributeValue} representing a list into a {@link List} of type {@code T}.
     * The method handles two cases:
     * - A native DynamoDB list of maps.
     * - A JSON string representing a list.
     * If the input is null or invalid, an empty list is returned.
     *
     * @param input the {@link AttributeValue} to be transformed into a list of type {@code T}
     * @return a {@link List} of type {@code T}, deserialized from the given {@link AttributeValue}
     * @throws RuntimeException if deserialization fails for any reason
     */
    @Override
    public List<T> transformTo(AttributeValue input) {
        if (input == null) {
            return Collections.emptyList();
        }
        
        // Case 1: Native DynamoDB list of maps
        if (input.l() != null && !input.l().isEmpty()) {
            try {
                return input.l().stream()
                    .map(av -> {
                        Map<String, Object> flatMap = av.m().entrySet().stream()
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
                        return OBJECT_MAPPER.convertValue(flatMap, elementType);
                    })
                    .collect(Collectors.toList());
            } catch (Exception e) {
                throw new RuntimeException("Failed to deserialize native list of " + elementType.getSimpleName(), e);
            }
        }
        
        // Case 2: Fallback to a stringified JSON list
        String raw = input.s();
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptyList();
        }
        
        try {
            return OBJECT_MAPPER.readValue(raw,
                OBJECT_MAPPER.getTypeFactory().constructCollectionType(List.class, elementType));
        } catch (IOException e) {
            throw new RuntimeException("Failed to deserialize JSON list of " + elementType.getSimpleName(), e);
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
