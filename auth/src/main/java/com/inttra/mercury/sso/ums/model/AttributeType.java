package com.inttra.mercury.sso.ums.model;

import java.util.Arrays;

public enum AttributeType {

    PrimaryCompany("primaryCompany"),
    SecondaryConpany ("secondaryCompany"),
    Role("role");

    private String idValue;
    private AttributeType(String idValue) {
        this.idValue = idValue;
    }

    public static AttributeType getAttributeTypeFromString(String idValue) {
        return Arrays.stream(AttributeType.values()).filter(en -> en.idValue.equals(idValue)).findFirst().orElse(null);
    }
}
