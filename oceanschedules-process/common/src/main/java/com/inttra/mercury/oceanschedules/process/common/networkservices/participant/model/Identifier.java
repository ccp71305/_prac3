package com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
public class Identifier {
    private String type;
    private String value;
}
