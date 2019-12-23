package com.inttra.mercury.registration.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import javax.xml.datatype.XMLGregorianCalendar;

@Data
public class ReqAccessCompany {

    @JsonProperty(required = true)
    private String externalReferenceId;
    @JsonProperty(required = true)
    private String salesForceAccountCreationStatus;
    @JsonProperty(required = true)
    private String companyName;
    @JsonProperty(required = true)
    private String primaryBusinessFunction;
    private String governmentId;
    @JsonProperty(required = true)
    private RegAccessAddress addressInformation;
    @JsonProperty(required = true)
    private RegAccessContact contactInformation;
    @JsonProperty(required = true)
    private XMLGregorianCalendar dateOrTime;
    private String carrier;
    @JsonProperty(required = true)
    private String approveINTTRAUserName;
}

