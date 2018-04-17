package com.inttra.mercury.oceanschedules.process.common.listener.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class Projection {
    private final String formatId;
    private final String scacCode;
}
