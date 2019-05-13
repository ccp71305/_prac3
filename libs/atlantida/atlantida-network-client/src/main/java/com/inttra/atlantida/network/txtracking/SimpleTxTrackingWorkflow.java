package com.inttra.atlantida.network.txtracking;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.atlantida.appianway.AppianWayConstants;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SimpleTxTrackingWorkflow implements TxTrackingWorkflow {
    private String rootWorkflowId;
    private String parentWorkflowId;
    private String workflowId;
    @JsonProperty(AppianWayConstants.Token.ERROR_MESSAGE)
    private String errorMessage;
    @JsonProperty(AppianWayConstants.Token.UPLOAD_BATCH_SIZE)
    private Integer batchSize;
    private String status;
    @JsonFormat(pattern = AppianWayConstants.DEFAULT_DATE_TIME_PATTERN)
    private LocalDateTime startTimestamp;
    @JsonFormat(pattern = AppianWayConstants.DEFAULT_DATE_TIME_PATTERN)
    private LocalDateTime endTimestamp;
    private List<SimpleComponent> components;
}
