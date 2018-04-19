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

    @DynamoDBAttribute(attributeName = "sequenceNumber")
    private String sequenceNumber;

    @DynamoDBAttribute(attributeName = "conveyanceReferenceNumber")
    private String converyanceReferenceNumber;

    @DynamoDBAttribute(attributeName = "lloydsNumber")
    private String lloydsNumber;

    @DynamoDBAttribute(attributeName = "stageType")
    private String stageType;

    @DynamoDBAttribute(attributeName = "transportType")
    private String transportType;

    @DynamoDBAttribute(attributeName = "departure")
    private SiLocationModel departure;

    @DynamoDBAttribute(attributeName = "arrival")
    private SiLocationModel arrival;

    public String getSequenceNumber() {
        return sequenceNumber;
    }

    public void setSequenceNumber(String sequenceNumber) {
        this.sequenceNumber = sequenceNumber;
    }

    public String getConveryanceReferenceNumber() {
        return converyanceReferenceNumber;
    }

    public void setConveryanceReferenceNumber(String converyanceReferenceNumber) {
        this.converyanceReferenceNumber = converyanceReferenceNumber;
    }

    public String getLloydsNumber() {
        return lloydsNumber;
    }

    public void setLloydsNumber(String lloydsNumber) {
        this.lloydsNumber = lloydsNumber;
    }

    public String getStageType() {
        return stageType;
    }

    public void setStageType(String stageType) {
        this.stageType = stageType;
    }

    public String getTransportType() {
        return transportType;
    }

    public void setTransportType(String transportType) {
        this.transportType = transportType;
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
