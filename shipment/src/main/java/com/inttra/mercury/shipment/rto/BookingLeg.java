package com.inttra.mercury.shipment.rto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;

/**
 * BookingLeg
 */
public class BookingLeg implements Serializable {

    @JsonProperty("sequenceNumber")
    private Integer sequenceNumber;

    @JsonProperty("transportName")
    private String transportName;

    @JsonProperty("lloydsNumber")
    private String lloydsNumber;

    @JsonProperty("conveyanceNumber")
    private String conveyanceNumber;

    @JsonProperty("stageType")
    private String stageType;

    @JsonProperty("mode")
    private String mode;

    @JsonProperty("means")
    private String means;

    @JsonProperty("departure")
    private BookingLocationDetail departure;

    @JsonProperty("arrival")
    private BookingLocationDetail arrival;

    public BookingLeg() {
    }

    public Integer getSequenceNumber() {
        return sequenceNumber;
    }

    public void setSequenceNumber(Integer sequenceNumber) {
        this.sequenceNumber = sequenceNumber;
    }

    public String getTransportName() {
        return transportName;
    }

    public void setTransportName(String transportName) {
        this.transportName = transportName;
    }

    public String getLloydsNumber() {
        return lloydsNumber;
    }

    public void setLloydsNumber(String lloydsNumber) {
        this.lloydsNumber = lloydsNumber;
    }

    public String getConveyanceNumber() {
        return conveyanceNumber;
    }

    public void setConveyanceNumber(String conveyanceNumber) {
        this.conveyanceNumber = conveyanceNumber;
    }

    public String getStageType() {
        return stageType;
    }

    public void setStageType(String stageType) {
        this.stageType = stageType;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getMeans() {
        return means;
    }

    public void setMeans(String means) {
        this.means = means;
    }

    public BookingLocationDetail getDeparture() {
        return departure;
    }

    public void setDeparture(BookingLocationDetail departure) {
        this.departure = departure;
    }

    public BookingLocationDetail getArrival() {
        return arrival;
    }

    public void setArrival(BookingLocationDetail arrival) {
        this.arrival = arrival;
    }

}
