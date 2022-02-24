package com.inttra.mercury.alias.model;

/**
 * The Enum AliasType.
 */
public enum AliasType {

    Geography(2),
    GeographyUIAlias(4);

    private int code;

    AliasType(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }
}

