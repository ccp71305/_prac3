package com.inttra.mercury.oceanschedules.process.common.model.external.cma;

import com.fasterxml.jackson.annotation.JsonProperty;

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
