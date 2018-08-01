package com.inttra.mercury.oceanschedules.rto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class CarrierResponse implements Serializable {

    private int id;
    private String globalId;
    private String carrierName;
    private String inttraCompanyId;
    private String carrierId;
    private String scacCode;
    private List<String> carrierType;

}
