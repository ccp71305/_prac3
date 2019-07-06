package com.inttra.mercury.oceanschedules.client.external.cma.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

/**
 * SMA Schedule in response to CMA API https://digital-services-apis-pre.cma-cgm.com/vesseloperation/route/v1/routings
 */

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class CmaResult {
    private Integer transitTime;        // total transit time for a schedule (port to port)
    //TODO: Consider ignoring these elements since they are unknown and are not being used
    private String shippingCompany;     // Unknown - Assumed to be  a CMA internal code referring to their company
    private Integer solutionNo;         // Unknown -
    private Object specificRoutings;    // Unknown -
    private List<Leg> routingDetails;   // The port-pairs making up the schedule
}
