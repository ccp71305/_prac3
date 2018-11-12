package com.inttra.mercury.oceanschedules.domain;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OSProcessStatus {
    private String status;
    private String submissionTimestamp;
}
