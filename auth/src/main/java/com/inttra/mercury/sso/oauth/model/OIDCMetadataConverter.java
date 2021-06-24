package com.inttra.mercury.sso.oauth.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.inttra.mercury.sso.oauth.common.OAuthUtils;
import net.minidev.json.JSONObject;
import net.minidev.json.parser.ParseException;

public class OIDCMetadataConverter implements DynamoDBTypeConverter<String, JSONObject> {


    /**
     * Turns an object of type T into an object of type S.
     *
     * @param object
     */
    @Override
    public String convert(JSONObject jsonObject) {
        if(jsonObject != null) {
            return jsonObject.toJSONString();
        }
        return null;
    }

    /**
     * Turns an object of type S into an object of type T.
     *
     * @param object
     */
    @Override
    public JSONObject unconvert(String object) {
        try {
            return OAuthUtils.getJsonParser().parse(object, JSONObject.class);
        } catch (ParseException e) {
            return null;
        }
    }


}
