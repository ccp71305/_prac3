package com.inttra.mercury.booking.dynamodb;

public interface Versioned {
    
    Integer getVersion();

    void setVersion(Integer version);
}
