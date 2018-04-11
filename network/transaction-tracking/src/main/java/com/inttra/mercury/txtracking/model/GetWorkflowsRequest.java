package com.inttra.mercury.txtracking.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;


@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GetWorkflowsRequest {
    private String fromDateTime;
    private String toDateTime;
    private String status;
    private String format;
    private String context;
    private String carrierScac;
    private String bookingNumber;
    private String blNumber;
    private String rootWorkflowId;
}
