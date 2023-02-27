package com.inttra.mercury.oceanschedules.portpair.generator.networkservices.participant.model;

import lombok.Data;

import java.io.Serializable;
import java.util.Set;

/**
 * rest contract object for holding carrier data
 *
 */
@Data
public class CarrierData implements Serializable {

    private static final long serialVersionUID = 2043L;

    private int id;
    private String globalId;
    private String carrierName;
    private String inttraCompanyId;
    private String carrierId;
    private String scacCode;
    Set<String> osDataSourceType;
}
