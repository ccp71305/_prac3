package com.inttra.mercury.visibility.common.model.containerEvent.converters;

import java.util.HashMap;
import java.util.Map;

public enum StatusEventEnvelopeCode {
    EDIFACT("EDIFACT"),
    X12("X12"),
    XML("XML"),
    FF("FF");

    private static final Map<String, StatusEventEnvelopeCode> ENVELOPE_LOOKUP = new HashMap<>();

    static {
        for (StatusEventEnvelopeCode statusEventEnvelopeCode : values()) {
            ENVELOPE_LOOKUP.put(statusEventEnvelopeCode.envelopeCode, statusEventEnvelopeCode);
        }
    }

    private final String envelopeCode;

    StatusEventEnvelopeCode(String format) {
        this.envelopeCode = format;
    }

    public static StatusEventEnvelopeCode getByEnvelopeCode(String envelopeCode) {
        return ENVELOPE_LOOKUP.get(envelopeCode);
    }
}
