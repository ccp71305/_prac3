package com.inttra.mercury.rates.batch.application;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown = true)
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class MetaData {

    private String messageId;
    private String workflowId;
    private String rootWorkflowId;
    private String parentWorkflowId;
    private String bucket;
    private String fileName;
    private String exitStatus;
    private Map<String, String> projections;

}