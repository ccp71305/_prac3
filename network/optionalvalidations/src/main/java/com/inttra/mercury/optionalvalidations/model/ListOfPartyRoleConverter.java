package com.inttra.mercury.optionalvalidations.model;

import com.inttra.mercury.util.JsonSupport;
import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.List;
import java.util.stream.Collectors;

public final class ListOfPartyRoleConverter implements AttributeConverter<List<PartyRole>> {

    @Override
    public AttributeValue transformFrom(List<PartyRole> input) {
        return AttributeValue.builder().s(JsonSupport.toJson(input)).build();
    }

    @Override
    public List<PartyRole> transformTo(AttributeValue input) {
        List<String> ss = JsonSupport.fromJson(input.s(), List.class);
        return ss.stream()
                .map(PartyRole::valueOf)
                .collect(Collectors.toList());
    }

    @Override
    public EnhancedType<List<PartyRole>> type() {
        return EnhancedType.listOf(PartyRole.class);
    }

    @Override
    public AttributeValueType attributeValueType() {
        return AttributeValueType.S;
    }
}
