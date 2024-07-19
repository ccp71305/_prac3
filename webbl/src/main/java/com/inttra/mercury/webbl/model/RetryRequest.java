package com.inttra.mercury.webbl.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class RetryRequest {
    private String id;
    private int retryCount;
    private java.util.Date nextRetryDate;
    private java.util.Date expiresOn;
    private String workflowId;
    private String queueStatus;
    private String workspaceFilePath;
}
