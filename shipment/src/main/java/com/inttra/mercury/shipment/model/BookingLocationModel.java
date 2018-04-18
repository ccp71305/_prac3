package com.inttra.mercury.shipment.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.NoArgsConstructor;

/**
 *
 *
 */
@NoArgsConstructor
@DynamoDBDocument
public class BookingLocationModel {

    @DynamoDBAttribute(attributeName = "City Name")
    private String cityName;

    @DynamoDBAttribute(attributeName = "Country Name")
    private String countryName;

    @DynamoDBAttribute(attributeName = "Estimated Time")
    private String estimatedTime;

    @DynamoDBAttribute(attributeName = "Unloc Code")
    private String unlocCode;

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

    public String getEstimatedTime() {
        return estimatedTime;
    }

    public void setEstimatedTime(String estimatedTime) {
        this.estimatedTime = estimatedTime;
    }

    public String getUnlocCode() {
        return unlocCode;
    }

    public void setUnlocCode(String unlocCode) {
        this.unlocCode = unlocCode;
    }

}
