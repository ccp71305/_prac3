package com.inttra.mercury.shipment.rto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.Date;

/**
 * BookingLocationDetail
 */
public class BookingLocationDetail implements Serializable {

    @JsonProperty("unlocode")
    private String unlocode;

    @JsonProperty("cityName")
    private String cityName;

    @JsonProperty("countryName")
    private String countryName;

    @JsonProperty("estimatedTime")
    private Date estimatedTime;

    @JsonProperty("designation")
    private String designation;

    public BookingLocationDetail() {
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

    public Date getEstimatedTime() {
        return estimatedTime;
    }

    public void setEstimatedTime(Date estimatedTime) {
        this.estimatedTime = estimatedTime;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

}
