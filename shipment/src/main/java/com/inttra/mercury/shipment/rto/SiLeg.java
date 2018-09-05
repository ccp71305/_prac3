package com.inttra.mercury.shipment.rto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;

/**
 * SiLeg
 */
public class SiLeg implements Serializable {

    @JsonProperty("transportName")
    private String transportName;

    @JsonProperty("imoNumber")
    private String imoNumber;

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

    public String getImoNumber() {
        return imoNumber;
    }

    public void setImoNumber(String imoNumber) {
        this.imoNumber = imoNumber;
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
        return "SiLeg{" + "transportName=" + transportName + ", imoNumber=" + imoNumber + ", conveyanceNumber=" + conveyanceNumber + ", departure=" + departure +
                ", arrival=" + arrival + '}';
    }

}
