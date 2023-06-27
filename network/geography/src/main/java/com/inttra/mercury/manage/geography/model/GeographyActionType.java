package com.inttra.mercury.manage.geography.model;

import com.google.common.base.Strings;

import java.util.Arrays;

public enum GeographyActionType {

    EXPORT("Export"),
    ADD("Add"),
    UPDATE("Update"),
    DELETE("Delete");

    private final String attribute;

    private GeographyActionType(String attribute) { this.attribute = attribute; }

    public String getAttribute() { return attribute; }

    public static GeographyActionType fromAttribute(String value) {
        if(!Strings.isNullOrEmpty(value)) {
            return Arrays.stream(GeographyActionType.values()).filter(action -> value.equalsIgnoreCase(action.getAttribute())).findFirst().orElse(null);
        }
        return null;
    }
}
