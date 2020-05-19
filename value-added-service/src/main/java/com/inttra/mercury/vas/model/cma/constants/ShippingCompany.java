package com.inttra.mercury.vas.model.cma.constants;

import com.fasterxml.jackson.annotation.JsonValue;

public enum ShippingCompany {
    CMDU("0001"),
    ANNU("0002"),
    CHNL("0011"),
    APLU("0015");
    private String shippingCompanyId;

    ShippingCompany(String shippingCompanyId) {
        this.shippingCompanyId = shippingCompanyId;
    }

    @JsonValue
    public String getShippingCompanyId() {
        return shippingCompanyId;
    }

}
