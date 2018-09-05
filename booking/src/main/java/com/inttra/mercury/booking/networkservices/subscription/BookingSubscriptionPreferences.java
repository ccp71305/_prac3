package com.inttra.mercury.booking.networkservices.subscription;

/**
 *
 */
public enum  BookingSubscriptionPreferences {
    CONVERTCONTAINERCODES("BK_ConvertContainerCodes");
    
    String code;
    
    BookingSubscriptionPreferences(String code) {
        this.code = code;
    }

    public String getCode(){
        return this.code;
    }
}
