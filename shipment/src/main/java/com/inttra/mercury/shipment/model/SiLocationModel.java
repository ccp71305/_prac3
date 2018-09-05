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
public class SiLocationModel {

    @DynamoDBAttribute(attributeName = "cityName")
    private String cityName;

    @DynamoDBAttribute(attributeName = "countryName")
    private String countryName;

    @DynamoDBAttribute(attributeName = "unlocCode")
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

    public String getUnlocCode() {
        return unlocCode;
    }

    public void setUnlocCode(String unlocCode) {
        this.unlocCode = unlocCode;
    }

}
