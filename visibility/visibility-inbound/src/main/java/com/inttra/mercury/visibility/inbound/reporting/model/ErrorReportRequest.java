package com.inttra.mercury.visibility.inbound.reporting.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ErrorReportRequest {
    private String scacCode;
    private LocalDate startDate;
    private LocalDate endDate;
}
