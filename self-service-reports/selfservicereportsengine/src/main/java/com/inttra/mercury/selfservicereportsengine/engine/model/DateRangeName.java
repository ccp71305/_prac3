package com.inttra.mercury.selfservicereportsengine.engine.model;

import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;

public enum DateRangeName {

    StartToEnd(Parameter.START_DATE, Parameter.END_DATE),
    BookingCreation(Parameter.BOOKING_CREATION_FROM_DATE, Parameter.BOOKING_CREATION_TO_DATE),
    SiCreation(Parameter.BOOKING_CREATION_FROM_DATE, Parameter.BOOKING_CREATION_TO_DATE),
    OceanStartDate(Parameter.P_FROM_OCEAN_START_DATE, Parameter.P_TO_OCEAN_START_DATE);

    private String startName;
    private String endName;

    private DateRangeName(String startName, String endName) {
        this.startName = startName;
        this.endName = endName;
    }

    public String getStartName() {
        return this.startName;
    }

    public String getEndName() {
        return this.endName;
    }
}
