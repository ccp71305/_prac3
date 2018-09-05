package com.inttra.mercury.shipment.rto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;

/**
 * SiContainer
 */
public class SiContainer implements Serializable {

    @JsonProperty("containerNumber")
    private String containerNumber;

    @JsonProperty("containerProfileCode")
    private String containerProfileCode;

    @JsonProperty("cargo")
    private List<Cargo> cargo;

    public SiContainer() {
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

    public List<Cargo> getCargo() {
        return cargo;
    }

    public void setCargo(List<Cargo> cargo) {
        this.cargo = cargo;
    }

}
