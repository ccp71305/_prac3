package com.inttra.mercury.visibility.model;

public enum EventClassifierCode {
    ACT, EST;

    public static EventClassifierCode fromEventTypeCode(String eventTypeCode) {
        if ("ZZ".equals(eventTypeCode) || ("E").equals(eventTypeCode)) {
            return EST;
        } else {
            return ACT;
        }
    }
}
