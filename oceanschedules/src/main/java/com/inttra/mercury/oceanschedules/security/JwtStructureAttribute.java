package com.inttra.mercury.oceanschedules.security;

/**
 * This enum contains required attributes that define the structure of a json
 * web token
 *
 */
public enum JwtStructureAttribute {

    JTI("jti"),
    AUDIENCE("aud"),
    ISSUER("iss"),
    IAT("iat"),
    EXPIRY_TIME("exp"),
    INFO("info");

    private final String attribute;

    private JwtStructureAttribute(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}
