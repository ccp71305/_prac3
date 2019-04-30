package com.inttra.mercury.sefeed.util;

import java.io.Serializable;

public class CLocationDateVO implements Serializable {
    /**
     * The Constant serialVersionUID.
     */
    private static final long serialVersionUID = 1L;

    /**
     * The Location dates format.
     */
    private String locationDateFormat;

    /**
     * The Location dates type.
     */
    private String locationDateType;

    /**
     * The Location dates value.
     */
    private String locationDateValue;

    /**
     * Gets the location dates format.
     *
     * @return the location dates format
     */
    public String getLocationDateFormat() {
        return locationDateFormat;
    }

    /**
     * Sets the location dates format.
     *
     * @param locationDatesFormat the new location dates format
     */
    public void setLocationDateFormat(String locationDatesFormat) {
        this.locationDateFormat = locationDatesFormat;
    }

    /**
     * Gets the location dates type.
     *
     * @return the location dates type
     */
    public String getLocationDateType() {
        return locationDateType;
    }

    /**
     * Sets the location dates type.
     *
     * @param locationDatesType the new location dates type
     */
    public void setLocationDateType(String locationDatesType) {
        this.locationDateType = locationDatesType;
    }

    /**
     * Gets the location dates value.
     *
     * @return the location dates value
     */
    public String getLocationDateValue() {
        return locationDateValue;
    }

    /**
     * Sets the location dates value.
     *
     * @param locationDatesValue the new location dates value
     */
    public void setLocationDateValue(String locationDatesValue) {
        this.locationDateValue = locationDatesValue;
    }
}
