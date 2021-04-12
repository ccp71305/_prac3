package com.inttra.mercury.visibility.common.model;

public enum EventClassifierCode {
    ACT, EST;

    private static final String MUTUAL_DEFINED_CODE = "ZZ";
    private static final String ESTIMATED_ARRIVAL_CODE = "ZZ";

    public static EventClassifierCode fromEventTypeCode(String eventTypeCode) {
        return (MUTUAL_DEFINED_CODE.equals(eventTypeCode) || (ESTIMATED_ARRIVAL_CODE).equals(eventTypeCode)) ? EST : ACT;
    }
}
