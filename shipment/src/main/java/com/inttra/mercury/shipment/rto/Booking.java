package com.inttra.mercury.shipment.rto;

import com.fasterxml.jackson.annotation.JsonFormat;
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
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private ZonedDateTime creationDate;

    @JsonProperty("versionDate")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private ZonedDateTime versionDate;

    @JsonProperty("currentStatus")
    private String currentStatus;

    @JsonProperty("moveType")
    private String moveType;

    @JsonProperty("placeOfReceipt")
    private BookingLocationDetail placeOfReceipt;

    @JsonProperty("placeOfDelivery")
    private BookingLocationDetail placeOfDelivery;

    @JsonProperty("legs")
    private List<BookingLeg> legs;

    @JsonProperty("containers")
    private List<BookingContainer> containers;

    @JsonProperty("cargo")
    private List<Cargo> cargo;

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

    public String getMoveType() {
        return moveType;
    }

    public void setMoveType(String moveType) {
        this.moveType = moveType;
    }

    public BookingLocationDetail getPlaceOfReceipt() {
        return placeOfReceipt;
    }

    public void setPlaceOfReceipt(BookingLocationDetail placeOfReceipt) {
        this.placeOfReceipt = placeOfReceipt;
    }

    public BookingLocationDetail getPlaceOfDelivery() {
        return placeOfDelivery;
    }

    public void setPlaceOfDelivery(BookingLocationDetail placeOfDelivery) {
        this.placeOfDelivery = placeOfDelivery;
    }

    public List<BookingLeg> getLegs() {
        return legs;
    }

    public void setLegs(List<BookingLeg> legs) {
        this.legs = legs;
    }

    public List<BookingContainer> getContainers() {
        return containers;
    }

    public void setContainers(List<BookingContainer> containers) {
        this.containers = containers;
    }

    public List<Cargo> getCargo() {
        return cargo;
    }

    public void setCargo(List<Cargo> cargo) {
        this.cargo = cargo;
    }

    @Override
    public String toString() {
        return "Booking{" + "ocbnNumber=" + ocbnNumber + ", creationDate=" + creationDate + ", versionDate=" + versionDate + ", currentStatus=" + currentStatus +
                ", moveType=" + moveType + ", placeOfReceipt=" + placeOfReceipt + ", placeOfDelivery=" + placeOfDelivery + ", legs=" + legs + ", containers=" +
                containers + ", cargo=" + cargo + '}';
    }

}
