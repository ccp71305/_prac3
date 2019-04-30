package com.inttra.mercury.sefeed.util;

public class CSILocationVO {

    String cityUnCode;
    String locationType;
    String locationLiteral;
    String city;
    String country;
    String entityId;

    public String getEntityId() {

        return entityId;
    }

    public void setEntityId(String entityId) {

        this.entityId = entityId;
    }

    public String getCityUnCode() {
        return cityUnCode;
    }

    public void setCityUnCode(String cityUnCode) {
        this.cityUnCode = cityUnCode;
    }

    public String getLocationType() {
        return locationType;
    }

    public void setLocationType(String locationType) {
        this.locationType = locationType;
    }

    public String getLocationLiteral() {
        return locationLiteral;
    }

    public void setLocationLiteral(String locationLiteral) {
        this.locationLiteral = locationLiteral;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }
}
