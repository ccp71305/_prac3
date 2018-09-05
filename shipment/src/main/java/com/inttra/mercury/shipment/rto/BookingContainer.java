package com.inttra.mercury.shipment.rto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;

/**
 * Container
 */
public class BookingContainer implements Serializable {

    @JsonProperty("containerNumber")
    private String containerNumber;

    @JsonProperty("containerProfileCode")
    private String containerProfileCode;

    public BookingContainer() {
    }

    public String getContainerNumber() {
        return containerNumber;
    }

    public void setContainerNumber(String containerNumber) {
        this.containerNumber = containerNumber;
    }

    public String getContainerProfileCode() {
        return containerProfileCode;
    }

    public void setContainerProfileCode(String containerProfileCode) {
        this.containerProfileCode = containerProfileCode;
    }
}
