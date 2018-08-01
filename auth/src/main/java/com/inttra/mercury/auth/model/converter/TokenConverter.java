package com.inttra.mercury.auth.model.converter;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.introspect.JacksonAnnotationIntrospector;
import com.fasterxml.jackson.databind.util.NameTransformer;
import com.inttra.mercury.auth.model.Token;

public class TokenConverter implements DynamoDBTypeConverter<String, Token> {
    private static final ObjectMapper om = new ObjectMapper();

    @Override
    public Token unconvert(String s) {
        try {
            return om.readValue(s, Token.class);
        }
        catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }

    @Override
    public String convert(Token token) {
        try {
            return om.writeValueAsString(token);
        }
        catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }
}

