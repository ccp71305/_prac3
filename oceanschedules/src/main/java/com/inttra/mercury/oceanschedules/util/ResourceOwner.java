package com.inttra.mercury.oceanschedules.util;


/**
 *
 *
 */
public enum ResourceOwner {
    
    INTTRA("inttra");
    
    private final String owner;

    private ResourceOwner(String owner) {
        this.owner = owner;
    }

    public String getOwner() {
        return owner;
    }
}
