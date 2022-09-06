package com.inttra.mercury.selfservicereportsengine.engine.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class ReportRequest {

    @NonNull
    private Long requestId;

    private String reportName;

    private String reportShortName;

    private String emailAddress;

    private String requestedByCompanyName;

    private String userId;

    private String emailOverride;

    private Long createdFromTemplate ;

}
