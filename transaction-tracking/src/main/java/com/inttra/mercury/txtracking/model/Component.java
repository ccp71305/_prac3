package com.inttra.mercury.txtracking.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Component {
    private String runId;
    private String name;
    private String startTimestamp;
    private String endTimestamp;
    private String exitStatus;
    private String exceptionURN;
    private String bucket;
    private String exceptionFileName;
}
