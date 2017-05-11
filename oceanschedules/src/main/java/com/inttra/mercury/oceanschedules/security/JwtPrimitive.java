package com.inttra.mercury.oceanschedules.security;

/**
 * This enum contains attribute names for inttra defined jwt data that is
 * specific to a user
 *
 */
public enum JwtPrimitive {

    PRINCIPAL_ID("principalId"),
    ACCESS_LEVEL("access"),
    TOKEN_TYPE("tokenType");

    private final String attribute;

    private JwtPrimitive(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}
