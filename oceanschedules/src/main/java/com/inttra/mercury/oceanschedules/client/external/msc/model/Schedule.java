package com.inttra.mercury.oceanschedules.client.external.msc.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Schedule {
    private Integer seqNo;
    private List<Voyage> voyages;
    private String transportationMeansCode;
    private String transportationMeansName;
    private String imoNumber;
    private Carrier carrier;
    private Service service;
    private List<Call> calls;
}
