package com.inttra.mercury.sso.oauth.model;

import com.inttra.mercury.sso.oauth.common.OAuthUtils;
import net.minidev.json.JSONObject;
import net.minidev.json.parser.ParseException;
import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

/**
 * Converter for OIDC metadata JSON objects.
 * <p>
 * Uses AWS SDK v2 AttributeConverter interface.
 * </p>
 */
public final class OIDCMetadataConverter implements AttributeConverter<JSONObject> {

    @Override
    public AttributeValue transformFrom(JSONObject jsonObject) {
        if (jsonObject == null) {
            return null;
        }
        final String jsonString = jsonObject.toJSONString();
        return AttributeValue.builder().s(jsonString).build();
    }

    @Override
    public JSONObject transformTo(AttributeValue attributeValue) {
        if (attributeValue == null || attributeValue.s() == null) {
            return null;
        }
        try {
            return OAuthUtils.getJsonParser().parse(attributeValue.s(), JSONObject.class);
        } catch (ParseException e) {
            return null;
        }
    }

    @Override
    public EnhancedType<JSONObject> type() {
        return EnhancedType.of(JSONObject.class);
    }

    @Override
    public AttributeValueType attributeValueType() {
        return AttributeValueType.S;
    }
}
