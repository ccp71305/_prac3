package com.inttra.mercury.alias.model;


public enum LocationAliasType {

    Geography(2),
    GeographyUIAlias(4);

    private int code;

    LocationAliasType(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }
}

