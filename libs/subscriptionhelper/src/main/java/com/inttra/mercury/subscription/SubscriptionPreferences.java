package com.inttra.mercury.subscription;

/**
 *
 */
public enum SubscriptionPreferences {
    CONVERTCONTAINERCODES("BK_ConvertContainerCodes");

    String code;

    SubscriptionPreferences(String code) {
        this.code = code;
    }

    public String getCode(){
        return this.code;
    }
}
