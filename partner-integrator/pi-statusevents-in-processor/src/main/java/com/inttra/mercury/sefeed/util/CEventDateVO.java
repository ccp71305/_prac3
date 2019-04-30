package com.inttra.mercury.sefeed.util;

import java.io.Serializable;

public class CEventDateVO implements Serializable {

    /**
     *
     */
    private static final long serialVersionUID = 8895889206771155206L;

    /**
     * The event date format.
     */
    private String eventDateFormat;

    /**
     * The event date type.
     */
    private String eventDateType;

    /**
     * The event date value.
     */
    private String eventDateValue;

    /**
     * Gets the event date format.
     *
     * @return the event date format
     */
    public String getEventDateFormat() {
        return eventDateFormat;
    }

    /**
     * Sets the event date format.
     *
     * @param eventDateFormat the new event date format
     */
    public void setEventDateFormat(String eventDateFormat) {
        this.eventDateFormat = eventDateFormat;
    }

    /**
     * Gets the event date type.
     *
     * @return the event date type
     */
    public String getEventDateType() {
        return eventDateType;
    }

    /**
     * Sets the event date type.
     *
     * @param eventDateType the new event date type
     */
    public void setEventDateType(String eventDateType) {
        this.eventDateType = eventDateType;
    }

    /**
     * Gets the event date value.
     *
     * @return the event date value
     */
    public String getEventDateValue() {
        return eventDateValue;
    }

    /**
     * Sets the event date value.
     *
     * @param eventDateValue the new event date value
     */
    public void setEventDateValue(String eventDateValue) {
        this.eventDateValue = eventDateValue;
    }

}
