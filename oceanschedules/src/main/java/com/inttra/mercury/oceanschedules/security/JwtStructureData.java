package com.inttra.mercury.oceanschedules.security;

/**
 * This enum holds field values that can be populated inside a json web token
 *
 */
public enum JwtStructureData {

    JTI("UUID.class"),
    AUDIENCE("/inttra/mercury/api"),
    ISSUER("Inttra, Inc."),
    IAT("ZonedDateTime.class"),
    EXPIRY_TIME("ZonedDateTime.class"),
    INFO("encrypted_contents"),
    CLIENT_EXPIRATION_TIME_HOURS("24"),
    USER_EXPIRATION_TIME_HOURS("2");

    private final String attribute;

    private JwtStructureData(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}
