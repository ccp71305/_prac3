
package com.inttra.mercury.registration.model;

import javax.xml.bind.annotation.XmlEnumValue;

public enum ResponseStatusValue {

    @XmlEnumValue("ProcessingCompleted")
    PROCESSING_COMPLETED("ProcessingCompleted"),
    @XmlEnumValue("ProcessingFailed")
    PROCESSING_FAILED("ProcessingFailed"),
    @XmlEnumValue("ProcessingPending")
    PROCESSING_PENDING("ProcessingPending");
    private final String value;

    ResponseStatusValue(String v) {
        value = v;
    }

    public String value() {
        return value;
    }

    public static ResponseStatusValue fromValue(String v) {
        for (ResponseStatusValue c: ResponseStatusValue.values()) {
            if (c.value.equals(v)) {
                return c;
            }
        }
        throw new IllegalArgumentException(v);
    }

}
