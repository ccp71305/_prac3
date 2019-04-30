package com.inttra.mercury.sefeed.util;

public class CSIContainerVO {
    String cityUnCode;
    String locationLiteral;
    String cityName;
    String countryGeoId;
    String entityId;


    public String getEntityId() {

        return entityId;
    }

    public void setEntityId(String entityId) {

        this.entityId = entityId;
    }

    /**
     * @return the cityUnCode
     */
    public String getCityUnCode() {
        return cityUnCode;
    }

    /**
     * @param cityUnCode the cityUnCode to set
     */
    public void setCityUnCode(String cityUnCode) {
        this.cityUnCode = cityUnCode;
    }

    /**
     * @return the locationLiteral
     */
    public String getLocationLiteral() {
        return locationLiteral;
    }

    /**
     * @param locationLiteral the locationLiteral to set
     */
    public void setLocationLiteral(String locationLiteral) {
        this.locationLiteral = locationLiteral;
    }

    /**
     * @return the countryGeoId
     */
    public String getCountryGeoId() {
        return countryGeoId;
    }

    /**
     * @param countryGeoId the countryGeoId to set
     */
    public void setCountryGeoId(String countryGeoId) {
        this.countryGeoId = countryGeoId;
    }


    /**
     * @return the cityName
     */
    public String getCityName() {

        return cityName;
    }


    /**
     * @param cityName the cityName to set
     */
    public void setCityName(String cityName) {

        this.cityName = cityName;
    }

}
