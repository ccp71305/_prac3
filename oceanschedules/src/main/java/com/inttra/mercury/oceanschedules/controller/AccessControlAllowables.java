package com.inttra.mercury.oceanschedules.controller;

/**
 * holds all http request access control header parameters
 *
 */
public enum AccessControlAllowables {

    PREFLIGHT_REQUEST_METHOD("OPTIONS"),
    ALLOW_ORIGIN("Access-Control-Allow-Origin"),
    ALLOW_HEADERS("Access-Control-Allow-Headers"),
    ALLOW_HEADERS_VALUE("Origin, Content-type, Accept, Accept-Languages, Authorization, x-App-Authorization"),
    ALLOW_CREDENTIALS("Access-Control-Allow-Credentials"),
    ALLOW_CREDENTIALS_VALUE("true"),
    ALLOW_METHODS("Access-Control-Allow-Methods"),
    ALLOW_METHODS_VALUE("GET, POST, PUT, DELETE, OPTIONS, HEAD");

    private final String allowable;

    private AccessControlAllowables(String allowable) {
        this.allowable = allowable;
    }

    public String getAllowable() {
        return allowable;
    }
}
