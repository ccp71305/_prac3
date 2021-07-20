package com.inttra.mercury.sso.oauth.common;

import com.google.common.base.Strings;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.nimbusds.oauth2.sdk.GeneralException;
import com.nimbusds.oauth2.sdk.id.Issuer;
import com.nimbusds.openid.connect.sdk.op.OIDCProviderMetadata;
import com.nimbusds.openid.connect.sdk.rp.OIDCClientInformation;
import net.minidev.json.JSONObject;
import net.minidev.json.parser.JSONParser;

import javax.servlet.http.Cookie;
import java.io.IOException;
import java.util.UUID;

import static com.inttra.mercury.sso.oauth.common.Constants.COOKIE_DOMAIN;
import static com.inttra.mercury.sso.oauth.common.Constants.COOKIE_EXPIRY_IN_SECONDS;
import static com.inttra.mercury.sso.oauth.common.Constants.COOKIE_NAME_TOKEN;
import static com.inttra.mercury.sso.oauth.common.Constants.COOKIE_PATH;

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

    public static OIDCProviderMetadata getProviderMetadata(OAuthMetadata oAuthMetadata) throws GeneralException, IOException {
        OIDCProviderMetadata providerMetadata = null;
        if(oAuthMetadata.getIsDynamic()) {
            providerMetadata = OIDCProviderMetadata.resolve(new Issuer(oAuthMetadata.getId()));
        }
        else {
            providerMetadata = parseOIDCProviderMetadata(oAuthMetadata.getOidcMetadata());
            if(providerMetadata == null) {
                throw new IllegalArgumentException("Invalid metadata: Stored metadata is not of type OIDCProviderMetadata. Issuer: " + oAuthMetadata.getId());
            }
        }
        return providerMetadata;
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

    public static Cookie getTokenCookie(String tokenString) {
        Cookie cookie = new Cookie(COOKIE_NAME_TOKEN, tokenString);
        cookie.setDomain(COOKIE_DOMAIN);
        cookie.setPath(COOKIE_PATH);
        cookie.setMaxAge(COOKIE_EXPIRY_IN_SECONDS);
        return cookie;
    }
}
