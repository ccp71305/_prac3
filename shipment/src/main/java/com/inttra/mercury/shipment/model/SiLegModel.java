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
public class SiLegModel {

    @DynamoDBAttribute(attributeName = "conveyanceReferenceNumber")
    private String conveyanceReferenceNumber;

    @DynamoDBAttribute(attributeName = "lloydsNumber")
    private String lloydsNumber;

    @DynamoDBAttribute(attributeName = "transportName")
    private String transportName;

    @DynamoDBAttribute(attributeName = "departure")
    private SiLocationModel departure;

    @DynamoDBAttribute(attributeName = "arrival")
    private SiLocationModel arrival;

    public String getConveyanceReferenceNumber() {
        return conveyanceReferenceNumber;
    }

    public void setConveyanceReferenceNumber(String conveyanceReferenceNumber) {
        this.conveyanceReferenceNumber = conveyanceReferenceNumber;
    }

    public String getLloydsNumber() {
        return lloydsNumber;
    }

    public void setLloydsNumber(String lloydsNumber) {
        this.lloydsNumber = lloydsNumber;
    }

    public String getTransportName() {
        return transportName;
    }

    public void setTransportName(String transportName) {
        this.transportName = transportName;
    }

    public SiLocationModel getDeparture() {
        return departure;
    }

    public void setDeparture(SiLocationModel departure) {
        this.departure = departure;
    }

    public SiLocationModel getArrival() {
        return arrival;
    }

    public void setArrival(SiLocationModel arrival) {
        this.arrival = arrival;
    }

}
