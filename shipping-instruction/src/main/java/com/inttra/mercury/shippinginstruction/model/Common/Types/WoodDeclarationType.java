package com.inttra.mercury.shippinginstruction.model.Common.Types;

import lombok.Getter;

public enum WoodDeclarationType {
    NWP("No Wood (EDI qualifier - NWP)"),
    CWPPRO("Processed Wood (EDI Qualifier - CWP/PRO)"),
    CWPTAC("Treated and Certified Wood (EDI Qualifier - CWP/TAC)"),
    CWPNTC("Not Treated and Not Certified Wood (EDI Qualifier - CWP/NTC)");

    @Getter
    private String description;

    WoodDeclarationType(String description) {
        this.description = description;
    }
}
