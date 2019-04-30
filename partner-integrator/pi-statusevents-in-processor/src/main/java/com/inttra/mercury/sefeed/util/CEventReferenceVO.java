package com.inttra.mercury.sefeed.util;

import java.io.Serializable;

/**
 * The Class CEventReferenceVO.
 */
public class CEventReferenceVO implements Serializable {

    /**
     * The Constant serialVersionUID.
     */
    private static final long serialVersionUID = -8807468345312380242L;

    /**
     * The event reference type.
     */
    private String eventReferenceType;

    /**
     * The event reference value.
     */
    private String eventReferenceValue;

    /**
     * Gets the event reference type.
     *
     * @return the event reference type
     */
    public String getEventReferenceType() {
        return eventReferenceType;
    }

    /**
     * Sets the event reference type.
     *
     * @param eventReferenceType the new event reference type
     */
    public void setEventReferenceType(String eventReferenceType) {
        this.eventReferenceType = eventReferenceType;
    }

    /**
     * Gets the event reference value.
     *
     * @return the event reference value
     */
    public String getEventReferenceValue() {
        return eventReferenceValue;
    }

    /**
     * Sets the event reference value.
     *
     * @param eventReferenceValue the new event reference value
     */
    public void setEventReferenceValue(String eventReferenceValue) {
        this.eventReferenceValue = eventReferenceValue;
    }
}
