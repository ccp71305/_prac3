package com.inttra.mercury.sso.oauth.common;

import com.google.common.base.Strings;
import com.nimbusds.openid.connect.sdk.op.OIDCProviderMetadata;
import com.nimbusds.openid.connect.sdk.rp.OIDCClientInformation;
import net.minidev.json.JSONObject;
import net.minidev.json.parser.JSONParser;

import java.util.UUID;

public class OAuthUtils {

    private static final JSONParser jsonParser = new JSONParser(JSONParser.USE_HI_PRECISION_FLOAT | JSONParser.ACCEPT_TAILLING_SPACE);

    public static OIDCProviderMetadata parseOIDCProviderMetadata(JSONObject jsonObject) {
        try {
            return OIDCProviderMetadata.parse(jsonObject);
        } catch (com.nimbusds.oauth2.sdk.ParseException e) {
            return null;
        }
    }

    public static OIDCClientInformation parseOIDCClientInformation(JSONObject jsonObject) {
        try {
            return OIDCClientInformation.parse(jsonObject);
        } catch (com.nimbusds.oauth2.sdk.ParseException e) {
            return null;
        }
    }

    public static boolean isProviderMetadata(JSONObject jsonObject) {
        return parseOIDCProviderMetadata(jsonObject) != null;
    }

    public static boolean isClientInformation(JSONObject jsonObject) {
        return parseOIDCClientInformation(jsonObject) != null;
    }

    public static JSONParser getJsonParser() {
        return jsonParser;
    }

    public static boolean isEmptyString(String str) {
        return Strings.isNullOrEmpty(str) || Strings.isNullOrEmpty(str.trim());
    }

    public static String getRandomString() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
