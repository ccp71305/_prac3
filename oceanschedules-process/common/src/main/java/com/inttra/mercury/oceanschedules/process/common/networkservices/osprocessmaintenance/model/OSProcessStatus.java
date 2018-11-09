package com.inttra.mercury.oceanschedules.process.common.networkservices.osprocessmaintenance.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OSProcessStatus {
    private String status;
    private String submissionTimestamp;
}

