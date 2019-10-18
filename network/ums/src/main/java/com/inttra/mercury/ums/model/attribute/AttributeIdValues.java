package com.inttra.mercury.ums.model.attribute;

import lombok.Getter;

import java.util.Arrays;

public enum AttributeIdValues {

    PrimaryCompany("primaryCompany"),
    SecondaryCompany("secondaryCompany"),
    Role("role");

    @Getter
    private String idValue;
    private AttributeIdValues(String idValue) {
        this.idValue = idValue;
    }

    public static AttributeIdValues getAttributeTypeFromString(String idValue) {
        return Arrays.stream(AttributeIdValues.values()).filter(en -> en.idValue.equals(idValue)).findFirst().orElse(null);
    }
}
