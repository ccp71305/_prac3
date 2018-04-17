package com.inttra.mercury.shipment.rto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;

/**
 * Shipment
 */
public class Shipment implements Serializable {

    @JsonProperty("id")
    private String id;

    @JsonProperty("billOfLadingNumber")
    private String billOfLadingNumber;

    @JsonProperty("source")
    private String source;

    @JsonProperty("scac")
    private String scac;

    @JsonProperty("carrierName")
    private String carrierName;

    @JsonProperty("moveType")
    private String moveType;

    @JsonProperty("booking")
    private List<Booking> booking;

    @JsonProperty("si")
    private List<Si> si;

    public Shipment() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBillOfLadingNumber() {
        return billOfLadingNumber;
    }

    public void setBillOfLadingNumber(String billOfLadingNumber) {
        this.billOfLadingNumber = billOfLadingNumber;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getScac() {
        return scac;
    }

    public void setScac(String scac) {
        this.scac = scac;
    }

    public String getCarrierName() {
        return carrierName;
    }

    public void setCarrierName(String carrierName) {
        this.carrierName = carrierName;
    }

    public String getMoveType() {
        return moveType;
    }

    public void setMoveType(String moveType) {
        this.moveType = moveType;
    }

    public List<Booking> getBooking() {
        return booking;
    }

    public void setBooking(List<Booking> booking) {
        this.booking = booking;
    }

    public List<Si> getSi() {
        return si;
    }

    public void setSi(List<Si> si) {
        this.si = si;
    }

    @Override
    public String toString() {
        return "Shipment{" + "id=" + id + ", billOfLadingNumber=" + billOfLadingNumber + ", source=" + source + ", scac=" + scac + ", carrierName=" +
                carrierName +
                ", moveType=" + moveType + ", booking=" + booking + ", si=" + si + '}';
    }

}
