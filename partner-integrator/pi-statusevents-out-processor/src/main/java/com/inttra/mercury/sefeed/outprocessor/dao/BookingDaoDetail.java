package com.inttra.mercury.sefeed.outprocessor.dao;

import lombok.Setter;

public class BookingDaoDetail {

    @Setter
    private String environmentPrefix;

    public String getEnvironmentPrefix() {
        return environmentPrefix + "_booking";
    }
}
