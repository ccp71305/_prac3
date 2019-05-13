package com.inttra.atlantida.network.txtracking;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.atlantida.appianway.AppianWayConstants;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SimpleComponent implements TxTrackingComponent {
    private String name;
    private String runId;
    @JsonFormat(pattern = AppianWayConstants.DEFAULT_DATE_TIME_PATTERN)
    private LocalDateTime startTimestamp;
    @JsonFormat(pattern = AppianWayConstants.DEFAULT_DATE_TIME_PATTERN)
    private LocalDateTime endTimestamp;
    private String exitStatus;
    private String startRunEventId;
    private String endRunEventId;
}
