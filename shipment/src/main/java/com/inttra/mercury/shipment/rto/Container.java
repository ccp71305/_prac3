package com.inttra.mercury.shipment.rto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;

/**
 * Container
 */
public class Container implements Serializable {

    @JsonProperty("containerNumber")
    private Integer containerNumber;

    @JsonProperty("containerProfileCode")
    private String containerProfileCode;

    @JsonProperty("cargo")
    private Cargo cargo;

    public Container() {
    }

    public Integer getContainerNumber() {
        return containerNumber;
    }

    public void setContainerNumber(Integer containerNumber) {
        this.containerNumber = containerNumber;
    }

    public String getContainerProfileCode() {
        return containerProfileCode;
    }

    public void setContainerProfileCode(String containerProfileCode) {
        this.containerProfileCode = containerProfileCode;
    }

    public Cargo getCargo() {
        return cargo;
    }

    public void setCargo(Cargo cargo) {
        this.cargo = cargo;
    }

}
