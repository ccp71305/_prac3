package com.inttra.mercury.sso.saml.model;

import org.opensaml.xml.util.Base64;
import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * Converter for entity descriptor metadata using Base64 encoding.
 * <p>
 * Uses AWS SDK v2 AttributeConverter interface.
 * </p>
 */
public final class EntityDescriptorConverter implements AttributeConverter<String> {

    private static final Charset UTF_CHARSET = StandardCharsets.UTF_8;

    @Override
    public AttributeValue transformFrom(String object) {
        if (object == null) {
            return null;
        }
        final String encoded = Base64.encodeBytes(object.getBytes(UTF_CHARSET));
        return AttributeValue.builder().s(encoded).build();
    }

    @Override
    public String transformTo(AttributeValue attributeValue) {
        if (attributeValue == null || attributeValue.s() == null) {
            return null;
        }
        return new String(Base64.decode(attributeValue.s()), UTF_CHARSET);
    }

    @Override
    public EnhancedType<String> type() {
        return EnhancedType.of(String.class);
    }

    @Override
    public AttributeValueType attributeValueType() {
        return AttributeValueType.S;
    }
}
