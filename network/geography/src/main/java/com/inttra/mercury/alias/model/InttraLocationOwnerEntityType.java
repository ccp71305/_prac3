package com.inttra.mercury.alias.model;

public enum InttraLocationOwnerEntityType {

    Organization(2);

    private int code;

    InttraLocationOwnerEntityType(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }
}
