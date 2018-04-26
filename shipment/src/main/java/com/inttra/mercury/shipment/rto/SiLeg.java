package com.inttra.mercury.shipment.rto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;

/**
 * SiLeg
 */
public class SiLeg implements Serializable {

    @JsonProperty("transportName")
    private String transportName;

    @JsonProperty("lloydsNumber")
    private String lloydsNumber;

    @JsonProperty("conveyanceNumber")
    private String conveyanceNumber;

    @JsonProperty("departure")
    private SiLocationDetail departure;

    @JsonProperty("arrival")
    private SiLocationDetail arrival;

    public SiLeg() {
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

    public SiLocationDetail getDeparture() {
        return departure;
    }

    public void setDeparture(SiLocationDetail departure) {
        this.departure = departure;
    }

    public SiLocationDetail getArrival() {
        return arrival;
    }

    public void setArrival(SiLocationDetail arrival) {
        this.arrival = arrival;
    }

    @Override
    public String toString() {
        return "SiLeg{" + "transportName=" + transportName + ", lloydsNumber=" + lloydsNumber + ", conveyanceNumber=" + conveyanceNumber + ", departure=" +
                departure + ", arrival=" + arrival + '}';
    }

}
