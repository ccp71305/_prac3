package com.inttra.mercury.oceanschedules.rto;

import lombok.Data;


/**
 * rest contract object for holding carrier data
 *
 */
@Data
public class CarrierData {
    
    private int id;
    private String globalId;
    private String carrierName;
    private String inttraCompanyId;
    private String carrierId;
    private String scacCode;
}
