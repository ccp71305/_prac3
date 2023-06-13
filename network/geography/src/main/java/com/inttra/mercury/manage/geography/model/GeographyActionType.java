package com.inttra.mercury.manage.geography.model;

public enum GeographyActionType {

    EXPORT("Export"),
    ADD("Add"),
    UPDATE("Update"),
    DELETE("Delete");

    private final String attribute;

    private GeographyActionType(String attribute) { this.attribute = attribute; }

    public String getAttribute() { return attribute; }
}
