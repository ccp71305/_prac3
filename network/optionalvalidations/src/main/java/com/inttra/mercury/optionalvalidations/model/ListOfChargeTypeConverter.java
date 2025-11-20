package com.inttra.mercury.optionalvalidations.model;

import com.inttra.mercury.util.JsonSupport;
import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Converter for List of ChargeType to/from DynamoDB attribute.
 * Uses AWS SDK 2.x Enhanced Client AttributeConverter interface.
 */
public final class ListOfChargeTypeConverter implements AttributeConverter<List<ChargeType>> {

    @Override
    public AttributeValue transformFrom(List<ChargeType> input) {
        if (input == null) {
            return AttributeValue.builder().nul(true).build();
        }
        return AttributeValue.builder().s(JsonSupport.toJson(input)).build();
    }

    @Override
    public List<ChargeType> transformTo(AttributeValue input) {
        if (input == null || input.nul() != null && input.nul()) {
            return null;
        }
        List<String> stringList = JsonSupport.fromJson(input.s(), List.class);
        return stringList.stream()
                .map(ChargeType::valueOf)
                .collect(Collectors.toList());
    }

    @Override
    public EnhancedType<List<ChargeType>> type() {
        return EnhancedType.listOf(ChargeType.class);
    }

    @Override
    public AttributeValueType attributeValueType() {
        return AttributeValueType.S;
    }
}
