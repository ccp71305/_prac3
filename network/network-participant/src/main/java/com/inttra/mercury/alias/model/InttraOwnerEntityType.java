package com.inttra.mercury.alias.model;

public enum InttraOwnerEntityType {

    Organization(2);

    private int code;

    InttraOwnerEntityType(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }
}
