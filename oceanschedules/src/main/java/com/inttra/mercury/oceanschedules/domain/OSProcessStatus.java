package com.inttra.mercury.oceanschedules.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class OSProcessStatus {
    private String process;
    private String scac;
    private String status;
    private String workflowId;
}
