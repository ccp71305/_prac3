package com.inttra.mercury.shipment.rto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;

/**
 * SiLocationDetail object capturing location data in an INTTRA shipping instruction
 */
public class SiLocationDetail implements Serializable {

    @JsonProperty("unlocode")
    private String unlocode;

    @JsonProperty("cityName")
    private String cityName;

    @JsonProperty("countryName")
    private String countryName;

    @JsonProperty("designation")
    private String designation;

    public SiLocationDetail() {
    }

    public String getUnlocode() {
        return unlocode;
    }

    public void setUnlocode(String unlocode) {
        this.unlocode = unlocode;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public String getCountryName() {
        return countryName;
    }

    public void setCountryName(String countryName) {
        this.countryName = countryName;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

}
