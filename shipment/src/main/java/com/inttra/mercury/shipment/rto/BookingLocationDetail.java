package com.inttra.mercury.shipment.rto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.time.ZonedDateTime;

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
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private ZonedDateTime estimatedTime;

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

    public ZonedDateTime getEstimatedTime() {
        return estimatedTime;
    }

    public void setEstimatedTime(ZonedDateTime estimatedTime) {
        this.estimatedTime = estimatedTime;
    }

}
