package com.inttra.mercury.shipment.rto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * Booking
 */
public class Booking implements Serializable {

    @JsonProperty("ocbnNumber")
    private String ocbnNumber;

    @JsonProperty("creationDate")
    private Date creationDate;

    @JsonProperty("versionDate")
    private Date versionDate;

    @JsonProperty("currentStatus")
    private String currentStatus;

    @JsonProperty("legs")
    private List<BookingLeg> legs;

    @JsonProperty("containers")
    private List<Container> containers;

    public Booking() {
    }

    public String getOcbnNumber() {
        return ocbnNumber;
    }

    public void setOcbnNumber(String ocbnNumber) {
        this.ocbnNumber = ocbnNumber;
    }

    public Date getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(Date creationDate) {
        this.creationDate = creationDate;
    }

    public Date getVersionDate() {
        return versionDate;
    }

    public void setVersionDate(Date versionDate) {
        this.versionDate = versionDate;
    }

    public String getCurrentStatus() {
        return currentStatus;
    }

    public void setCurrentStatus(String currentStatus) {
        this.currentStatus = currentStatus;
    }

    public List<BookingLeg> getLegs() {
        return legs;
    }

    public void setLegs(List<BookingLeg> legs) {
        this.legs = legs;
    }

    public List<Container> getContainers() {
        return containers;
    }

    public void setContainers(List<Container> containers) {
        this.containers = containers;
    }

}
