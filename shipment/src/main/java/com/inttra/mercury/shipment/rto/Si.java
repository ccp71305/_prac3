package com.inttra.mercury.shipment.rto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * Si
 */
public class Si implements Serializable {

    @JsonProperty("ocbnNumber")
    private String ocbnNumber;

    @JsonProperty("versionDate")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private ZonedDateTime versionDate;

    @JsonProperty("currentStatus")
    private String currentStatus;

    @JsonProperty("moveType")
    private String moveType;

    @JsonProperty("placeOfReceipt")
    private SiLocationDetail placeOfReceipt;

    @JsonProperty("placeOfDelivery")
    private SiLocationDetail placeOfDelivery;

    @JsonProperty("legs")
    private List<SiLeg> legs;

    @JsonProperty("containers")
    private List<SiContainer> containers;

    public Si() {
    }

    public String getOcbnNumber() {
        return ocbnNumber;
    }

    public void setOcbnNumber(String ocbnNumber) {
        this.ocbnNumber = ocbnNumber;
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

    public SiLocationDetail getPlaceOfReceipt() {
        return placeOfReceipt;
    }

    public void setPlaceOfReceipt(SiLocationDetail placeOfReceipt) {
        this.placeOfReceipt = placeOfReceipt;
    }

    public SiLocationDetail getPlaceOfDelivery() {
        return placeOfDelivery;
    }

    public void setPlaceOfDelivery(SiLocationDetail placeOfDelivery) {
        this.placeOfDelivery = placeOfDelivery;
    }

    public List<SiLeg> getLegs() {
        return legs;
    }

    public void setLegs(List<SiLeg> legs) {
        this.legs = legs;
    }

    public List<SiContainer> getContainers() {
        return containers;
    }

    public void setContainers(List<SiContainer> containers) {
        this.containers = containers;
    }

    @Override
    public String toString() {
        return "Si{" + "ocbnNumber=" + ocbnNumber + ", versionDate=" + versionDate + ", currentStatus=" + currentStatus + ", moveType=" + moveType +
                ", placeOfReceipt=" + placeOfReceipt + ", placeOfDelivery=" + placeOfDelivery + ", legs=" + legs + ", containers=" + containers + '}';
    }

}
