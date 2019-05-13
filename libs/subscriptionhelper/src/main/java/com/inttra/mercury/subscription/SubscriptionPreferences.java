package com.inttra.mercury.subscription;

/**
 *
 */
public enum SubscriptionPreferences {
    CONVERTCONTAINERCODES("BK_ConvertContainerCodes"),
    CONCATENATE_HDR_PARTYNAME("BK_ConcatenateHeaderPartyName");

    String code;

    SubscriptionPreferences(String code) {
        this.code = code;
    }

    public String getCode(){
        return this.code;
    }
}
