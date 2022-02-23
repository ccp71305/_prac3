package com.inttra.mercury.alias.model;


public enum AliasType {

    Company(1),
    CompanyUIAlias(3);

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

