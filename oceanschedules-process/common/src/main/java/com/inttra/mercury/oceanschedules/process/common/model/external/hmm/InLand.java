package com.inttra.mercury.oceanschedules.process.common.model.external.hmm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class InLand {
    private String fromLocationName;
    private String fromUnLocationCode;
    private String toLocationName;
    private String toUnLocationCode;
    private String fromLocationDepatureDate;
    private String toLocationArrivalDate;
    private String transMode;
}
