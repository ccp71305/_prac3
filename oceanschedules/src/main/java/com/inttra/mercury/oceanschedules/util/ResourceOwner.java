package com.inttra.mercury.oceanschedules.util;


/**
 * holds api resource owner name values
 *
 */
public enum ResourceOwner {
    
    INTTRA("inttra"),
    HAMBURG_SUD("hamburg_sud"),
    TEST_CARRIER("11");
    
    private final String owner;

    private ResourceOwner(String owner) {
        this.owner = owner;
    }

    public String getOwner() {
        return owner;
    }
}
