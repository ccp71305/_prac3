package com.inttra.mercury.optionalvalidations.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.inttra.mercury.util.JsonSupport;

import java.util.List;
import java.util.stream.Collectors;

public class ListOfPartyRoleConverter implements DynamoDBTypeConverter<String, List<PartyRole>> {

    @Override
    public String convert(List<PartyRole> object) {
        return JsonSupport.toJson(object);
    }

    @Override
    public List<PartyRole> unconvert(String object) {
        List<String> ss =  JsonSupport.fromJson(object, List.class);
        return ss.stream()
                .map(x -> PartyRole.valueOf(x))
                .collect(Collectors.toList());
    }


}
