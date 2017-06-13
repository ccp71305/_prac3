package com.inttra.mercury.txtracking.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;


@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GetRootWorkflowsRequest {
    private String inboundFilename;
    private String fromDateTime;
    private String toDateTime;
    private String interchangeControlNumber;
    private String ediId;
    private String integrationProfileName;
    private String integrationProfileId;
    private String format;
    private String contextCode;

}
