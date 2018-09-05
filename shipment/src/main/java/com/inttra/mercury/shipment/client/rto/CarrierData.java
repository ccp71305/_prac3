package com.inttra.mercury.shipment.client.rto;

import java.io.Serializable;

/**
 *
 *
 */
public class CarrierData implements Serializable {

    private String carrierName;
    private String inttraCompanyId;
    private String scac;

    public CarrierData() {
    }

    public String getCarrierName() {
        return carrierName;
    }

    public void setCarrierName(String carrierName) {
        this.carrierName = carrierName;
    }

    public String getInttraCompanyId() {
        return inttraCompanyId;
    }

    public void setInttraCompanyId(String inttraCompanyId) {
        this.inttraCompanyId = inttraCompanyId;
    }

    public String getScac() {
        return scac;
    }

    public void setScac(String scac) {
        this.scac = scac;
    }

}
