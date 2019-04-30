package com.inttra.mercury.sefeed.util;

import java.io.Serializable;
import java.util.Map;

/**
 * The Class CLocationDetailsVO.
 */
public class CLocationDetailsVO implements Serializable {

    /**
     * The Constant serialVersionUID.
     */
    private static final long serialVersionUID = 1L;

    /**
     * The location type.
     */
    private String locationType;

    /**
     * The location identifier type.
     */
    private String locationIdentifierType;

    /**
     * The location identifier value.
     */
    private String locationIdentifierValue;

    /**
     * The city.
     */
    private String city;

    /**
     * The country.
     */
    private String country;

    /**
     * The location system literal.
     */
    private String locationSystemLiteral;

    /**
     * The location dates.
     */
    private Map<String, CLocationDateVO> locationDates;

    /**
     * The location date.
     */
    private CLocationDateVO locationDate;

    /**
     * Gets the location type.
     *
     * @return the location type
     */
    public String getLocationType() {
        return locationType;
    }

    /**
     * Sets the location type.
     *
     * @param locationType the new location type
     */
    public void setLocationType(String locationType) {
        this.locationType = locationType;
    }

    /**
     * Gets the location identifier type.
     *
     * @return the location identifier type
     */
    public String getLocationIdentifierType() {
        return locationIdentifierType;
    }

    /**
     * Sets the location identifier type.
     *
     * @param locationIdentifierType the new location identifier type
     */
    public void setLocationIdentifierType(String locationIdentifierType) {
        this.locationIdentifierType = locationIdentifierType;
    }

    /**
     * Gets the location identifier value.
     *
     * @return the location identifier value
     */
    public String getLocationIdentifierValue() {
        return locationIdentifierValue;
    }

    /**
     * Sets the location identifier value.
     *
     * @param locationIdentifierValue the new location identifier value
     */
    public void setLocationIdentifierValue(String locationIdentifierValue) {
        this.locationIdentifierValue = locationIdentifierValue;
    }

    /**
     * Gets the city.
     *
     * @return the city
     */
    public String getCity() {
        return city;
    }

    /**
     * Sets the city.
     *
     * @param city the new city
     */
    public void setCity(String city) {
        this.city = city;
    }

    /**
     * Gets the country.
     *
     * @return the country
     */
    public String getCountry() {
        return country;
    }

    /**
     * Sets the country.
     *
     * @param country the new country
     */
    public void setCountry(String country) {
        this.country = country;
    }

    /**
     * Gets the location system literal.
     *
     * @return the location system literal
     */
    public String getLocationSystemLiteral() {
        return locationSystemLiteral;
    }

    /**
     * Sets the location system literal.
     *
     * @param locationSystemLiteral the new location system literal
     */
    public void setLocationSystemLiteral(String locationSystemLiteral) {
        this.locationSystemLiteral = locationSystemLiteral;
    }

    /**
     * Gets the location dates.
     *
     * @return the location dates
     */
    public Map<String, CLocationDateVO> getLocationDates() {
        return locationDates;
    }

    /**
     * Sets the location dates.
     *
     * @param locationDates the location dates
     */
    public void setLocationDates(Map<String, CLocationDateVO> locationDates) {
        this.locationDates = locationDates;
    }

    public CLocationDateVO getLocationDate() {
        return locationDate;
    }

    public void setLocationDate(CLocationDateVO locationDate) {
        this.locationDate = locationDate;
    }
}