package com.inttra.mercury.resources.util;

/**
 * enum holding http headers
 * 
 */
public enum HttpHeaderEnum {

    X_APP_AUTHORIZATION("x-App-Authorization"),
    AUTHORIZATION("Authorization"),
    ORIGIN("Origin"),
    ACCEPT_LANGUAGE("Accept-Language"),
    ACCEPT("Accept"),
    CONTENT_TYPE("Content-Type"),
    
    DATA_TYPE_VALUE_JSON("application/json"),
    
    OAUTH_TYPE_ID("oauth"),
    BEARER_TYPE_ID("bearer");

    private final String attribute;

    private HttpHeaderEnum(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
} 
    

