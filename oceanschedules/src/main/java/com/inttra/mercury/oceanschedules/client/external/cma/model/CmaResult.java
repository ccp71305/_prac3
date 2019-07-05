package com.inttra.mercury.oceanschedules.client.external.cma.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class CmaResult {
    private Integer transitTime;
    private String shippingCompany;
    private Integer solutionNo;
    private Object specificRoutings;
    private List<Leg> routingDetails;
}
