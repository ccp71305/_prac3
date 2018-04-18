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
public class BookingLegModel {

    @DynamoDBAttribute(attributeName = "Sequence Number")
    private String sequenceNumber;

    @DynamoDBAttribute(attributeName = "Conveyance Reference Number")
    private String converyanceReferenceNumber;

    @DynamoDBAttribute(attributeName = "Lloyds Number")
    private String lloydsNumber;

    @DynamoDBAttribute(attributeName = "Means")
    private String means;

    @DynamoDBAttribute(attributeName = "Mode")
    private String mode;

    @DynamoDBAttribute(attributeName = "Stage Type")
    private String stageType;

    @DynamoDBAttribute(attributeName = "Transport Type")
    private String transportType;

    @DynamoDBAttribute(attributeName = "Departure")
    private BookingLocationModel departure;

    @DynamoDBAttribute(attributeName = "Arrival")
    private BookingLocationModel arrival;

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

    public String getMeans() {
        return means;
    }

    public void setMeans(String means) {
        this.means = means;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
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

    public BookingLocationModel getDeparture() {
        return departure;
    }

    public void setDeparture(BookingLocationModel departure) {
        this.departure = departure;
    }

    public BookingLocationModel getArrival() {
        return arrival;
    }

    public void setArrival(BookingLocationModel arrival) {
        this.arrival = arrival;
    }

}
