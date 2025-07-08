package com.inttra.mercury.oceanschedules.process.common.model.external.hmm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HmmRequest {
    private String fromLocationCode;
    private String receiveTermCode;
    private String toLocationCode;
    private String deliveryTermCode;
    private String periodDate;
    private String weekTerm;
    private String webSort;
    private String webPriority;
}
