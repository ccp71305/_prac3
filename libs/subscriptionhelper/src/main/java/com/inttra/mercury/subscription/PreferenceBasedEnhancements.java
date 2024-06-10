package com.inttra.mercury.subscription;

public enum PreferenceBasedEnhancements {

    CUSTOMS_BROKER("CustomsBroker"),
    BREAK_BULK("BreakBulk");

    String code;

    PreferenceBasedEnhancements(String code) {
        this.code = code;
    }

    public String getCode(){
        return this.code;
    }
}
