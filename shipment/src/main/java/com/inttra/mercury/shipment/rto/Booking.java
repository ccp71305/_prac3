package com.inttra.mercury.shipment.rto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * Booking
 */
public class Booking implements Serializable {

    @JsonProperty("ocbnNumber")
    private String ocbnNumber;

    @JsonProperty("creationDate")
    private ZonedDateTime creationDate;

    @JsonProperty("versionDate")
    private ZonedDateTime versionDate;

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

    public ZonedDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(ZonedDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public ZonedDateTime getVersionDate() {
        return versionDate;
    }

    public void setVersionDate(ZonedDateTime versionDate) {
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

    @Override
    public String toString() {
        return "Booking{" + "ocbnNumber=" + ocbnNumber + ", creationDate=" + creationDate + ", versionDate=" + versionDate + ", currentStatus=" + currentStatus +
                ", legs=" + legs + ", containers=" + containers + '}';
    }

}
