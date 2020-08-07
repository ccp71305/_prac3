package com.inttra.mercury.oceanschedules.client.external.cma.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.auth.model.Address;

public enum CodificationType {
    @JsonProperty("UN/Locode")
    UnLoc("UN/Locode") ,
    Address("Address"),
    Coordinate("Coordinate"),
    SMDG("SMDG"),
    GLN("GLN"),
    BIC("BIC"),
    IMO("IMO");

    String value;

    CodificationType(String value) {
        this.value = value;
    }

    public String toString() {
        return this.value;
    }

}
