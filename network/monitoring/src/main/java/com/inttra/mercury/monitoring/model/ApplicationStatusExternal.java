package com.inttra.mercury.monitoring.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class ApplicationStatusExternal {

    private String applicationName;
    private String status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private LocalDateTime statusDate;

    public static List<ApplicationStatusExternal> fromApplicationStatus(List<ApplicationStatus> applicationStatusList) {
        if (applicationStatusList == null || applicationStatusList.isEmpty()) {
            return Collections.emptyList();
        }
        List<ApplicationStatusExternal> externalList = applicationStatusList.stream()
                .map(appStatus -> ApplicationStatusExternal.builder()
                        .applicationName(appStatus.getApplicationName())
                        .status(appStatus.getStatus())
                        .statusDate(appStatus.getStatusDate())
                        .build())
                .collect(Collectors.toList());
        return externalList;
    }

}