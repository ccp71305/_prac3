package com.inttra.mercury.vas.model.cma.constants;

import com.fasterxml.jackson.annotation.JsonValue;

public enum ShippingCompany {
    CMA("0001"),
    ANU("0002"),
    CNC("0011"),
    APL("0015");
    private String shippingCompanyId;

    ShippingCompany(String shippingCompanyId) {
        this.shippingCompanyId = shippingCompanyId;
    }

    @JsonValue
    public String getShippingCompanyId() {
        return shippingCompanyId;
    }

}
